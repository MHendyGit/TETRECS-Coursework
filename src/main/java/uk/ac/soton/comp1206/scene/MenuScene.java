package uk.ac.soton.comp1206.scene;

import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import uk.ac.soton.comp1206.ui.GamePane;
import uk.ac.soton.comp1206.ui.GameWindow;
import uk.ac.soton.comp1206.utility.Multimedia;
import uk.ac.soton.comp1206.utility.StyleManager;

/**
 * The main menu of the game. Provides a gateway to the rest of the game.
 */
public class MenuScene extends BaseScene {

    private static final Logger logger = LogManager.getLogger(MenuScene.class);

    /**
     * Create a new menu scene
     * @param gameWindow the Game Window this will be displayed in
     */
    public MenuScene(GameWindow gameWindow) {
        super(gameWindow);
        logger.info("Creating Menu Scene");
    }

    /**
     * Build the menu layout
     */
    @Override
    public void build() {
        logger.info("Building " + this.getClass().getName());

        root = new GamePane(gameWindow.getWidth(),gameWindow.getHeight());

        var menuPane = new StackPane();
        menuPane.setMaxWidth(gameWindow.getWidth());
        menuPane.setMaxHeight(gameWindow.getHeight());
        menuPane.getStyleClass().add("menu-background");
        root.getChildren().add(menuPane);

        var mainPane = new BorderPane();
        menuPane.getChildren().add(mainPane);

        //Awful title
        //var title = new Label("TetrECS");
        //title.getStyleClass().add("title");
        //mainPane.setTop(title);
        var titleBox = new VBox();
        titleBox.setAlignment(Pos.BASELINE_CENTER);

        Image tImage = new Image(
                MenuScene.class.getResourceAsStream("/images/TetrECS.png"));
        var title = new ImageView(tImage);
        double ratio = tImage.getHeight() / tImage.getWidth();
        double imageWidth = gameWindow.getWidth() / 1.5;
        title.setFitWidth(imageWidth);
        title.setFitHeight(imageWidth * ratio);

        var padding = new Rectangle(0, 100, Color.TRANSPARENT);
        doTitleBob(padding);

        titleBox.getChildren().addAll(padding, title);
        mainPane.setTop(titleBox);

        var menu = new VBox();
        menu.setAlignment(Pos.BASELINE_CENTER);

        var pButton = new Button("Play");
        var mButton = new Button("Multiplayer");
        var iButton = new Button("How to Play");
        var eButton = new Button("Exit");

        StyleManager.styleButton(pButton);
        StyleManager.styleButton(mButton);
        StyleManager.styleButton(iButton);
        StyleManager.styleButton(eButton);

        menu.getChildren().addAll(pButton, mButton, iButton, eButton);
        mainPane.setBottom(menu);

        //Bind the button action to the startGame method in the menu
        pButton.setOnAction(this::startGame);
        mButton.setOnAction(e -> gameWindow.startLobby());
        iButton.setOnAction(e -> gameWindow.startInstructions());
        eButton.setOnAction(e -> System.exit(0));
    }

    /**
     * Initialise the menu
     */
    @Override
    public void initialise() {
        Multimedia.playMusic("menu.mp3");
    }

    /**
     * Handle when the Start Game button is pressed
     * @param event event
     */
    private void startGame(ActionEvent event) {
        gameWindow.startChallenge();
    }

    /**
     * Uses a sine function to modify the height of a padding rectangle, causing the
     * title to bob
     * @param padding The rectangle used to pad the title
     */
    private void doTitleBob(Rectangle padding) {
        AnimationTimer animation = new AnimationTimer() {
            private long start = -1;
            private final int maxPad = 50;

            private final int duration = 5;
            @Override
            public void handle(long now) {
                if (start < 0) {
                    start = now;
                }
                long elapsed = now - start;

                double pad = maxPad + maxPad * Math.sin((double) elapsed / toNano(duration) * 2 * Math.PI);
                padding.setHeight(pad);

            }

            public long toNano(float seconds) {
                return (long) (seconds * 1000000000);
            }
        };

        animation.start();
    }

}
