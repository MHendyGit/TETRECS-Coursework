package uk.ac.soton.comp1206.event;

/**
 * The GameLoopListener allows a class to handle the event of a
 * gameLoop starting
 */
public interface GameLoopListener {

	/**
	 * Handle a gameLoop starting
	 * @param delay The duration of this gameLoop
	 */
	public void onGameLoop(long delay);
}
