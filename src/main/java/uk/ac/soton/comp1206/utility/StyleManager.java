package uk.ac.soton.comp1206.utility;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Utility class with a number of static methods for configuring the
 * cosmetics of the game
 */
public class StyleManager {

	/**
	 * Styles a button for the menu
	 * @param b The button to style
	 */
	public static void styleButton(Button b) {
		b.getStyleClass().add("menuItem");
		b.setBackground(null);

		b.setOnMouseEntered(e -> {
			Multimedia.playAudio("rotate.wav");
		});
	}

	/**
	 * Styles a button for the channel list
	 * @param b The button to style
	 */
	public static void styleChannelItem(Button b) {
		b.getStyleClass().add("channelItem");
		b.setBackground(null);

		b.setOnMouseEntered(e -> {
			Multimedia.playAudio("rotate.wav");
		});
	}

	/**
	 * Styles a custom button for use anywhere else
	 * @param b The button to style
	 */
	public static void styleCustomButton(Button b) {
		b.getStyleClass().add("customButton");
		b.setBackground(null);

		b.setOnMouseEntered(e -> {
			Multimedia.playAudio("rotate.wav");
		});
	}

	/**
	 * Converts a hue to a hexadecimal string, since javaFX css parser
	 * does not support hsl() colour declaration.
	 * @param hue The colour's hue
	 * @return The corresponding hexadecimal string
	 */
	public static String hueToHex(int hue) {
		Color color = Color.hsb(hue, 1, 1);
		String hex = String.format( "#%02X%02X%02X;",
				(int)( color.getRed() * 255 ),
				(int)( color.getGreen() * 255 ),
				(int)( color.getBlue() * 255 ) );
		return hex;
	}

	/**
	 * Psuedobinds one property to another by using a listener to incrementally increase
	 * the value of the second property using a timeline, instead of immediately jumping
	 * to the new value
	 * @param property1 The property to watch the value of
	 * @param property2 The property to smoothly match the other
	 */
	public static void prettyBind(IntegerProperty property1, IntegerProperty property2) {
		property1.addListener((property, oldVal, newVal) -> {
			KeyFrame keyFrame1 = new KeyFrame(Duration.ZERO,
					new KeyValue(property2, oldVal));
			KeyFrame keyFrame2 = new KeyFrame(Duration.millis(500),
					new KeyValue(property2, newVal));

			Timeline increaseAnimation = new Timeline(keyFrame1, keyFrame2);
			increaseAnimation.play();
		});
	}
}
