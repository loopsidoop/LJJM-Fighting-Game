package application;

import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Guide {
	private Stage stage;
	private Scene scene;
	private StackPane root;
	
	private Image bgImg = new Image(getClass().getResource("/images/guideBgImg.png").toExternalForm()); // instruction bg 
	
	// CONSTRUCTOR
	public Guide(Stage stage) {
		this.stage = stage;
		this.root = new StackPane();
		
		this.scene = new Scene(root, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		
		this.setStage();
	}
	
	public void setStage() {
		
	}
}
