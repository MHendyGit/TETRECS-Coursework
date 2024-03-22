package uk.ac.soton.comp1206.game;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.component.GameBlock;
import uk.ac.soton.comp1206.component.GameBlockCoordinate;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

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
     * Random object used to generate the next piece
     */
    protected final Random r = new Random();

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
        nextPiece();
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
            grid.playPiece(currentPiece, x, y);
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
    private GamePiece spawnPiece() {
        GamePiece gp = GamePiece.createPiece(r.nextInt(GamePiece.PIECES));
        logger.info("Spawned piece: " + gp.toString());
        return gp;
    }

    /**
     * Replaces the current piece with a new piece
     */
    private void nextPiece() {
        currentPiece = spawnPiece();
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

        for (GameBlockCoordinate gbc : toClear) {
            grid.set(gbc.getX(), gbc.getY(), 0);
        }
    }


}
