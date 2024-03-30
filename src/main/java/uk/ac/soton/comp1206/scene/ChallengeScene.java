package uk.ac.soton.comp1206.scene;

import javafx.beans.property.IntegerProperty;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.GameBlock;
import uk.ac.soton.comp1206.component.GameBoard;
import uk.ac.soton.comp1206.component.PieceBoard;
import uk.ac.soton.comp1206.game.Game;
import uk.ac.soton.comp1206.game.GamePiece;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;

/**
 * The Single Player challenge scene. Holds the UI for the single player challenge mode in the game.
 */
public class ChallengeScene extends BaseScene {

    private static final Logger logger = LogManager.getLogger(ChallengeScene.class);
    protected Game game;

    /**
     * UI element to display the next piece
     */
    protected PieceBoard next;

    /**
     * UI element to display the piece after the next
     */
    protected PieceBoard following;

    /**
     * Create a new Single Player challenge scene
     * @param gameWindow the Game Window
     */
    public ChallengeScene(GameWindow gameWindow) {
        super(gameWindow);
        logger.info("Creating Challenge Scene");
        next = new PieceBoard(gameWindow.getWidth()/4, gameWindow.getWidth()/4 );
        following = new PieceBoard(gameWindow.getWidth()/6, gameWindow.getWidth()/6 );
    }

    /**
     * Build the Challenge window
     */
    @Override
    public void build() {
        logger.info("Building " + this.getClass().getName());

        setupGame();

        root = new GamePane(gameWindow.getWidth(),gameWindow.getHeight());

        var challengePane = new StackPane();
        challengePane.setMaxWidth(gameWindow.getWidth());
        challengePane.setMaxHeight(gameWindow.getHeight());
        challengePane.getStyleClass().add("menu-background");
        root.getChildren().add(challengePane);

        var mainPane = new BorderPane();
        challengePane.getChildren().add(mainPane);

        var board = new GameBoard(game.getGrid(),gameWindow.getWidth()/2,gameWindow.getWidth()/2);
        mainPane.setCenter(board);

        //Handle block on gameboard grid being clicked
        board.setOnBlockClick(this::blockClicked);

        var sidebar = new VBox();
        var scoreLbl = addBoundLabel("Score:", game.getScoreProperty(), sidebar);
        var levelLbl = addBoundLabel("Level:", game.getLevelProperty(), sidebar);
        var livesLbl = addBoundLabel("Lives:", game.getLivesProperty(), sidebar);
        var multiplierLbl = addBoundLabel("Multiplier:", game.getMultiplierProperty(), sidebar);

        sidebar.getChildren().addAll(next, following);

        mainPane.setRight(sidebar);
    }

    /**
     * Handle when a block is clicked
     * @param gameBlock the Game Block that was clocked
     */
    private void blockClicked(GameBlock gameBlock) {
        game.blockClicked(gameBlock);
    }

    /**
     * Setup the game object and model
     */
    public void setupGame() {
        logger.info("Starting a new challenge");

        //Start new game
        game = new Game(5, 5);
    }

    /**
     * Initialise the scene and start the game
     */
    @Override
    public void initialise() {
        logger.info("Initialising Challenge");
        game.setNextPieceListener(this::nextPiece);
        game.start();

        this.scene.setOnKeyPressed(e -> {
            if (e.getCode().equals(KeyCode.ESCAPE)) {
                gameWindow.startMenu();
            }
        });

    }

    /**
     * Creates a label bound to an IntegerProperty, with a second label giving it a name
     * @param name the name of the field that will appear next to the value
     * @param property the property to bind the value to
     * @param parent the parent node to add the labels to
     * @return the label bound to the property
     */
    private Label addBoundLabel(String name, IntegerProperty property, VBox parent) {
        var nameLbl = new Label(name);
        var label = new Label();
        label.getStyleClass().add("score");
        var box = new HBox();
        label.textProperty().bind(property.asString());
        box.getChildren().addAll(nameLbl, label);
        parent.getChildren().add(box);
        return label;
    }

    /**
     * Method implementing the NextPieceListener interface that sets the Scene's PieceBoards to
     * the next pieces
     * @param piece the next piece to display
     * @param fPiece the piece after the next to display
     */
    private void nextPiece(GamePiece piece, GamePiece fPiece) {
        next.displayPiece(piece);
        following.displayPiece(fPiece);
    }

}
