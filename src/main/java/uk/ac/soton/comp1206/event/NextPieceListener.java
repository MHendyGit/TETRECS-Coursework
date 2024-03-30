package uk.ac.soton.comp1206.event;

import uk.ac.soton.comp1206.game.Game;
import uk.ac.soton.comp1206.game.GamePiece;

/**
 * The NextPieceListener is used to handle the event of a new piece being provided by the game.
 */
public interface NextPieceListener {
	/**
	 * Handle a piece generated event
	 * @param piece the next piece
	 * @param fPiece the following piece
	 */
	public void nextPiece(GamePiece piece, GamePiece fPiece);
}
