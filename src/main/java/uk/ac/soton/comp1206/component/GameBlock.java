package uk.ac.soton.comp1206.component;

import javafx.animation.AnimationTimer;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.*;
import javafx.util.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The Visual User Interface component representing a single block in the grid.
 *
 * Extends Canvas and is responsible for drawing itself.
 *
 * Displays an empty square (when the value is 0) or a coloured square depending on value.
 *
 * The GameBlock value should be bound to a corresponding block in the Grid model.
 */
public class GameBlock extends Canvas {

    private static final Logger logger = LogManager.getLogger(GameBlock.class);

    /**
     * The set of colours for different pieces
     */
    public static final Color[] COLOURS = {
            Color.TRANSPARENT,
            Color.DEEPPINK,
            Color.RED,
            Color.ORANGE,
            Color.YELLOW,
            Color.YELLOWGREEN,
            Color.LIME,
            Color.GREEN,
            Color.DARKGREEN,
            Color.DARKTURQUOISE,
            Color.DEEPSKYBLUE,
            Color.AQUA,
            Color.AQUAMARINE,
            Color.BLUE,
            Color.MEDIUMPURPLE,
            Color.PURPLE
    };

    private final GameBoard gameBoard;

    private final double width;
    private final double height;

    /**
     * The column this block exists as in the grid
     */
    private final int x;

    /**
     * The row this block exists as in the grid
     */
    private final int y;

    /**
     * The value of this block (0 = empty, otherwise specifies the colour to render as)
     */
    private final IntegerProperty value = new SimpleIntegerProperty(0);

    /**
     * Boolean determining whether to draw an indicator on the block
     */
    private boolean hasIndicator = false;

    /**
     * Boolean determining whether to highlight the block or not, for when it is hovered
     */
    private boolean highlight = false;

    /**
     * Create a new single Game Block
     * @param gameBoard the board this block belongs to
     * @param x the column the block exists in
     * @param y the row the block exists in
     * @param width the width of the canvas to render
     * @param height the height of the canvas to render
     */
    public GameBlock(GameBoard gameBoard, int x, int y, double width, double height) {
        this.gameBoard = gameBoard;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;

        //A canvas needs a fixed width and height
        setWidth(width);
        setHeight(height);

        //Do an initial paint
        paint();

        //When the value property is updated, call the internal updateValue method
        value.addListener(this::updateValue);
    }

    /**
     * When the value of this block is updated,
     * @param observable what was updated
     * @param oldValue the old value
     * @param newValue the new value
     */
    private void updateValue(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
        paint();
    }

    /**
     * Handle painting of the block canvas
     */
    public void paint() {
        //If the block is empty, paint as empty
        if(value.get() == 0) {
            paintEmpty();
        } else {
            //If the block is not empty, paint with the colour represented by the value
            paintColor(COLOURS[value.get()]);
        }
    }

    /**
     * Paint this canvas empty
     */
    private void paintEmpty() {
        var gc = getGraphicsContext2D();

        //Clear
        gc.clearRect(0,0,width,height);

        //Fill
        gc.setFill(Color.grayRgb(69, 0.5));
        gc.fillRect(0,0, width, height);

        //Border
        gc.setStroke(Color.BLACK);
        gc.strokeRect(0,0,width,height);

        if (highlight) {
            gc.setFill(Color.color(1, 1, 1, 0.5));
            gc.fillRect(0, 0, width, height);
        }
    }

    /**
     * Paint this canvas with the given colour
     * @param colour the colour to paint
     */
    private void paintColor(Color colour) {
        paintColor(colour, true);
    }

    /**
     * Paint this canvas with the given colour
     * @param colour the colour to paint
     * @param clear whether the canvas should be cleared first
     */
    private void paintColor(Color colour, boolean clear) {
        var gc = getGraphicsContext2D();

        //Clear
        if (clear) {
            gc.clearRect(0,0,width,height);
        }

        //Colour fill
        gc.setFill(colour);
        gc.fillRect(0,0, width, height);

        //Bevel
        double thickness = width / 6;
        gc.setFill(colour.brighter());
        gc.fillPolygon(new double[]{0, width, width - thickness, thickness},
                new double[]{0, 0, thickness, thickness}, 4);
        gc.setFill(colour.darker());
        gc.fillPolygon(new double[]{0, 0, thickness, thickness},
                new double[]{0, height, height - thickness, thickness}, 4);
        gc.fillPolygon(new double[]{0, width, width - thickness, thickness},
                new double[]{height, height, height - thickness, height - thickness}, 4);
        gc.setFill(colour.darker().darker());
        gc.fillPolygon(new double[]{width, width, width - thickness, width - thickness},
                new double[]{height, 0, thickness, height - thickness}, 4);


        //Border
        gc.setStroke(Color.BLACK);
        gc.strokeRect(0,0,width,height);

        if (hasIndicator) {
            gc.setFill(Color.color(1, 1, 1, 0.5));
            double padding = width / 6;
            gc.fillOval(padding, padding, width - 2 * padding, height - 2 * padding);
        }

        if (highlight) {
            gc.setFill(Color.color(1, 1, 1, 0.5));
            gc.fillRect(0, 0, width, height);
        }
    }

    /**
     * Get the column of this block
     * @return column number
     */
    public int getX() {
        return x;
    }

    /**
     * Get the row of this block
     * @return row number
     */
    public int getY() {
        return y;
    }

    /**
     * Get the current value held by this block, representing it's colour
     * @return value
     */
    public int getValue() {
        return this.value.get();
    }

    /**
     * Bind the value of this block to another property. Used to link the visual block to a corresponding block in the Grid.
     * @param input property to bind the value to
     */
    public void bind(ObservableValue<? extends Number> input) {
        value.bind(input);
    }

    /**
     * Set whether this GameBlock should have an indicator in the centre
     * @param hasIndicator whether there should be an indicator
     */
    public void setIndicator(Boolean hasIndicator) {
        this.hasIndicator = hasIndicator;
    }

    /**
     * Set whether this GameBlock should be highlighted
     * @param highlight whether it should be highlighted
     */
    public void setHighlight(boolean highlight) {
        if (this.highlight != highlight) {
            this.highlight = highlight;
            paint();
        }
    }

    /**
     * Causes this block to flash empty, then fade out by using an AnimationTimer to reduce
     * its opacity
     */
    public void fadeOut() {
        AnimationTimer animation = new AnimationTimer() {
            private long start = -1;
            private final long duration = toNano(2);
            private final Color colour = COLOURS[value.get()];
            @Override
            public void handle(long now) {
                if (start < 0) {
                    start = now;
                    paintEmpty();
                }
                long elapsed = now - start;

                if (elapsed > duration) {
                    paintEmpty();
                    stop();
                } else if (elapsed > toNano(0.2f)) {
                    double opacity = (double) (duration - elapsed) / duration;
                    paintEmpty();
                    paintColor(colour.deriveColor(0, 1, 1, opacity), false);
                }

            }

            public long toNano(float seconds) {
                return (long) (seconds * 1000000000);
            }
        };

        animation.start();
        logger.info("Fading out");
    }

}
