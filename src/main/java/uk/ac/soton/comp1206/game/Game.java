package uk.ac.soton.comp1206.game;

import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.GameBlock;
import uk.ac.soton.comp1206.component.GameBlockCoordinate;
import uk.ac.soton.comp1206.event.GameLoopListener;
import uk.ac.soton.comp1206.event.LineClearedListener;
import uk.ac.soton.comp1206.event.NextPieceListener;
import uk.ac.soton.comp1206.utility.Multimedia;

import java.util.*;

/**
 * The Game class handles the main logic, state and properties of the TetrECS game. Methods to manipulate the game state
 * and to handle actions made by the player should take place inside this class.
 */
public class Game {

    private static final Logger logger = LogManager.getLogger(Game.class);

    /**
     * Number of rows
     */
    protected final int rows;

    /**
     * Number of columns
     */
    protected final int cols;

    /**
     * The grid model linked to the game
     */
    protected final Grid grid;

    /**
     * The current piece to be played
     */
    protected GamePiece currentPiece;

    /**
     * The piece to be played after the current piece
     */
    protected GamePiece followingPiece;

    /**
     * Random object used to generate the next piece
     */
    protected final Random r = new Random();

    /**
     * Bindable property holding the user's score
     */
    protected IntegerProperty score = new SimpleIntegerProperty(0);

    /**
     * Bindable property holding the user's current level
     */
    protected IntegerProperty level = new SimpleIntegerProperty(0);

    /**
     * Bindable property holding the user's number of lives
     */
    protected IntegerProperty lives = new SimpleIntegerProperty(3);

    /**
     * Bindable property holding the user's current multiplier
     */
    protected IntegerProperty multiplier = new SimpleIntegerProperty(1);

    /**
     * Listener to  be called every time the next piece to be played is updated
     */
    protected NextPieceListener nextPieceListener;

    /**
     * Listener to be called every time a line is cleared
     */
    protected LineClearedListener lineClearedListener;

    /**
     * Timer used to schedule gameLoops
     */
    protected Timer timer;

    /**
     * Listener to be called every time a gameLoop is scheduled
     */
    protected GameLoopListener gameLoopListener;

    /**
     * Create a new game with the specified rows and columns. Creates a corresponding grid model.
     * @param cols number of columns
     * @param rows number of rows
     */
    public Game(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;

        //Create a new grid model to represent the game state
        this.grid = new Grid(cols,rows);
    }

    /**
     * Start the game
     */
    public void start() {
        logger.info("Starting game");
        initialiseGame();
    }

    /**
     * Initialise a new game and set up anything that needs to be done at the start
     */
    public void initialiseGame() {
        logger.info("Initialising game");
        Multimedia.playMusic("game.wav");
        followingPiece = spawnPiece();
        nextPiece();
        resetTimer();
    }

    /**
     * Handle what should happen when a particular block is clicked
     * @param gameBlock the block that was clicked
     */
    public void blockClicked(GameBlock gameBlock) {
        //Get the position of this block
        int x = gameBlock.getX();
        int y = gameBlock.getY();

        if (grid.canPlayPiece(currentPiece, x, y)) {
            resetTimer();
            grid.playPiece(currentPiece, x, y);
            Multimedia.playAudio("place.wav");
            logger.info("Playing " + currentPiece.toString());
            nextPiece();
            afterPiece();
        }
    }

    /**
     * Get the grid model inside this game representing the game state of the board
     * @return game grid model
     */
    public Grid getGrid() {
        return grid;
    }

    /**
     * Get the number of columns in this game
     * @return number of columns
     */
    public int getCols() {
        return cols;
    }

    /**
     * Get the number of rows in this game
     * @return number of rows
     */
    public int getRows() {
        return rows;
    }

    /**
     * Creates a random piece
     * @return the random piece
     */
    protected GamePiece spawnPiece() {
        logger.info("spawning piece");
        GamePiece gp = GamePiece.createPiece(r.nextInt(GamePiece.PIECES));
        logger.info("Spawned piece: " + gp.toString());
        return gp;
    }

    /**
     * Replaces the current piece with a new piece
     */
    private void nextPiece() {
        currentPiece = followingPiece;
        followingPiece = spawnPiece();
        notifyListener();
    }

