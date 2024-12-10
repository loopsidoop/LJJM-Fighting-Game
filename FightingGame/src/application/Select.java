package application;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Select extends AnimationTimer{
	private Stage stage;
	private Scene scene;
	private StackPane root;

	private GraphicsContext gc;
	private Canvas canvas;

	private int frameIndex = 0;
	private long lastUpdateTime = 0;
	private long lastFrameTime = 0;
	private static final long FRAME_DURATION = 1000 / 24;

	private Image bgImg = new Image(getClass().getResource("/bgImage/charSelectBg.png").toExternalForm()); 

	private int p1SelectionX = 125; 
	private int p1SelectionY = 300;
	private String p1Character = "boxer"; // default character

	private SpriteSheet boxerIdle = new SpriteSheet(this.p1SelectionX, this.p1SelectionY,"/player/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdle = new SpriteSheet(this.p1SelectionX, this.p1SelectionY,"/player/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdle = new SpriteSheet(this.p1SelectionX, this.p1SelectionY,"/player/NinjaIdle.png", 14, 384, 384);

	// CONSTRUCTOR
	public Select(Stage stage) {
		this.stage = stage;

		this.root = new StackPane();
		this.scene = new Scene(root);

		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();

		scene.setOnKeyPressed(e -> handleKeyPress(e.getCode()));

		this.root.getChildren().add(this.canvas);

		this.setStage();
		this.start();
	}

	public void setStage() {
		stage.setScene(this.scene);
		stage.show();
	}

	public Scene getScene() {
		return scene;
	}

	// handle key presses
	private void handleKeyPress(KeyCode key) {
		if (key == KeyCode.A) {
			cycleCharacterLeft();
		} else if (key == KeyCode.D) {
			cycleCharacterRight();
		}
	}
	
	// when pressed A, cycle thru characters to the left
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
//        System.out.println(p1Character); // debug
    }
	
	// when pressed D, cycle thru characters to the right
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
//        System.out.println(p1Character); // debug
    }

	private void update() {
		long now = System.currentTimeMillis();

		// which part of the sprite sheet to show
		if (now - lastUpdateTime > FRAME_DURATION) {
			SpriteSheet sheet = getCurrentSheet(p1Character);
			frameIndex = (frameIndex + 1) % sheet.getFrameCount();
			lastUpdateTime = now;
		}
	}

	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(bgImg, 0, 0); // set bg

		SpriteSheet sheet = getCurrentSheet(p1Character); // get the sheet of the character chosen
		// draw the sprite
		gc.drawImage(sheet.getImage(),
				frameIndex * sheet.getFrameWidth(), 0,
				sheet.getFrameWidth(), sheet.getFrameHeight(),
				p1SelectionX, p1SelectionY, sheet.getFrameWidth(), sheet.getFrameHeight());
	}

	// gets the the sprite sheet of the character being shown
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
