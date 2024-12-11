package application;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;

public class SpriteSheet {
	private final Image sheetImage;
    private final int frameCount;
    private final int frameWidth;
    private final int frameHeight;
   
    // CONSTRUCTOR
    public SpriteSheet(double x, double y, String filePath, int frameCount, int frameWidth, int frameHeight) {
        this.sheetImage = new Image(getClass().getResource(filePath).toExternalForm());
        this.frameCount = frameCount;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
    }

    // GETTERS
    public Image getImage() {
        return sheetImage;
    }

    public int getFrameCount() {
        return frameCount;
    }

    public int getFrameWidth() {
        return frameWidth;
    }

    public int getFrameHeight() {
        return frameHeight;
    }
}