    /**
     * After playing a piece, identify and remove any lines on the grid
     */
    private void afterPiece() {
        int lines = 0;
        Set<GameBlockCoordinate> toClear = new HashSet<>();

        boolean clearLine;
        for (int i = 0; i < grid.getRows(); i++) {
            clearLine = true;
            for (int j = 0; j < grid.getCols(); j++) {
                if (grid.get(i, j) == 0) { clearLine = false; }
            }
            if (clearLine) {
                for (int j = 0; j < grid.getCols(); j++) { toClear.add(new GameBlockCoordinate(i, j)); }
                lines++;
            }
        }

        for (int i = 0; i < grid.getCols(); i++) {
            clearLine = true;
            for (int j = 0; j < grid.getRows(); j++) {
                if (grid.get(j, i) == 0) { clearLine = false; }
            }
            if (clearLine) {
                for (int j = 0; j < grid.getRows(); j++) { toClear.add(new GameBlockCoordinate(j, i)); }
                lines++;
            }
        }

        lineClearedListener.clearedLine(toClear);

        for (GameBlockCoordinate gbc : toClear) {
            grid.set(gbc.getX(), gbc.getY(), 0);
        }

        if (lines != 0) {
            Multimedia.playAudio("clear.wav");
            score(lines, toClear.size());
            multiplier.set(multiplier.get() + 1);
            if (level.get() != Math.floorDiv(score.get(), 1000)) {
                level.set(Math.floorDiv(score.get(), 1000));
                Multimedia.playAudio("level.wav");
            }
        } else { multiplier.set(1); }
    }

    /**
     * Returns the property representing the player's score
     * @return the property representing the player's score
     */
    public IntegerProperty getScoreProperty() {
        return score;
    }

    /**
     * Returns the property representing the player's lives
     * @return the property representing the player's lives
     */
    public IntegerProperty getLevelProperty() {
        return level;
    }

    /**
     * Returns the property representing the player's lives
     * @return the property representing the player's lives
     */
    public IntegerProperty getLivesProperty() {
        return lives;
    }

    /**
     * Returns the property representing the player's multiplier
     * @return the property representing the player's multiplier
     */
    public IntegerProperty getMultiplierProperty() {
        return multiplier;
    }

    /**
     * Calculates and updates the player's new score after clearing at least one line
     * @param lines the number of lines cleared by the move
     * @param blocks the number of blocks cleared by the move
     */
    private void score(int lines, int blocks) {
        int gain = lines * blocks * 10 * multiplier.get();
        if (gain != 0) {
            logger.info("Gained: " + gain);
            score.set(score.get() + gain);
        }
    }

    /**
     * Sets the functional interface that will have its method called on the generation of
     * a new piece
     * @param nextPieceListener the functional interface to be called.
     */
    public void setNextPieceListener(NextPieceListener nextPieceListener) {
        this.nextPieceListener = nextPieceListener;
    }

    /**
     * Notifies the NextPieceListener when a change is made to the current or following piece
     */
    public void notifyListener() {
        nextPieceListener.nextPiece(currentPiece, followingPiece);
    }

    /**
     * Rotates the current piece left or right, then notifies the NextPieceListener
     * @param right whether the piece should be rotated right or not
     */
    public void rotateCurrentPiece(boolean right) {
        Multimedia.playAudio("rotate.wav");
        if (right) {
            currentPiece.rotate();
        } else {
            currentPiece.rotate(3);
        }
        notifyListener();
    }

    /**
     *  Swaps the current and following pieces
     */
    public void swapCurrentPiece() {
        Multimedia.playAudio("transition.wav");
        GamePiece temp = currentPiece;
        currentPiece = followingPiece;
        followingPiece = temp;
        notifyListener();
    }

    /**
     * Sets the functional interface that will have its method called when a line is cleared
     * @param lineClearedListener the functional interface to be called.
     */
    public void setLineClearedListener(LineClearedListener lineClearedListener) {
        this.lineClearedListener = lineClearedListener;
    }

    /**
     * Returns the delay before the player will lose a life
     * @return the delay in milliseconds
     */
    private long getTimerDelay() {
        return Math.max(2500,
                12000 - 500 * level.get());
    }

    /**
     * Clears any currently scheduled tasks and schedules the next life loss after the
     * game's current delay
     */
    private void resetTimer() {
        logger.info("Resetting Timer");
        long delay = getTimerDelay();

        if (timer != null) {
            timer.cancel();
        }
        timer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(Game.this::gameLoop);
            }
        };
        timer.schedule(task, delay);
        gameLoopListener.onGameLoop(delay);
    }

    /**
     * Causes the player to lose a life, replaces their piece and resets their multiplier
     */
    private void gameLoop () {
        logger.info("Time up - gameLooping");
        lives.set(lives.get() - 1);
        Multimedia.playAudio("lifelose.wav");

        if (lives.get() < 0) {
            logger.info("Game lost");
            Multimedia.playAudio("fail.wav");
            endGame();
            gameLoopListener.onGameLoop(-1); //Notify ChallengeScene game is over
            return;
        }

        nextPiece();
        multiplier.set(1);
        resetTimer();
    }

    /**
     * Sets the functional interface that will have its method called when a gameLoop is
     * scheduled
     * @param gameLoopListener the functional interface to be called
     */
    public void setGameLoopListener(GameLoopListener gameLoopListener) {
        this.gameLoopListener = gameLoopListener;
    }

    /**
     * Ends the game and cleans up, stopping the gameLoop
     */
    public void endGame() {
        if (timer != null) {
            timer.cancel();
        }
    }
}
