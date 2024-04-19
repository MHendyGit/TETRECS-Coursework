package uk.ac.soton.comp1206.utility;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A utility class for playing sound effects and music
 */
public class Multimedia {

	/**
	 * MediaPlayer for playing audio such as sound effects
	 */
	private static MediaPlayer audio;

	/**
	 * MediaPlayer for playing background music
	 */
	private static MediaPlayer music;

	/**
	 * Boolean to control whether the class attempts to play audio
	 */
	private static boolean audioEnabled = true;
	private static Logger logger = LogManager.getLogger(Multimedia.class);

	/**
	 * Plays an audio file once, to be used to for sound effects
	 * @param file the name of the file in the /sounds/ resource folder
	 */
	public static void playAudio(String file) {
		if (!audioEnabled) {
			return;
		}
		try {
			Media sound = new Media(Multimedia.class.getResource("/sounds/" + file).toExternalForm());
			audio = new MediaPlayer(sound);
			audio.play();
		} catch (NullPointerException e) {
			logger.warn("Failed to load audio " + file + ". Disabling audio.");
			audioEnabled = false;
		}
	}

	/**
	 * Plays a music file, looping on completion
	 * @param file the name of the file in the /music/ resource folder
	 */
	public static void playMusic(String file) {
		if (!audioEnabled) {
			return;
		}
		try {
			Media sound = new Media(Multimedia.class.getResource("/music/" + file).toExternalForm());
			if (music != null) {
				music.stop();
			}

			music = new MediaPlayer(sound);
			music.setAutoPlay(true);
			music.setCycleCount(MediaPlayer.INDEFINITE);
		} catch (NullPointerException e) {
			logger.warn("Failed to load music " + file + ". Disabling audio.");
			audioEnabled = false;
		}
	}
}
