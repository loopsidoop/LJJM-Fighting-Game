package application;

import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Game {
	private Stage stage;
	private Scene scene;
	private VBox vbox;
	private Canvas canvas;
	private Group root;
	
	public Game(Stage stage) {
		this.stage = stage;
		this.root = new Group();
		this.scene = new Scene(root);
		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        this.root.getChildren().add(this.canvas);
        this.setStage();
	}

	private void setStage() {
		// TODO Auto-generated method stub
		GraphicsContext gc = this.canvas.getGraphicsContext2D();
        
        // set the gameTimer stage
        GameTimer gameTimer = new GameTimer(gc, this.scene, this.stage);
        gameTimer.start();		// This starts the gameTimer. Once started, handle() is called in every frame.
    
        // start the car and pedestrian threads
        gameTimer.startPlayerThreads();
        System.out.println("xd");
	}
	
	public Scene getScene() {
		return this.scene;
	}
}
