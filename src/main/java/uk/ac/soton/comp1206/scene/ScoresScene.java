package uk.ac.soton.comp1206.scene;

import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.ScoresList;
import uk.ac.soton.comp1206.game.Game;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;


/**
 * Scene to display the scores on completion of a challenge
 */
public class ScoresScene extends BaseScene {

	private static final Logger logger = LogManager.getLogger(ScoresScene.class);

	/**
	 * The final game state before finishing
	 */
	protected Game gameState;

	/**
	 * A bindable property to hold the local scores
	 */
	protected final ListProperty<Pair<String, Integer>> localScores;

	/**
	 * Box to be displayed should the player's new score beat any existing scores
	 */
	protected HBox submissionBox;

	/**
	 * Create a new scene, passing in the GameWindow the scene will be displayed in
	 *
	 * @param gameWindow the game window
	 */
	public ScoresScene(GameWindow gameWindow, Game game) {
		super(gameWindow);
		logger.info("constructor called");
		gameState = game;

		ArrayList<Pair<String, Integer>> scoresList = new ArrayList<>();
		ObservableList<Pair<String, Integer>> observableScoresList = FXCollections.observableList(scoresList);
		localScores = new SimpleListProperty<>(observableScoresList);
	}

	/**
	 * Set up escape key listener to return to menu
	 */
	@Override
	public void initialise() {
		logger.info("initialising");
		this.scene.setOnKeyPressed(e -> {
			if (e.getCode().equals(KeyCode.ESCAPE)) {
				gameWindow.startMenu();
			}
		});

		loadScores();

		//Display the submission box the new score beats any existing score
		int newScore = gameState.getScoreProperty().get();
		for (Pair<String, Integer> score : localScores) {
			if (score.getValue() < newScore) {
				logger.info("New high score");
				submissionBox.setOpacity(1);
			}
		}
	}

	/**
	 * Build the layout of the scores scene
	 */
	@Override
	public void build() {
		logger.info("Building Scores Scene");

		root = new GamePane(gameWindow.getWidth(),gameWindow.getHeight());

		var mainPane = new BorderPane();
		root.getChildren().add(mainPane);

		var title = new Label("HIGH SCORES");
		mainPane.setTop(title);

		var scoresList = new ScoresList();
		scoresList.bindScores(localScores);

		mainPane.setCenter(scoresList);

		submissionBox = new HBox();
		var nameField = new TextField();
		var submitButton = new Button("Submit");

    	submissionBox.getChildren().addAll(new Label("Name:"), nameField, submitButton);
		mainPane.setBottom(submissionBox);
		submissionBox.setOpacity(0);

		submitButton.setOnAction(e -> { submitNewScore(nameField.textProperty().get());
										mainPane.setBottom(null);});
	}

	/**
	 * Loads scores from a local file
	 */
	private void loadScores() {
		logger.info("Loading scores");
		List<Pair<String, Integer>> orderedList = new ArrayList<>();

		try {
			File scoresFile = new File("scores.txt");

			if (scoresFile.createNewFile()) {
				writeScores(getDefaultScores());
			}

			Scanner reader = new Scanner(scoresFile);

			while (reader.hasNextLine()) {
				String[] entry = reader.nextLine().split(":");
				String name = entry[0];
				Integer score = Integer.parseInt(entry[1]);
				orderedList.add(new Pair<>(name, score));
			}
		} catch (IOException e) {}

		orderedList.sort(Comparator.comparingInt(Pair::getValue));
		Collections.reverse(orderedList);
		localScores.addAll(orderedList);
	}

	/**
	 * Writes scores to a local file
	 * @param scores the List of scores to write
	 */
	private void writeScores(List<Pair<String, Integer>> scores) {
		try {
			PrintWriter writer = new PrintWriter("scores.txt");
			for (Pair<String, Integer> pair : scores) {
        		writer.println(pair.getKey() + ":" + pair.getValue());
			}

			writer.close();
		} catch (IOException e) {}
	}

	/**
	 * Returns a list of default placeholder scores, should no scores file exist
	 * @return A list of default scores
	 */
	private List<Pair<String, Integer>> getDefaultScores() {
		logger.info("Generating default scores");
		List<Pair<String, Integer>> scores = new ArrayList<>();
		for (int i = 0; i < 5; i++) {
			scores.add(new Pair<>("DEV", 100 * (5 - i)));
		}
		return scores;
	}

	/**
	 * Inserts a new score into the correct position in the Scene's score property, and writes
	 * the new set to the score file.
	 * @param name The name to attribute the new score to
	 */
	private void submitNewScore(String name) {
		List<Pair<String, Integer>> scores = new ArrayList<>(localScores);
		scores.add(new Pair<>(name, gameState.getScoreProperty().get()));

		scores.sort(Comparator.comparingInt(Pair::getValue));
		Collections.reverse(scores);

		localScores.clear();
		localScores.addAll(scores);

		writeScores(scores);
	}
}
