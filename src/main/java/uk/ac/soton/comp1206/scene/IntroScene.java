package uk.ac.soton.comp1206.scene;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;
import uk.ac.soton.comp1206.utility.Multimedia;


/**
 * Scene to display the logo on loading up the game
 */
public class IntroScene extends BaseScene {

	private static final Logger logger = LogManager.getLogger(InstructionsScene.class);

	/**
	 * Create a new scene, passing in the GameWindow the scene will be displayed in
	 *
	 * @param gameWindow the game window
	 */
	public IntroScene(GameWindow gameWindow) {
		super(gameWindow);
	}

	/**
	 * Play the intro sound effect
	 */
	@Override
	public void initialise() {
		Multimedia.playAudio("intro.mp3");
	}

	/**
	 * Build the logo element
	 */
	@Override
	public void build() {
		logger.info("Building Intro Scene");

		root = new GamePane(gameWindow.getWidth(),gameWindow.getHeight());

		var mainPane = new BorderPane();
		root.getChildren().add(mainPane);

		Image lImage = new Image(
				IntroScene.class.getResourceAsStream("/images/ECSGames.png"));
		var logo = new ImageView(lImage);

		double ratio =lImage.getHeight() / lImage.getWidth();
		double imageWidth = gameWindow.getWidth() / 3;
		logo.setFitWidth(imageWidth);
		logo.setFitHeight(imageWidth * ratio);

		mainPane.setCenter(logo);
		animate(logo);
	}

	/**
	 * Animates the logo image to fade in
	 * @param image The logo to fade in
	 */
	public void animate(ImageView image) {
		KeyFrame keyFrame1 = new KeyFrame(Duration.ZERO,
				new KeyValue(image.opacityProperty(), 0));
		KeyFrame keyFrame2 = new KeyFrame(Duration.seconds(5),
				new KeyValue(image.opacityProperty(), 1));

		Timeline fadeIn = new Timeline(keyFrame1, keyFrame2);
		fadeIn.play();
		fadeIn.setOnFinished(e -> gameWindow.startMenu());
	}
}
