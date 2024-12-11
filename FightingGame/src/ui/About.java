package ui;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class About {
	private Stage stage;
	private Scene scene;
	private StackPane root;

	private GraphicsContext gc;
	private Canvas canvas;

	// button image
	private Image backImg = new Image(getClass().getResource("/resources/images/ui/buttons/backBtn.png").toExternalForm());

	// bg image
	private Image bgImg = new Image(getClass().getResource("/resources/images/background/aboutBg.png").toExternalForm()); 

	// CONSTRUCTOR
	public About(Stage stage) {
		this.stage = stage;

		this.root = new StackPane();
		this.scene = new Scene(root);

		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();
		
		// back button
        Button btnBack = new Button();
        ImageView btnBackImg = new ImageView(backImg);
		btnBack.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
		btnBack.setGraphic(btnBackImg);
		StackPane.setAlignment(btnBack, Pos.TOP_LEFT);  
	    btnBack.setTranslateX(50);  
	    btnBack.setTranslateY(50); 

		// animate button
		Menu.animateBtn(btnBack);

		// set action to button when clicked
		btnBack.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				switchToMainMenu(stage);
			}
		});
        
		this.root.getChildren().add(this.canvas);
		this.root.getChildren().add(btnBack);

		this.setStage();
	}
	
	public void setStage() {
		gc.drawImage(bgImg, 0, 0);
		stage.setScene(this.scene);
		stage.show();
	}

	public Scene getScene() {
		return scene;
	}
    
    private void switchToMainMenu(Stage stage) {
		Menu menu = new Menu(this.stage, true);
		this.stage.setScene(menu.getScene());
	}
}