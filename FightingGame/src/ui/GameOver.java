package ui;

import game.Player;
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
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import game.NetworkManager;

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
	private Image jungle = new Image(getClass().getResource("/resources/images/background/game/jungle.png").toExternalForm());
	private Image desert = new Image(getClass().getResource("/resources/images/background/game/desert.png").toExternalForm());
	private Image mountain = new Image(getClass().getResource("/resources/images/background/game/mountain.png").toExternalForm());
	private Image cityClean = new Image(getClass().getResource("/resources/images/background/game/cityClean.png").toExternalForm());
	private Image cityDirty = new Image(getClass().getResource("/resources/images/background/game/cityDirty.png").toExternalForm());
	
	// overlay img
	private Image gameoverOverlay = new Image(getClass().getResource("/resources/images/background/gameoverOverlay.png").toExternalForm());
	
	// btn images
	private Image homeImg = new Image(getClass().getResource("/resources/images/ui/buttons/homeBtn.png").toExternalForm());
	private Image againImg = new Image(getClass().getResource("/resources/images/ui/buttons/againBtn.png").toExternalForm());
	
	// game result imgs
	private Image p1winImg = new Image(getClass().getResource("/resources/images/ui/winnerPlayer1.png").toExternalForm());
	private Image p2winImg = new Image(getClass().getResource("/resources/images/ui/winnerPlayer2.png").toExternalForm());
	private Image tieImg = new Image(getClass().getResource("/resources/images/ui/winnerTie.png").toExternalForm());
	
	// game over music
	private Media music;
	private MediaPlayer mediaPlayer;
	private final String gameOverSong = "/resources/audio/jojo3.mp3";
	
	// CONSTRUCTOR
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

	private final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 30);
	private Label statusLabel;
	private boolean localReady = false;
	private boolean opponentReady = false;
	private javafx.scene.control.TextField chatInputRef;

	private void setStage() {
		// set bg & bg overlay
		gc.drawImage(backgroundImage, 0, 0);
		gc.drawImage(gameoverOverlay, 0, 0);
		
		// displays the winner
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
		Menu.animateBtn(btnHome);
		Menu.animateBtn(btnAgain);

		// status label
		statusLabel = new Label("");
		if (pixelFont != null) {
		    statusLabel.setFont(pixelFont);
		} else {
		    statusLabel.setStyle("-fx-font-size: 30px; -fx-font-family: 'Arial';");
		}
		statusLabel.setTextFill(Color.WHITE);
		StackPane.setAlignment(statusLabel, Pos.CENTER);
		statusLabel.setTranslateY(300);
		this.root.getChildren().add(statusLabel);

		if (NetworkManager.isMultiplayer) {
		    NetworkManager.onPlayAgain = () -> {
		        opponentReady = true;
		        if (localReady) {
		            switchToSelection(stage);
		        }
		    };
		    NetworkManager.onOpponentLeft = () -> {
		        btnAgain.setDisable(true);
		        statusLabel.setText("Opponent has left the game");
		    };
		}

		// set action to button when clicked
		btnHome.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
			    if (NetworkManager.isMultiplayer) {
			        NetworkManager.sendOpponentLeft();
			        // NetworkManager.shutdown(); 
			    }
				switchToMainMenu(stage);
			}
		});
		
		btnAgain.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
			    if (NetworkManager.isMultiplayer) {
			        localReady = true;
			        NetworkManager.sendPlayAgain();
			        btnAgain.setDisable(true);
			        statusLabel.setText("Waiting for opponent...");
			        if (opponentReady) {
			            switchToSelection(stage);
			        }
			    } else {
				    switchToSelection(stage);
			    }
			}
		});
		
		this.root.getChildren().add(btnHome);
		this.root.getChildren().add(btnAgain);
		
		// chat box only for multiplayer
		if (NetworkManager.isMultiplayer) {
		    javafx.scene.layout.VBox chatBox = new javafx.scene.layout.VBox(5);
		    chatBox.setMaxSize(300, 200);
		    StackPane.setAlignment(chatBox, Pos.BOTTOM_LEFT);
		    chatBox.setTranslateX(20);
		    chatBox.setTranslateY(-20);
		    
		    javafx.scene.control.TextArea chatHistory = new javafx.scene.control.TextArea();
		    chatHistory.setEditable(false);
		    chatHistory.setWrapText(true);
		    chatHistory.setPrefHeight(160);
		    chatHistory.setStyle("-fx-control-inner-background: #000000AA; -fx-text-fill: white; -fx-font-family: monospace;");
		    
		    javafx.scene.control.TextField chatInput = new javafx.scene.control.TextField();
		    chatInput.setPromptText("Type here to chat...");
		    chatInput.setStyle("-fx-background-color: #222222; -fx-text-fill: white;");
		    
		    chatBox.getChildren().addAll(chatHistory, chatInput);
		    this.root.getChildren().add(chatBox);
		    
		    this.chatInputRef = chatInput;
		    
		    chatInput.setOnAction(e -> {
		        String msg = chatInput.getText().trim();
		        if (!msg.isEmpty()) {
		            String prefix = NetworkManager.isHost ? "P1: " : "P2: ";
		            NetworkManager.sendChatMessage(prefix + msg);
		            chatHistory.appendText(prefix + msg + "\n");
		            chatInput.clear();
		        }
		    });
		    
		    NetworkManager.onChatMessage = (msg) -> {
		        chatHistory.appendText(msg + "\n");
		    };
		}
		
		this.root.setFocusTraversable(true);
		this.root.setOnMouseClicked(e -> {
		    this.root.requestFocus();
		});
		
		stage.setScene(this.scene);
		this.root.requestFocus(); // force focus away from the textfield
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

	// sets the background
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
