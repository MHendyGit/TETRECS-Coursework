package uk.ac.soton.comp1206.component;

import uk.ac.soton.comp1206.game.GamePiece;

/**
 * A UI element providing a 3x3 board for displaying an incoming piece.
 */
public class PieceBoard extends GameBoard {

	/**
	 * Creates a new PieceBoard with the specified width and height
	 * @param width The width of the new element
	 * @param height The height of the new element
	 */
	public PieceBoard(double width, double height) {
		super(3, 3, width, height);
	}

	/**
	 * Removes the current piece from the board and displays a new piece.
	 * @param piece the new piece to display
	 */
	public void displayPiece(GamePiece piece) {
		grid.clear();
		grid.playPiece(piece, 1, 1);
	}

	/**
	 * Specify that this PieceBoard should display an indicator at its centre
	 */
	public void enableIndicator() {
		getBlock(1, 1).setIndicator(true);
	}
}
