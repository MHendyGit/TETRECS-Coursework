package uk.ac.soton.comp1206.scene;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.PieceBoard;
import uk.ac.soton.comp1206.game.GamePiece;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;


/**
 * Scene to display the instructions for the game as well as all the possible pieces.
 */
public class InstructionsScene extends BaseScene {

	private static final Logger logger = LogManager.getLogger(InstructionsScene.class);

	/**
	 * Create a new scene, passing in the GameWindow the scene will be displayed in
	 *
	 * @param gameWindow the game window
	 */
	public InstructionsScene(GameWindow gameWindow) {
		super(gameWindow);
	}

	/**
	 * Set up escape key listener to return to menu
	 */
	@Override
	public void initialise() {
		this.scene.setOnKeyPressed(e -> {
			if (e.getCode().equals(KeyCode.ESCAPE)) {
				gameWindow.startMenu();
			}
		});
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

		var holder = new VBox();
		holder.setAlignment(Pos.BASELINE_CENTER);

		var title = new Label("Instructions");
		title.getStyleClass().add("title");

		Image iImage = new Image(
				InstructionsScene.class.getResourceAsStream("/images/Instructions.png"));
		var instructions = new ImageView(iImage);

		var pieceHeader = new Label("Pieces");
		pieceHeader.getStyleClass().add("heading");

		var pieceDisplay = new GridPane();
		for (int i = 0; i < 5; i++) {
			for (int j = 0; j < 3; j++) {
				int pieceNum = j * 5 + i;
				var board = new PieceBoard(
						gameWindow.getWidth() / 15, gameWindow.getWidth() / 15);
				board.displayPiece(GamePiece.createPiece(pieceNum));
				pieceDisplay.add(board, i, j);
			}
		}

		double ratio = iImage.getWidth() / iImage.getHeight();
    	double imageHeight = gameWindow.getHeight() - 5 * gameWindow.getWidth() / 15;
		instructions.setFitHeight(imageHeight);
		instructions.setFitWidth(imageHeight * ratio);

		var pieceDisplayHolder = new HBox();
    	var padding = new Rectangle(gameWindow.getWidth() / 3, 0, Color.TRANSPARENT);
		pieceDisplayHolder.getChildren().addAll(padding, pieceDisplay);
		holder.getChildren().addAll(title, instructions, pieceHeader, pieceDisplayHolder);

		mainPane.setCenter(holder);
	}
}
