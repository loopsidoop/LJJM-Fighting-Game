package application;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Game {
	private Stage stage;
	private Scene scene;
	private StackPane root;
	private VBox vbox;
	private Canvas canvas;
	
	public Game(Stage stage) {
		this.stage = stage;
	}
}
