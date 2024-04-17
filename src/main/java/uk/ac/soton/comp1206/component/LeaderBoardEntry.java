package uk.ac.soton.comp1206.component;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * A single entry in the LeaderBoard with the ability to display a name, life count,
 * score and small GameBoard, with set methods for each
 */
public class LeaderBoardEntry extends VBox {

	/**
	 * Holds the score of the player
	 */
	protected IntegerProperty score = new SimpleIntegerProperty();

	/**
	 * Holds the number of lives of the player
	 */
	protected IntegerProperty lives = new SimpleIntegerProperty();

	/**
	 * Represents the board state of the player
	 */
	protected String boardState = "";

	/**
	 * Shows the players board
	 */
	protected GameBoard board = new GameBoard(5, 5, 100, 100);

	/**
	 * Creates a single entry in the LeaderBoard
	 * @param name The name of the player the entry represents
	 */
	public LeaderBoardEntry(String name) {
		super();

		var nameLbl = new Label(name);
		var livesLbl = new Label();
		livesLbl.textProperty().bind(lives.asString());
		var nameAndLives = new HBox();
		nameAndLives.getChildren().addAll(nameLbl, livesLbl);

		var scoreLbl = new Label();
		scoreLbl.textProperty().bind(score.asString());

		this.getChildren().addAll(board, nameAndLives, scoreLbl);

		lives.addListener((property, oldVal, newVal) -> {
			if (newVal.intValue() == -1) {
				nameAndLives.getChildren().remove(livesLbl);
			}

		});
	}

	public void setScore(Integer score) {
		this.score.set(score);
	}

	public void setBoard(String board){
		boardState = board;
		this.board.grid.fromString(board);
	}

	public void setLives(Integer lives) {
		this.lives.set(lives);
	}
}
