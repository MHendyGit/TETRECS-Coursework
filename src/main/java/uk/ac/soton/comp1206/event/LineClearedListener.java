package uk.ac.soton.comp1206.event;

import uk.ac.soton.comp1206.component.GameBlockCoordinate;

import java.util.Set;

/**
 * The LineClearedListener allows a class to respond to one or more lines of
 * blocks being cleared
 */
public interface LineClearedListener {

	/**
	 * Handle a set of blocks being cleared
	 * @param coords A set of GameBlockCoordinates corresponding
	 *               to the cleared blocks
	 */
	public void clearedLine(Set<GameBlockCoordinate> coords);
}
