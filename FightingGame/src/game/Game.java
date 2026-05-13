package game;

import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import ui.Menu;

public class Game {
	private Stage stage;
	private Scene scene;
	private Canvas canvas;
	private Group root;
	private String p1, p2, p3, p4, bg;
	private MediaPlayer mediaPlayer;
	
	public Game(Stage stage, String p1, String p2, String p3, String p4, String bg, MediaPlayer mediaPlayer) {
		this.p1 = p1;
		this.p2 = p2;
		this.p3 = p3;
		this.p4 = p4;
		this.bg = bg;
		
		this.mediaPlayer = mediaPlayer;
		
		this.stage = stage;
		this.root = new Group();
		this.scene = new Scene(root);
		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		
        this.root.getChildren().add(this.canvas);
        this.setStage();
	}

	private void setStage() {
		GraphicsContext gc = this.canvas.getGraphicsContext2D();

        // set the gameTimer stage
        GameTimer gameTimer = new GameTimer(gc, this.scene, this.stage, this.p1, this.p2, this.p3, this.p4, this.bg, true, mediaPlayer);
        gameTimer.start();		// This starts the gameTimer. Once started, handle() is called in every frame.
    
        // start the threads
        gameTimer.startPlayerThreads();
	}
	
	public Scene getScene() {
		return this.scene;
	}
}
