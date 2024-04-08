package uk.ac.soton.comp1206.scene;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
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
     * The main board where pieces are played
     */
    protected GameBoard board;

    /**
     * UI element to display the next piece
     */
    protected PieceBoard next;

    /**
     * UI element to display the piece after the next
     */
    protected PieceBoard following;

    /**
     * The x coordinate of the block currently aimed at
     */
    protected int x = 0;

    /**
     * The y coordinate of the block currently aimed at
     */
    protected int y = 0;

    /**
     * Bar representing the amount of time the player has left to place a piece
     */
    protected Rectangle timerBar;

    /**
     * Timeline used to animate the timerBar
     */
    protected Timeline timerAnimation;

    /**
     * Create a new Single Player challenge scene
     * @param gameWindow the Game Window
     */
    public ChallengeScene(GameWindow gameWindow) {
        super(gameWindow);
        logger.info("Creating Challenge Scene");
        next = new PieceBoard(gameWindow.getWidth()/4, gameWindow.getWidth()/4 );
        following = new PieceBoard(gameWindow.getWidth()/6, gameWindow.getWidth()/6 );
        timerBar = new Rectangle(gameWindow.getWidth(), 200, Color.GREEN);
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

        board = new GameBoard(game.getGrid(),gameWindow.getWidth()/2,gameWindow.getWidth()/2);
        mainPane.setCenter(board);

        //Handle block on gameboard grid being clicked
        board.setOnBlockClick(this::blockClicked);
        board.reactToHover();

        var sidebar = new VBox();
        var scoreLbl = addBoundLabel("Score:", game.getScoreProperty(), sidebar);
        var levelLbl = addBoundLabel("Level:", game.getLevelProperty(), sidebar);
        var livesLbl = addBoundLabel("Lives:", game.getLivesProperty(), sidebar);
        var multiplierLbl = addBoundLabel("Multiplier:", game.getMultiplierProperty(), sidebar);

        next.enableIndicator();
        sidebar.getChildren().addAll(next, following);

        mainPane.setRight(sidebar);

        mainPane.setBottom(timerBar);

        //Set bindings
        board.setOnMouseClicked((e) -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                game.rotateCurrentPiece(true);
            }
        });

        next.setOnMouseClicked((e) -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                game.rotateCurrentPiece(true);
            }
        });

        following.setOnMouseClicked((e) -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                game.swapCurrentPiece();
            }
        });
    }

    /**
     * Handle when a block is clicked
     * @param gameBlock the Game Block that was clocked
     */
    private void blockClicked(GameBlock gameBlock) {
        x = gameBlock.getX();
        y = gameBlock.getY();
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
        game.setLineClearedListener(coords -> board.fadeOut(coords));
        game.setGameLoopListener(this::onGameLoop);
        game.start();

        scene.setOnKeyPressed(this::handleKeyPress);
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

    /**
     * Handle the pressing of any key within the scene, calling the relevant Game methods to
     * allow for keyboard control of the game
     * @param e The key press event
     */
    private void handleKeyPress(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code.equals(KeyCode.W) || code.equals(KeyCode.UP)) {
            y = (y + 4) % 5;
            board.highlight(x, y);
        } else if (code.equals(KeyCode.S) || code.equals(KeyCode.DOWN)) {
            y = (y + 1) % 5;
            board.highlight(x, y);
        } else if (code.equals(KeyCode.A) || code.equals(KeyCode.LEFT)) {
            x = (x + 4) % 5;
            board.highlight(x, y);
        } else if (code.equals(KeyCode.D) || code.equals(KeyCode.RIGHT)) {
            x = (x + 1) % 5;
            board.highlight(x, y);
        } else if (code.equals(KeyCode.X) || code.equals(KeyCode.ENTER)) {
            game.blockClicked(board.getBlock(x, y));
        } else if (code.equals(KeyCode.Q) || code.equals(KeyCode.Z) || code.equals(KeyCode.OPEN_BRACKET)) {
            game.rotateCurrentPiece(false);
        } else if (code.equals(KeyCode.E) || code.equals(KeyCode.C) || code.equals(KeyCode.CLOSE_BRACKET)) {
            game.rotateCurrentPiece(true);
        } else if (code.equals(KeyCode.R) || code.equals(KeyCode.SPACE)) {
            game.swapCurrentPiece();
        } else if (code.equals(KeyCode.ESCAPE)) {
            gameWindow.startMenu();
        } else {
            return;
        }
        logger.info("Key " + e.getCode().toString() + " pressed");
    }

    /**
     * Intialises the animation to be played to display the timer
     * @param delay the duration of the timer
     */
    private void onGameLoop(long delay) {
        if (timerAnimation != null) {
            timerAnimation.stop();
        }

        var widthFrame1 = new KeyFrame(Duration.ZERO,
                new KeyValue(timerBar.widthProperty(), gameWindow.getWidth()));
        var colourFrame1 = new KeyFrame(Duration.ZERO,
                new KeyValue(timerBar.fillProperty(), Color.GREEN));
        var widthFrame2 = new KeyFrame(Duration.millis(delay),
                new KeyValue(timerBar.widthProperty(), 0));
        var colourFrame2 = new KeyFrame(Duration.millis(delay),
                new KeyValue(timerBar.fillProperty(), Color.RED));

        timerAnimation = new Timeline(widthFrame1, colourFrame1, widthFrame2, colourFrame2);
        timerAnimation.play();
    }
}
