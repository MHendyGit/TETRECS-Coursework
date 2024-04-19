package uk.ac.soton.comp1206.component;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import uk.ac.soton.comp1206.utility.StyleManager;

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
		this.setStyle("-fx-padding: 10");

		var secondBox = new VBox();
		secondBox.setAlignment(Pos.BASELINE_CENTER);

		var nameLbl = new Label(name);
		nameLbl.getStyleClass().add("instructions");

		var livesLbl = new Label();
		livesLbl.textProperty().bind(lives.asString());
		livesLbl.getStyleClass().add("instructions");
		livesLbl.setStyle("-fx-text-fill: yellow;");

    	var nameAndLives = new BorderPane();
		nameAndLives.setLeft(nameLbl);
		nameAndLives.setRight(livesLbl);

		var scoreLbl = new Label();
		scoreLbl.getStyleClass().add("score");

		var tempProperty = new SimpleIntegerProperty();
		StyleManager.prettyBind(score, tempProperty);
		scoreLbl.textProperty().bind(tempProperty.asString());

		secondBox.getChildren().addAll(nameAndLives, scoreLbl);
		this.getChildren().addAll(board, secondBox);

		lives.addListener((property, oldVal, newVal) -> {
			if (newVal.intValue() == -1) {
				nameAndLives.getChildren().remove(livesLbl);
				scoreLbl.getStyleClass().add("deadscore");
			}

		});
	}

	/**
	 * Set method for the score property
	 * @param score the new score
	 */
	public void setScore(Integer score) {
		this.score.set(score);
	}

	/**
	 * Set method for the board property
	 * @param board A string representation of the board
	 */
	public void setBoard(String board){
		boardState = board;
		this.board.grid.fromString(board);
	}

	/**
	 * Set method for the lives property
	 * @param lives The new number of lives
	 */
	public void setLives(Integer lives) {
		this.lives.set(lives);
	}
}
