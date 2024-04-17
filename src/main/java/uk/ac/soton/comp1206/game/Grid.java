package uk.ac.soton.comp1206.game;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * The Grid is a model which holds the state of a game board. It is made up of a set of Integer values arranged in a 2D
 * arrow, with rows and columns.
 *
 * Each value inside the Grid is an IntegerProperty can be bound to enable modification and display of the contents of
 * the grid.
 *
 * The Grid contains functions related to modifying the model, for example, placing a piece inside the grid.
 *
 * The Grid should be linked to a GameBoard for it's display.
 */
public class Grid {

    /**
     * The number of columns in this grid
     */
    private final int cols;

    /**
     * The number of rows in this grid
     */
    private final int rows;

    /**
     * The grid is a 2D arrow with rows and columns of SimpleIntegerProperties.
     */
    private final SimpleIntegerProperty[][] grid;

    /**
     * Create a new Grid with the specified number of columns and rows and initialise them
     * @param cols number of columns
     * @param rows number of rows
     */
    public Grid(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;

        //Create the grid itself
        grid = new SimpleIntegerProperty[cols][rows];

        //Add a SimpleIntegerProperty to every block in the grid
        for(var y = 0; y < rows; y++) {
            for(var x = 0; x < cols; x++) {
                grid[x][y] = new SimpleIntegerProperty(0);
            }
        }
    }

    /**
     * Get the Integer property contained inside the grid at a given row and column index. Can be used for binding.
     * @param x column
     * @param y row
     * @return the IntegerProperty at the given x and y in this grid
     */
    public IntegerProperty getGridProperty(int x, int y) {
        return grid[x][y];
    }

    /**
     * Update the value at the given x and y index within the grid
     * @param x column
     * @param y row
     * @param value the new value
     */
    public void set(int x, int y, int value) {
        grid[x][y].set(value);
    }

    /**
     * Get the value represented at the given x and y index within the grid
     * @param x column
     * @param y row
     * @return the value
     */
    public int get(int x, int y) {
        try {
            //Get the value held in the property at the x and y index provided
            return grid[x][y].get();
        } catch (ArrayIndexOutOfBoundsException e) {
            //No such index
            return -1;
        }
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
     * Test whether a piece can be played at the coordinates given.
     * A piece may not overlap an existing piece or go out of bounds.
     * @param piece the piece to test
     * @param x the x coordinate of the centre of the piece
     * @param y the y coordinate of the centre of the piece
     * @return true if the piece may be played, false if not
     */
    public boolean canPlayPiece(GamePiece piece, int x, int y) {
        int[][] blocks = piece.getBlocks();
        int off = Math.floorDiv(blocks.length, 2);

        for (int i = 0; i < blocks.length; i++) {
            for (int j = 0; j < blocks.length; j++) {
                if (get(x - off + i, y - off + j) != 0 && blocks[i][j] != 0) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Writes the value of the piece into the grid
     * Should only be run if canPlayPiece() returns true with the same args
     * @param piece the piece to play
     * @param x the x coordinate of the centre of the piece
     * @param y the y coordinate of the centre of the piece
     */
    public void playPiece(GamePiece piece, int x, int y) {
        int[][] blocks = piece.getBlocks();
        int value = piece.getValue();
        int off = Math.floorDiv(blocks.length, 2);

        for (int i = 0; i < blocks.length; i++) {
            for (int j = 0; j < blocks.length; j++) {
                if (blocks[i][j] != 0) {
                    set(x - off + i, y - off + j, value);
                }
            }
        }
    }

    /**
     * Sets every cell in the grid to zero. Used for clearing the PieceBoard
     * to show a new incoming piece.
     */
    public void clear() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                set(i, j, 0);
            }
        }
    }

    /**
     * Converts the contents of the grid to a string representation understandable
     * by the server
     * @return The string representation of the grid
     */
    public String toString() {
        StringBuilder stringRep = new StringBuilder();

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                stringRep.append(" ");
                stringRep.append(get(i, j));
            }
        }

        return stringRep.toString();
    }

    /**
     * Loads the grid with values received from the server
     * @param stringRep The string representation of the grid
     */
    public void fromString(String stringRep) {
        String[] values = stringRep.split(" ");

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                int index = i * 5 + j;
                int value = Integer.parseInt(values[index]);
                set(i, j, value);
            }
        }
    }
}
