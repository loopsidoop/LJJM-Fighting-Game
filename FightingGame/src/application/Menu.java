package application;

import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class Menu {
	private Stage stage;
	private Scene scene;
	private StackPane root;
	private VBox vbox;
	
	public final static int WINDOW_WIDTH = 1280;
	public final static int WINDOW_HEIGHT = 720;
	
	private Image bgImgGif = new Image(getClass().getResource("/bgImage/jungle.png").toExternalForm()); // get image
	private ImageView imageView;
	
	// FONT
	public final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/fonts/pixelFont.ttf"), 30); // font
	
	public Menu(Stage stage, boolean b) {
		this.stage = stage;
		
		this.imageView = new ImageView(bgImgGif);
		this.vbox = new VBox(20);
		this.root = new StackPane();

		this.scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

		
		this.vbox.setAlignment(Pos.CENTER_LEFT);
        this.vbox.setStyle("-fx-padding: 80;"); // Padding of the entire screen (to be honest, only the left buttons are affected)
        
        if(b == true) {
        	this.setStage(stage);
        }
	}

	public void setStage(Stage stage) {
		// TODO Auto-generated method stub
		
		
		// Make the ImageView fill the VBox
        this.imageView.setFitWidth(Menu.WINDOW_WIDTH); // Adjust width
        this.imageView.setFitHeight(Menu.WINDOW_HEIGHT); // Adjust height
        this.imageView.setPreserveRatio(false);
        
        
		// create the buttons
		Button play = new Button("Play");
		Button guide = new Button("Guide");
		Button about = new Button("About");
		Button exit = new Button("Exit");
		
		// button font
		play.setFont(pixelFont);
		guide.setFont(pixelFont);
	    about.setFont(pixelFont);
	    exit.setFont(pixelFont);
	    
	    // button design
	    this.buttonDesign(play);
	    this.buttonDesign(guide);
	    this.buttonDesign(about);
	    this.buttonDesign(exit);
	    
		// button hover 
		this.buttonHover(play);
		this.buttonHover(guide);
		this.buttonHover(about);
		this.buttonHover(exit);
		
		// button click
		this.buttonClick(play, "play");
		this.buttonClick(guide, "guide");
		this.buttonClick(about, "about");
		this.buttonClick(exit, "exit");
		

		// this is for when user pressed the 'X' button of the window, stopping the thread
		this.stage.setOnCloseRequest(new javafx.event.EventHandler<WindowEvent>() {
			@Override
			public void handle(WindowEvent event) {
				Player.runningStatus(false); // stops the player threads
			}
		});
//
//		this.vbox.getChildren().add(imageView);
		this.vbox.getChildren().addAll(play, guide, about, exit);

		this.root.getChildren().addAll(this.imageView,this.vbox);
		
		stage.setFullScreen(false); // makes the screen not resizable
		stage.setResizable(false);
		
		
		
		stage.setTitle("SUNTUKAN");
		stage.setScene(this.scene);
		stage.show();
	}
	
	// BUTTON DESIGN
	private void buttonDesign(Button btn) {
		btn.setStyle(
				"-fx-background-radius: 15; " + // Circular shape
                "-fx-background-color: #d1e1ed; " + // Background color 
                "-fx-text-fill: #14181c;"             // Text color
		);
	}
	
	// BUTTON HOVER EVENTS
	private void buttonHover(Button btn) {
		btn.setOnMouseEntered(new EventHandler<MouseEvent>() {
			public void handle(MouseEvent arg0) {
				btn.setStyle(
						 "-fx-background-radius: 15; " +
						 "-fx-background-color: #2196F3; " +
						 "-fx-text-fill: white;");
			}
		});
		
		btn.setOnMouseExited(new EventHandler<MouseEvent>() {
			public void handle(MouseEvent arg0) {
				btn.setStyle("-fx-background-radius: 15; " + // Circular shape
					    "-fx-background-color: #d1e1ed; " + // Background color
					    "-fx-text-fill: #14181c;"             // Text color
					    );
			}
		});
	}
	
	// BUTTON CLICK EVENTS
	private void buttonClick(Button btn, String func) {
		btn.setOnMouseClicked(new EventHandler<MouseEvent>() {
			public void handle(MouseEvent arg0) {
				handleButtonClick(func);
			}
		});
	}

	// WHAT HAPPENS WHEN YOU CLICKED BUTTON
	private void handleButtonClick(String btnName) {
		if(btnName.contentEquals("play")) {
			// change to game scene
			Select select = new Select(this.stage);
			this.stage.setScene(select.getScene());
		} 
		else if(btnName.contentEquals("guide")) {
			// change to guide scene
			Guide guide = new Guide(this.stage);
			this.stage.setScene(guide.getScene());
		}
		else if(btnName.contentEquals("about")){
			// change to about scene
			About about = new About(this.stage);
			this.stage.setScene(about.getScene());
		}
		else if(btnName.contentEquals("exit")){
			// exit the program! bye!
			System.exit(0);
		}
	}
	
	// SCENE AND STAGE GETTERS ----------------------------------------------------------
	public Scene getScene(){
		return this.scene;
	}
	
	public Stage getStage() {
		return this.stage;
	}
}