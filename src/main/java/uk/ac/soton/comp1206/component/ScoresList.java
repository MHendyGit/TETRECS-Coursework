package uk.ac.soton.comp1206.component;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ListProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.utility.StyleManager;

import java.util.ArrayList;

/**
 * A UI component for displaying a list of high scores
 */
public class ScoresList extends VBox {
	private static final Logger logger = LogManager.getLogger(ScoresList.class);

	/**
	 * A bindable property to hold the scores this component will display
	 */
	protected final ListProperty<Pair<String, Integer>> scores;

	/**
	 * Creates a new ScoresList element
	 */
	public ScoresList() {
		super();

		ArrayList<Pair<String, Integer>> scoresList = new ArrayList<>();
		ObservableList<Pair<String, Integer>> observableScoresList = FXCollections.observableList(scoresList);
		scores = new SimpleListProperty<>(observableScoresList);

		scores.addListener((ListChangeListener<Pair<String, Integer>>) change -> {
			logger.info("Revealing");
			reveal();
		});
	}

	/**
	 * Bind an external list of scores to the list that will be displayed in this component
	 * @param scoreBinding the external score property
	 */
	public void bindScores(ListProperty<Pair<String, Integer>> scoreBinding) {
		scores.bind(scoreBinding);
	}

	/**
	 * Populates the score list, then reveals the scores one by one
	 */
	private void reveal() {
		this.getChildren().clear();

		if (scores.isEmpty()) {
			logger.info("No scores to reveal");
			return;
		}

		int listLength = Math.min(10, scores.size());
		logger.info(listLength);

		for (int i = 0; i < listLength; i++) {
			var pair = scores.get(i);

      		var box = new BorderPane();
			var name = new Label(pair.getKey());
			var score = new Label(pair.getValue().toString());

			String colour = StyleManager.hueToHex(i * 36);
			name.getStyleClass().add("scorelist");
			name.setStyle("-fx-text-fill: " + colour);
			score.getStyleClass().add("scorelist");
			score.setStyle("-fx-text-fill: " + colour);

			box.setLeft(name);
			box.setRight(score);
			this.getChildren().add(box);

			double delay = 500 * i;
			var frame1 = new KeyFrame(Duration.millis(delay),
					new KeyValue(box.opacityProperty(), 0));
			var frame2 = new KeyFrame(Duration.millis(delay + 500),
					new KeyValue(box.opacityProperty(), 1));
			var timeline =  new Timeline(frame1, frame2);

			box.setOpacity(0);
			timeline.play();
		}
	}
}
