package uk.ac.soton.comp1206.scene;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.LeaderBoard;
import uk.ac.soton.comp1206.game.MultiplayerGame;
import uk.ac.soton.comp1206.network.Communicator;
import uk.ac.soton.comp1206.ui.GameWindow;

/**
 * The Multiplayer Challenge Scene. A UI for the multiplayer challenge mode of the game
 */
public class MultiplayerScene extends ChallengeScene {

	private static final Logger logger = LogManager.getLogger(MultiplayerScene.class);

	/**
	 * Communicator for sending and receiving game updates from the server
	 */
	protected final Communicator communicator = gameWindow.getCommunicator();

	/**
	 * Displays chat messages from other players
	 */
	protected TextArea chat = new TextArea();

	/**
	 * LeaderBoard display showing the current standing of players
	 */
	protected LeaderBoard leaderboard = new LeaderBoard();

	/**
	 * Create a new Multi Player challenge scene
	 *
	 * @param gameWindow the Game Window
	 * @param chatData the previous chat contents from the lobby
	 */
	public MultiplayerScene(GameWindow gameWindow, String chatData) {
		super(gameWindow);

		displayMessage(chatData);
	}

	/**
	 * Build the additional nodes for a multiplayer game
	 */
	public void build() {
		super.build();
		setListeners();

		var multiplayerBar = new VBox();

		chat.getStyleClass().add("messages");
		chat.setWrapText(true);
		chat.setMaxWidth(gameWindow.getWidth()/2.1);
		chat.setMaxHeight(150);
		chat.setEditable(false);

		var messageBar = new TextField();
		messageBar.setPromptText("Send Message");
		messageBar.setMaxWidth(gameWindow.getWidth()/2.1);
		messageBar.setOnAction(e -> {
			communicator.send("MSG " + messageBar.getText());
			messageBar.clear();
			mainPane.requestFocus();
		});

		multiplayerBar.getChildren().addAll(leaderboard);
		mainPane.setLeft(multiplayerBar);

		var centreBox = new VBox();
		centreBox.getChildren().addAll(board, chat, messageBar);
		mainPane.setCenter(centreBox);
	}

	/**
	 * Set up the game object, using a MultiPlayer game instead
	 */
	public void setupGame() {
		logger.info("Starting new multiplayer challenge");

		game = new MultiplayerGame(5, 5, communicator);
	}

	/**
	 * Adds listeners to the communicator for handling multiplayer communications
	 */
	private void setListeners() {
		communicator.addListener(response -> {
			String[] fields = response.split(" ", 2);
			String command = fields[0];
			String data;
			if (fields.length == 2) {
				data = fields[1];
			} else {
				data = "";
			}

			logger.info("Command received - " + command);

			switch (command) {
				case "MSG" -> Platform.runLater(() -> displayMessage(data));
				case "SCORES" -> {
					Platform.runLater(() -> leaderboard.acceptScores(data));
					((MultiplayerGame) game).updateScores(leaderboard.getScores());
				}
				case "BOARD" -> Platform.runLater(() -> leaderboard.acceptBoards(data));
			}
		});

		communicator.send("SCORES");
	}

	/**
	 * Displays a message in the game chat
	 * @param message the message to display
	 */
	private void displayMessage(String message) {
		chat.insertText(chat.getLength(), message + "\n");
	}
}
