package uk.ac.soton.comp1206.component;

import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.scene.layout.VBox;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * A display that shows the ordered standing of the players, with their
 * names, scores, lives and board states.
 */
public class LeaderBoard extends VBox {

	protected final static Logger logger = LogManager.getLogger(LeaderBoard.class);

	/**
	 * Holds the scores of all players
	 */
	protected final ListProperty<Pair<String, Integer>> scores;

	/**
	 * Holds the lives of all players
	 */
	protected final ListProperty<Pair<String, Integer>> lives;

	/**
	 * Holds a representation of the boards of all players
	 */
	protected final ListProperty<Pair<String, String>> boards;

	/**
	 * HashMap allowing each entry in the leaderboard to be accessible by
	 * the player's name
	 */
	protected HashMap<String, LeaderBoardEntry> players = new HashMap<>();

	/**
	 * Creates a LeaderBoard node
	 */
	public LeaderBoard() {
		super();

		scores = new SimpleListProperty<>(FXCollections.observableList(new ArrayList<>()));
		lives = new SimpleListProperty<>(FXCollections.observableList(new ArrayList<>()));
		boards = new SimpleListProperty<>(FXCollections.observableList(new ArrayList<>()));

		setListeners();
	}

	/**
	 * Set the listeners to handle updates to the data leaderboard displayed
	 */
	private void setListeners() {
		scores.addListener(
				(ListChangeListener<Pair<String, Integer>>) change -> {
					  while (change.next()) {
						  for (Pair<String, Integer> pair : change.getList()) {
							  players.get(pair.getKey()).toFront();
						  }

						  for (Pair<String, Integer> pair : change.getAddedSubList()) {
							  LeaderBoardEntry entry = players.get(pair.getKey());
							  if (entry != null) {
								  entry.setScore(pair.getValue());
							  } else {
								  entry = new LeaderBoardEntry(pair.getKey());
								  entry.setScore(pair.getValue());
								  players.put(pair.getKey(), entry);
								  this.getChildren().add(entry);
							  }
						  }
					  }
				});

		lives.addListener(
				(ListChangeListener<Pair<String, Integer>>) change -> {
					while (change.next()) {
						for (Pair<String, Integer> pair : change.getAddedSubList()) {
							LeaderBoardEntry entry = players.get(pair.getKey());
							if (entry != null) {
								entry.setLives(pair.getValue());
							} else {
								entry = new LeaderBoardEntry(pair.getKey());
								entry.setLives(pair.getValue());
								players.put(pair.getKey(), entry);
								this.getChildren().add(entry);
							}
						}
					}
				});

		boards.addListener(
				(ListChangeListener<Pair<String, String>>) change -> {
					while (change.next()) {
						for (Pair<String, String> pair : change.getAddedSubList()) {
							LeaderBoardEntry entry = players.get(pair.getKey());
							if (entry != null) {
								entry.setBoard(pair.getValue());
							} else {
								entry = new LeaderBoardEntry(pair.getKey());
								entry.setBoard(pair.getValue());
								players.put(pair.getKey(), entry);
								this.getChildren().add(entry);
							}
						}
					}
				});
	}

	/**
	 * Accept data on all players scores and lives, and update the ListProperties if
	 * required
	 * @param data The data to accept
	 */
	public void acceptScores(String data) {
		logger.info("Accepting scores");
		String[] lines = data.split("\n");

		for (String line : lines) {
			String[] entries = line.split(":");
			String name = entries[0];
			Integer score = Integer.parseInt(entries[1]);
			int life;
			if (entries[2].equals("DEAD")) {
				life = -1;
			} else {
				life = Integer.parseInt(entries[2]);
			}

			if (scores.size() != lines.length) {
				scores.add(new Pair<>(name, score));
				scores.sort((o1, o2) -> o2.getValue() - o1.getValue());
				lives.add(new Pair<>(name, life));

			} else {
				if (scores.removeIf(pair -> pair.getKey().equals(name) && !pair.getValue().equals(score))) {
					scores.add(new Pair<>(name, score));
					scores.sort((o1, o2) -> o2.getValue() - o1.getValue());
				}
				if (lives.removeIf(pair -> pair.getKey().equals(name) && !pair.getValue().equals(life))) {
					lives.add(new Pair<>(name, life));
				}
			}
		}
	}

	/**
	 * Accept data on a player's board, and update the ListProperty if
	 * required
	 * @param data The data to accept
	 */
	public void acceptBoards(String data) {
		logger.info("Accepting board");
		String[] entries = data.split(":");
		String name = entries[0];
		String board = entries[1];

		boolean exists = false;
		for (Pair<String, String> entry : boards) {
			if (entry.getKey().equals(name)) {
				exists = true;
			}
		}
		if (!exists) {
			boards.add(new Pair<>(name, board));

		} else {
			if (boards.removeIf(pair -> pair.getKey().equals(name) && !pair.getValue().equals(board))) {
				boards.add(new Pair<>(name, board));
			}
		}
	}

	/**
	 * Returns the list of scores
	 * @return the list of scores
	 */
	public List<Pair<String, Integer>> getScores() {
		return scores;
	}
}
