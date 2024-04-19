package uk.ac.soton.comp1206.game;


import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.network.Communicator;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * An adapted Game class to allow the game to integrate with the server
 */
public class MultiplayerGame extends Game {

	private static final Logger logger = LogManager.getLogger(MultiplayerGame.class);

	/**
	 * Communicator for requesting and receiving pieces from the server
	 */
	protected final Communicator communicator;

	/**
	 * A queue holding the next 5 pieces issued by the server
	 */
	protected Queue<Integer> pieceQueue = new LinkedList<>();

	/**
	 * Holds a list of the multiplayer scores, so they may be retrieved by the ScoreScene
	 */
	protected List<Pair<String, Integer>> multiplayerScores;

	/**
	 * Create a new multiplayer game with the specified rows and columns. Creates a corresponding grid model.
	 *
	 * @param cols number of columns
	 * @param rows number of rows
	 * @param communicator the communicator to use for server communication
	 */
	public MultiplayerGame(int cols, int rows, Communicator communicator) {
		super(cols, rows);

		this.communicator = communicator;
		setListeners();
		initialiseServerUpdates();

		for (int i = 0; i < 5; i++) {
			communicator.send("PIECE");
		}
	}

	/**
	 * Overrides the Game's spawnPiece method to retrieve from the queue populated
	 * by the server, instead of generated with a random number
	 * @return The next piece issued by the server
	 */
	protected GamePiece spawnPiece() {
		GamePiece gp;

		if (!pieceQueue.isEmpty()) {
			gp = GamePiece.createPiece(pieceQueue.poll());
			communicator.send("PIECE");

		} else {
			logger.info("Queue empty, waiting for server");
			try {
				Thread.sleep(500);
			} catch (InterruptedException ignored) {}
			gp = spawnPiece();
		}

		//Send an update of the board, since the request for a new piece will be
		//due to a piece being played
		sendBoardUpdate();
		return  gp;
	}

	/**
	 * Adds listeners to the communicator for handling multiplayer communications
	 */
	private void setListeners() {
		communicator.addListener(response -> {
			String[] fields = response.split(" ", 2);
			String command = fields[0];
			String data;
			if (fields.length == 2) {
				data = fields[1];
			} else {
				data = "";
			}

			logger.info("Command received - " + command);

			switch (command) {
				case "PIECE" -> queuePiece(data);
				case "DIE" -> communicator.send("SCORES");
			}
		});
	}

	/**
	 * Add a piece to the queue of pieces
	 * @param value The piece to queue
	 */
	private void queuePiece(String value) {
		pieceQueue.offer(Integer.parseInt(value));
	}

	/**
	 * Set up listeners to send updates to the server when the player's score or lives are
	 * changed
	 */
	protected void initialiseServerUpdates() {
		score.addListener((property, oldValue, newValue) -> {
			communicator.send("SCORE " + newValue);
			sendBoardUpdate();
		});

		lives.addListener((property, oldValue, newValue) -> {
			if (newValue.intValue() > -1) {
				communicator.send("LIVES " + newValue);
			}
		});
	}

	/**
	 * Send an update of the state of the board to the server
	 */
	protected void sendBoardUpdate() {
		communicator.send("BOARD" + grid.toString());
	}

	/**
	 * Overrides endGame to also send the DIE message to the server
	 */
	public void endGame() {
		super.endGame();

		communicator.send("DIE");
	}

	/**
	 * Updates the multiplayerScores property so it may be accessed by the scoreScene
	 * at the end of the game
	 * @param scores The new list of scores
	 */
	public void updateScores(List<Pair<String, Integer>> scores) {
		multiplayerScores = scores;
	}

	/**
	 * Allows the scoreScene to access the multiPlayerScores
	 * @return The list of scores
	 */
	public List<Pair<String, Integer>> getMultiplayerScores() {
		return multiplayerScores;
	}
}
