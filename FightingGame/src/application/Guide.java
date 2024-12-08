package application;

import java.util.HashSet;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Guide extends AnimationTimer{
	private Stage stage;
	private Scene scene;
	private StackPane root;

	private GraphicsContext gc;
	private Canvas canvas;

	private int frameIndex = 0;
	private long lastUpdateTime = 0;
	private long lastFrameTime = 0;
	private static final long FRAME_DURATION = 1000 / 24;

	private Image bgImg = new Image(getClass().getResource("/bgImage/charSelectBg.png").toExternalForm()); // get image

	private int p1SelectionX = 125;
	private int p1SelectionY = 300;
	private String p1Character = "boxer"; // Default character

	private SpriteSheet boxerIdle = new SpriteSheet(this.p1SelectionX, this.p1SelectionY,"/player/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdle = new SpriteSheet(this.p1SelectionX, this.p1SelectionY,"/player/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdle = new SpriteSheet(this.p1SelectionX, this.p1SelectionY,"/player/NinjaIdle.png", 10, 384, 384);

	// CONSTRUCTOR
	public Guide(Stage stage) {
		this.stage = stage;

		this.root = new StackPane();
		this.scene = new Scene(root);

		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();

		scene.setOnKeyPressed(e -> handleKeyPress(e.getCode()));
		//        scene.setOnKeyReleased(e -> handleKeyRelease(e.getCode()));

		this.root.getChildren().add(this.canvas);

		this.setStage();
		this.start();
	}

	public void setStage() {
		this.gc.drawImage(bgImg, 0, 0); // set bg

		stage.setScene(this.scene);
		stage.show();
	}

	public Scene getScene() {
		return scene;
	}

	private void handleKeyPress(KeyCode key) {
		if (key == KeyCode.A) {
			cycleCharacterLeft();
		} else if (key == KeyCode.D) {
			cycleCharacterRight();
		}
	}
	
	private void cycleCharacterLeft() {
        switch (p1Character) {
            case "boxer":
                p1Character = "knight";
                break;
            case "knight":
                p1Character = "ninja";
                break;
            case "ninja":
                p1Character = "boxer";
                break;
        }
        System.out.println(p1Character); 
    }
	
	private void cycleCharacterRight() {
        switch (p1Character) {
            case "boxer":
                p1Character = "ninja";
                break;
            case "ninja":
                p1Character = "knight";
                break;
            case "knight":
                p1Character = "boxer";
                break;
        }
        System.out.println(p1Character); 
    }

	private void update() {
		long now = System.currentTimeMillis();

		if (now - lastUpdateTime > FRAME_DURATION) {
			SpriteSheet sheet = getCurrentSheet(p1Character);
			frameIndex = (frameIndex + 1) % sheet.getFrameCount();
			lastUpdateTime = now;
		}
	}

	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT); // Clear the canvas
		gc.drawImage(bgImg, 0, 0); // Draw background

		SpriteSheet sheet = getCurrentSheet(p1Character); // Get the current character sheet
		gc.drawImage(sheet.getImage(),
				frameIndex * sheet.getFrameWidth(), 0,
				sheet.getFrameWidth(), sheet.getFrameHeight(),
				p1SelectionX, p1SelectionY, sheet.getFrameWidth(), sheet.getFrameHeight());
	}

	private SpriteSheet getCurrentSheet(String character) {
		switch (character) {
		case "boxer": return boxerIdle;
		case "knight": return knightIdle;
		case "ninja": return ninjaIdle;
		default:
			return boxerIdle;
		}
	}

	@Override
	public void handle(long now) {
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			this.update();
			this.render();
			lastFrameTime = now;
		}
	}
}
