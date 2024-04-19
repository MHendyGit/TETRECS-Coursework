package uk.ac.soton.comp1206.scene;

import javafx.application.Platform;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.ScoresList;
import uk.ac.soton.comp1206.game.Game;
import uk.ac.soton.comp1206.game.MultiplayerGame;
import uk.ac.soton.comp1206.network.Communicator;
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
	 * A bindable property to hold the remote scores
	 */
	protected final ListProperty<Pair<String, Integer>> remoteScores;

	/**
	 * Box to be displayed should the player's new score beat any existing scores
	 */
	protected HBox submissionBox;

	/**
	 * The communicator for interacting with online scores
	 */
	protected final Communicator communicator = gameWindow.getCommunicator();

	/**
	 * Create a new scene, passing in the GameWindow the scene will be displayed in
	 *
	 * @param gameWindow the game window
	 * @param game the game object from the preceding challenge
	 */
	public ScoresScene(GameWindow gameWindow, Game game) {
		super(gameWindow);
		logger.info("constructor called");
		gameState = game;

		ArrayList<Pair<String, Integer>> scoresList = new ArrayList<>();
		ObservableList<Pair<String, Integer>> observableScoresList = FXCollections.observableList(scoresList);
		localScores = new SimpleListProperty<>(observableScoresList);

		ArrayList<Pair<String, Integer>> remoteList = new ArrayList<>();
		ObservableList<Pair<String, Integer>> observableRemoteList = FXCollections.observableList(remoteList);
		remoteScores = new SimpleListProperty<>(observableRemoteList);
	}

	/**
	 * initialise the scene
	 */
	@Override
	public void initialise() {
		logger.info("initialising");
		this.scene.setOnKeyPressed(e -> {
			if (e.getCode().equals(KeyCode.ESCAPE)) {
				communicator.clearListeners();
				gameWindow.startMenu();
			}
		});

		loadOnlineScores();
		loadScores();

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
		mainPane.getStyleClass().add("menu-background");

		var title = new Label("HIGH SCORES");
		title.getStyleClass().add("title");
		BorderPane.setAlignment(title, Pos.CENTER);
		mainPane.setTop(title);

		var scoreHolder = new HBox();
		scoreHolder.setAlignment(Pos.BASELINE_CENTER);
		var localScoreHolder = new VBox();
		localScoreHolder.getStyleClass().add("gameBox");
		var remoteScoreHolder = new VBox();
		remoteScoreHolder.getStyleClass().add("gameBox");
		scoreHolder.getChildren().addAll(localScoreHolder, remoteScoreHolder);

		Label localTitle;
		if (gameState instanceof MultiplayerGame) { localTitle = new Label("Multiplayer High Scores");
		} else { localTitle = new Label("Local High Scores"); }

		localTitle.getStyleClass().add("heading");
		var localScoresList = new ScoresList();
		localScoreHolder.getChildren().addAll(localTitle, localScoresList);
		localScoresList.bindScores(localScores);

		var remoteTitle = new Label("Remote High Scores");
		remoteTitle.getStyleClass().add("heading");
		var remoteScoresList = new ScoresList();
		remoteScoreHolder.getChildren().addAll(remoteTitle, remoteScoresList);
		remoteScoresList.bindScores(remoteScores);

		BorderPane.setAlignment(scoreHolder, Pos.CENTER);
		mainPane.setCenter(scoreHolder);

		submissionBox = new HBox();
		submissionBox.setAlignment(Pos.BASELINE_CENTER);
		var label = new Label("Enter Name:");
		label.getStyleClass().add("instructions");
		var nameField = new TextField();

    	submissionBox.getChildren().addAll(label, nameField);
		BorderPane.setAlignment(submissionBox, Pos.CENTER);
		mainPane.setBottom(submissionBox);
		submissionBox.setOpacity(0);

		nameField.setOnAction(e -> { submit(nameField.textProperty().get());
										mainPane.setBottom(null);});
	}

	/**
	 * Loads scores from a local file
	 */
	private void loadScores() {
		logger.info("Loading scores");
		List<Pair<String, Integer>> orderedList = new ArrayList<>();

		if (gameState instanceof MultiplayerGame) {
			orderedList = ((MultiplayerGame) gameState).getMultiplayerScores();

		} else {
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
		}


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
		for (int i = 0; i < 10; i++) {
			scores.add(new Pair<>("DEV", 100 * (10 - i)));
		}
		return scores;
	}

	/**
	 * Inserts a new score into the correct position in the Scene's score property, and writes
	 * the new set to the score file.
	 * @param name The name to attribute the new score to
	 * @param score The new score
	 */
	private void submitLocalScore(String name, Integer score) {
		List<Pair<String, Integer>> scores = new ArrayList<>(localScores);
		scores.add(new Pair<>(name, score));

		scores.sort(Comparator.comparingInt(Pair::getValue));
		Collections.reverse(scores);

		localScores.clear();
		localScores.addAll(scores);

		writeScores(scores);
	}

	/**
	 * Requests a list of online high scores and sets up a listener to receive them
	 */
	private void loadOnlineScores() {

		communicator.addListener(response -> {
			String[] fields = response.split(" ", 2);
			String command = fields[0];
			String data = fields[1];

			if (command.equals("HISCORES")) {
				logger.info("Received High Scores");
				List<Pair<String, Integer>> orderedList = new ArrayList<>();

				for (String line : data.split("\n")) {
					String[] entry = line.split(":");
					String name = entry[0];
					Integer score = Integer.parseInt(entry[1]);
					orderedList.add(new Pair<>(name, score));
				}
				
				logger.info(orderedList.size() + " scores received");
				orderedList.sort(Comparator.comparingInt(Pair::getValue));
				Collections.reverse(orderedList);
				Platform.runLater(() -> { remoteScores.addAll(orderedList); });

				//Reveal submission box if new local or remote high score
				Pair<Boolean, Boolean> isHigh = checkNewHighScore();
				if (isHigh.getKey() || isHigh.getValue()) {
					Platform.runLater(() -> { submissionBox.setOpacity(1); });
				}
			}
		});

		communicator.send("HISCORES");
	}

	/**
	 * Check if the new score is a local and / or remote high score
	 * @return A pair of Booleans indicating if local or remote high scores have been attained
	 * respectively
	 */
	private Pair<Boolean, Boolean> checkNewHighScore() {
		int newScore = gameState.getScoreProperty().get();
		boolean local = false;
		boolean online = false;

		for (Pair<String, Integer> score : localScores) {
			if (score.getValue() < newScore) {
				logger.info("New local high score");
				local = true;
			}
		}
		if (gameState instanceof MultiplayerGame) { local = false; }

		for (Pair<String, Integer> score : remoteScores) {
			if (score.getValue() < newScore) {
				logger.info("New online high score");
				online = true;
			}
		}

		return new Pair<>(local, online);
	}

	/**
	 * Submits the player's name, writing their score to the local and / or online leaderboard
	 * where required
	 * @param name The player's name
	 */
	private void submit(String name) {
		int score = gameState.getScoreProperty().get();
		Pair<Boolean, Boolean> isHigh = checkNewHighScore();

		if (isHigh.getKey()) {
			submitLocalScore(name, score);
		}

		if (isHigh.getValue()) {
			writeOnlineScore(name, score);
		}
	}

	/**
	 * Sends new score to the server and updates the remote scores ordered list property
	 * @param name The name of the player
	 * @param score The player's score
	 */
	private void writeOnlineScore(String name, Integer score) {
		logger.info("Sending new online score");

		List<Pair<String, Integer>> scores = new ArrayList<>(remoteScores);
		scores.add(new Pair<>(name, score));

		scores.sort(Comparator.comparingInt(Pair::getValue));
		Collections.reverse(scores);

		remoteScores.clear();
		remoteScores.addAll(scores);

		communicator.addListener(response -> {
			String[] fields = response.split(" ", 2);
			String command = fields[0];
			String data = fields[1];

			if (command.equals("NEWSCORE")) {
				logger.info("New score submitted successfully");
			}
		});

		//communicator.send("HISCORE " + name + ":" + score);
	}
}
