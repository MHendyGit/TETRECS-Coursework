package uk.ac.soton.comp1206.component;

import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.ListChangeListener;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import uk.ac.soton.comp1206.event.CommunicationsListener;
import uk.ac.soton.comp1206.utility.StyleManager;

/**
 * A custom UI component to show nodes relating to the active lobby
 */
public class ActiveLobbyPane extends VBox {

	/**
	 * Title label holding the name of the channel
	 */
	protected Label title = new Label();

	/**
	 * Dynamically updating list of players in the lobby
	 */
	protected HBox players = new HBox();

	/**
	 * Holds messages received in the lobby chat
	 */
	protected TextArea chat = new TextArea();

	/**
	 * A text field the user may send their own messages from
	 */
	protected TextField messageBar = new TextField();

	/**
	 * Button that may be used to start the game if the user is the host
	 */
	protected Button startButton = new Button("Start");

	/**
	 * Button that may be used to exit the lobby
	 */
	protected Button leaveButton =  new Button("Leave");

	/**
	 * List property of users in the lobby bound to the players HBox
	 */
	protected ListProperty<String> users = new SimpleListProperty<>();

	/**
	 * Creates a new ActiveLobbyPane
	 */
	public ActiveLobbyPane() {
		super();
		build();
	}

	/**
	 * Initialises and configures the constituent nodes of the pane
	 */
	private void build() {
		this.setOpacity(0);
		this.getStyleClass().add("gameBox");
		this.setMinHeight(VBox.USE_PREF_SIZE);
		this.setMaxHeight(VBox.USE_PREF_SIZE);

		title.getStyleClass().add("title");

		chat.setEditable(false);
		chat.setWrapText(true);
		chat.getStyleClass().add("messages");
		chat.setMaxWidth(400);

		messageBar.setPromptText("Send Message");
		startButton.setOpacity(0);

		users.addListener((ListChangeListener<String>) change -> {
			while (change.next()) {
				for (String s : change.getRemoved()) {
					players.getChildren().removeIf(node -> ((Label) node).getText().equals(s));
				}

				for (String s : change.getAddedSubList()) {
					var label = new Label(s);
					label.getStyleClass().add("playerBox");
					players.getChildren().add(label);
				}
			}
		});

		StyleManager.styleCustomButton(startButton);
		StyleManager.styleCustomButton(leaveButton);

		BorderPane buttonPane = new BorderPane();
		buttonPane.setLeft(startButton);
		buttonPane.setRight(leaveButton);

		this.getChildren().addAll(title, players, chat, messageBar, buttonPane);
	}

	/**
	 * Unhides the Pane and configures it to the channel that has been joined
	 * @param name The name of the joined channel
	 */
	public void joinChannel(String name) {
		setOpacity(1);
		title.setText(name);

		chat.clear();
		displayMessage("Welcome to " + name);
		displayMessage("Type /nick to set your nickname");
	}

	/**
	 * Enables the start game button
	 */
	public void makeHost() {
		startButton.setOpacity(1);
	}

	/**
	 * Hides the pane; to be used when the user leaves the channel
	 */
	public void hide() {
		setOpacity(0);
		startButton.setOpacity(0);
	}

	/**
	 * Displays a received message in the chat box
	 * @param message The message to display
	 */
	public void displayMessage(String message) {
		chat.insertText(chat.getLength(), message + "\n");
	}

	/**
	 * Sets what should occur when the leave button is clicked
	 * @param r A Runnable to be run when the button is pressed
	 */
	public void setOnLeave(Runnable r) {
		leaveButton.setOnAction(e -> r.run());
	}

	/**
	 * Sets what should occur when the start button is clicked
	 * @param r A Runnable to be run when the button is pressed
	 */
	public void setOnStart(Runnable r) {
		startButton.setOnAction(e -> r.run());
	}

	/**
	 * Sets when a message is submitted in the messageBar
	 * @param c A functional interface to handle the message string
	 */
	public void setOnMessage(CommunicationsListener c) {
		messageBar.setOnAction(e -> { c.receiveCommunication(messageBar.getText());
			messageBar.clear();
		});
	}

	/**
	 * Getter method for the user property, so that the player list may be
	 * bound to an outside property
	 * @return The user property
	 */
	public ListProperty<String> userProperty() {
		return users;
	}

	/**
	 * Returns the contents of the chat
	 * @return The contents of the chat
	 */
	public String getChatContents() {
		return chat.getText();
	}
}
