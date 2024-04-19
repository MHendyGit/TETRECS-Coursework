package uk.ac.soton.comp1206.scene;

import javafx.application.Platform;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.ActiveLobbyPane;
import uk.ac.soton.comp1206.network.Communicator;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;
import uk.ac.soton.comp1206.utility.StyleManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;


/**
 * Scene to display all existing games that may be joined, as well as allowing the player
 * to create a new game.
 */
public class LobbyScene extends BaseScene {

	private static final Logger logger = LogManager.getLogger(LobbyScene.class);

	/**
	 * The communicator for coordinating online lobbies
	 */
	protected final Communicator communicator = gameWindow.getCommunicator();

	/**
	 * Timer to repeatedly request the list of channels from the server
	 */
	protected final Timer timer = new Timer();

	/**
	 * Observable list for holding all active channels
	 */
	protected final ListProperty<String> channels;

	/**
	 * Observable list for holding on players in the channel
	 */
	protected final ListProperty<String> players;

	/**
	 * Holds nodes relating to the active lobby
	 */
	protected ActiveLobbyPane lobbyPane;

	/**
	 * Create a new scene, passing in the GameWindow the scene will be displayed in
	 *
	 * @param gameWindow the game window
	 */
	public LobbyScene(GameWindow gameWindow) {
		super(gameWindow);

		ObservableList<String> channelList = FXCollections.observableList(new ArrayList<>());
		channels = new SimpleListProperty<>(channelList);

		ObservableList<String> playerList = FXCollections.observableList(new ArrayList<>());
		players = new SimpleListProperty<>(playerList);
	}

	/**
	 * Set up escape key listener to return to menu
	 */
	@Override
	public void initialise() {
		this.scene.setOnKeyPressed(e -> {
			if (e.getCode().equals(KeyCode.ESCAPE)) {
				timer.cancel();
				communicator.clearListeners();
				communicator.send("PART");
				gameWindow.startMenu();
			}
		});

		setListeners();

		TimerTask task = new TimerTask() {
			@Override
			public void run() {
				communicator.send("LIST");
			}
		};
		timer.scheduleAtFixedRate(task, 0, 2000);
	}

	/**
	 * Build the layout of the instructions
	 */
	@Override
	public void build() {
		logger.info("Building Instruction Scene");

		root = new GamePane(gameWindow.getWidth(),gameWindow.getHeight());

		var mainPane = new BorderPane();
		root.getChildren().add(mainPane);
		mainPane.getStyleClass().add("menu-background");

		var channelBar = new VBox();
		var header = new Label("Current Games");
		header.getStyleClass().add("title");

		var channelDisplay = new VBox();
		channels.addListener((ListChangeListener<String>) change -> {
			while (change.next()) {
				for (String s : change.getRemoved()) {
					channelDisplay.getChildren().removeIf(node -> ((Button) node).getText().equals(s));
				}

				for (String s : change.getAddedSubList()) {
					var button = new Button(s);
					StyleManager.styleChannelItem(button);
					button.setOnAction(e -> communicator.send("JOIN " + s));
					channelDisplay.getChildren().add(button);
				}
			}
		});

		var newButton = new Button("Create New Game");
		StyleManager.styleCustomButton(newButton);

		var field = new TextField();
		field.setPromptText("Enter Game Name");
		field.setOpacity(0);

		newButton.setOnAction(e -> field.setOpacity(1));
		field.setOnAction(e -> { communicator.send("CREATE " + field.getText());
			field.clear();
			field.setOpacity(0);
		});

		channelBar.getChildren().addAll(header, channelDisplay, newButton, field);

		lobbyPane = new ActiveLobbyPane();
		lobbyPane.setOnLeave(() -> { communicator.send("PART");
			lobbyPane.hide();
		});

		lobbyPane.setOnStart(() -> communicator.send("START"));
		lobbyPane.setOnMessage(message -> {
			String[] nickParts = message.split(" ", 2);
			if (nickParts[0].equals("/nick")) {
				communicator.send("NICK " + nickParts[1]);
			} else {
				communicator.send("MSG " + message);
			}
		});

		lobbyPane.userProperty().bind(players);

		mainPane.setLeft(channelBar);
		mainPane.setRight(lobbyPane);

	}

	/**
	 * Adds listeners to the communicator for handling lobby communications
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
				case "CHANNELS" -> {
					List<String> receivedChannels = List.of(data.split("\n"));
					Platform.runLater(() -> updateProperty(receivedChannels, channels));

				}
				case "JOIN" -> Platform.runLater(() -> joinChannel(data));
				case "USERS" -> {
					List<String> receivedUsers = List.of(data.split("\n"));
					Platform.runLater(() -> updateProperty(receivedUsers, players));

				}
				case "HOST" -> {
					logger.info("Making host");
					Platform.runLater(() -> lobbyPane.makeHost());

				}
				case "MSG" -> Platform.runLater(() -> lobbyPane.displayMessage(data));
				case "START" -> Platform.runLater(this::startGame);
				case "ERROR" -> Platform.runLater(() -> showError(data));
			}
		});
	}

	/**
	 * Ensures the contents of a property match a list of received values, without
	 * updating any unchanged elements.
	 * @param received The list of received values
	 * @param current The property to update
	 */
	private void updateProperty(List<String> received, ListProperty<String> current) {
		for (String item : received) {
			if (!current.contains(item) && !item.isEmpty()) {
				current.add(item);
			}
		}

		current.removeIf(item -> !received.contains(item));
	}

	/**
	 * Update the UI to show that the player has joined a channel
	 * @param channel The name of the channel the player has joined
	 */
	private void joinChannel(String channel) {
		lobbyPane.joinChannel(channel);
	}

	/**
	 * Start game and clear up this scene, switching to multiplayer scene
	 */
	private void startGame() {
		timer.cancel();
    	gameWindow.startMultiplayer(lobbyPane.getChatContents());
	}

	/**
	 * Show error message when an error is recieved from the server
	 * @param message The message to display
	 */
	private void showError(String message) {
		Alert error = new Alert(Alert.AlertType.ERROR,message);
		error.show();
	}
}
