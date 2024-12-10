package application;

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
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;

public class GameOver {

	private Stage stage;
	private Player winner;
	private StackPane root;
	private Scene scene;
	private GraphicsContext gc;
	private Canvas canvas;
	private String bg;
	
	// bg images
	private Image backgroundImage;
	private Image jungle = new Image(getClass().getResource("/bgImage/jungle.png").toExternalForm());
	private Image desert = new Image(getClass().getResource("/bgImage/desert.png").toExternalForm());
	private Image mountain = new Image(getClass().getResource("/bgImage/mountain.png").toExternalForm());
	private Image cityClean = new Image(getClass().getResource("/bgImage/cityClean.png").toExternalForm());
	private Image cityDirty = new Image(getClass().getResource("/bgImage/cityDirty.png").toExternalForm());
	
	// overlay img
	private Image gameoverOverlay = new Image(getClass().getResource("/bgImage/gameoverOverlay.png").toExternalForm());
	
	// btn images
	private Image homeImg = new Image(getClass().getResource("/bgImage/homeBtn.png").toExternalForm());
	private Image againImg = new Image(getClass().getResource("/bgImage/againBtn.png").toExternalForm());
	
	// game result imgs
	private Image p1winImg = new Image(getClass().getResource("/bgImage/winnerPlayer1.png").toExternalForm());
	private Image p2winImg = new Image(getClass().getResource("/bgImage/winnerPlayer2.png").toExternalForm());
	private Image tieImg = new Image(getClass().getResource("/bgImage/winnerTie.png").toExternalForm());
	
	// game over music
	private Media music;
	private MediaPlayer mediaPlayer;
	private final String gameOverSong = "/sound/jojo3.mp3";
	
	
	public GameOver(Player winner, Stage stage, String bg) {
		
		this.stage = stage;
		this.root = new StackPane();
		this.scene = new Scene(root, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		
		this.bg = bg;
		setBg(bg);
		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();;
		
		this.winner = winner;
		this.root.getChildren().add(this.canvas);
		
		playMusic(gameOverSong);
		
		this.setStage();
	}

	private void setStage() {
		// set bg & bg overlay
		gc.drawImage(backgroundImage, 0, 0);
		gc.drawImage(gameoverOverlay, 0, 0);
		
		if (winner == null){			
			gc.drawImage(tieImg, 375, 425);
		} else if (winner.getWhichPlayer() == 1) {			
			gc.drawImage(p1winImg, 375, 425);
		} else if (winner.getWhichPlayer() == 2) {			
			gc.drawImage(p2winImg, 375, 425);
		} 
		
		// back button
        Button btnHome = new Button();
        ImageView btnHomeImg = new ImageView(homeImg);
        btnHome.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
        btnHome.setGraphic(btnHomeImg);
		StackPane.setAlignment(btnHome, Pos.CENTER);  
		btnHome.setTranslateX(225);  
		btnHome.setTranslateY(200); 
		
		// again button
        Button btnAgain = new Button();
        ImageView btnAgainImg = new ImageView(againImg);
        btnAgain.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
        btnAgain.setGraphic(btnAgainImg);
		StackPane.setAlignment(btnAgain, Pos.CENTER);  
		btnAgain.setTranslateX(-50);  
		btnAgain.setTranslateY(200); 

		// animate button
		animateBtn(btnHome);
		animateBtn(btnAgain);

		// set action to button when clicked
		btnHome.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				switchToMainMenu(stage);
			}
		});
		
		btnAgain.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				switchToSelection(stage);
			}
		});
		
		this.root.getChildren().add(btnHome);
		this.root.getChildren().add(btnAgain);
		
		stage.setScene(this.scene);
		stage.show();		
	}

	public Scene getScene() {
		return this.scene;
	}
	
	// PLAY MUSIC
	private void playMusic(String chooseMusic) {
		this.music = new Media(getClass().getResource(chooseMusic).toExternalForm());
		this.mediaPlayer = new MediaPlayer(music);
    	mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
    	mediaPlayer.play();    	
    }

	private void setBg(String bg) {
		switch (bg) {
		case "mountain":
			backgroundImage = mountain;
			break;
		case "cityDirty":
			backgroundImage = cityDirty;
			break;
		case "desert":
			backgroundImage = desert;
			break;
		case "cityClean":
			backgroundImage = cityClean;
			break;
		case "jungle":
			backgroundImage = jungle;
			break;
		}
	}
	
	private static void animateBtn(Button btnBack) {
		// button animation
		btnBack.setOnMouseEntered(new EventHandler<javafx.scene.input.MouseEvent>() {
			@Override
			public void handle(javafx.scene.input.MouseEvent e) {
				btnBack.setScaleX(1.2); 
				btnBack.setScaleY(1.2); 
			}
		});
		btnBack.setOnMouseExited(new EventHandler<javafx.scene.input.MouseEvent>() {
			@Override
			public void handle(javafx.scene.input.MouseEvent e) {
				btnBack.setScaleX(1.0);
				btnBack.setScaleY(1.0);
			}
		});
	}
    
    private void switchToMainMenu(Stage stage) {
		this.mediaPlayer.stop();
		Menu menu = new Menu(this.stage, true);
		this.stage.setScene(menu.getScene());
	}
    
    private void switchToSelection(Stage stage) {
		this.mediaPlayer.stop();
    	Select select = new Select(this.stage);
		this.stage.setScene(select.getScene());
	}
	
}
