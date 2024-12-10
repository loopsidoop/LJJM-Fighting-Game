package application;

import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GameOver {

	private Stage stage;
	private Player winner;
	private StackPane root;
	private Scene scene;

	public GameOver(Player winner, Stage stage) {
		// TODO Auto-generated constructor stub
		this.stage = stage;
		this.root = new StackPane();
		this.scene = new Scene(root, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		
		this.winner = winner;
		
		this.setStage();
	}

	private void setStage() {
		// TODO Auto-generated method stub
		
	}

	public Scene getScene() {
		// TODO Auto-generated method stub
		return this.scene;
	}

}
