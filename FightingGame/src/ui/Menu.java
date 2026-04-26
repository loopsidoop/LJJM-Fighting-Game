package ui;

import game.Player;
import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import utils.SpriteSheet;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import java.util.Optional;
import game.NetworkManager;

public class Menu extends AnimationTimer {
	private Stage stage;
	private Scene scene;
	private StackPane root;
	private Canvas canvas;
	private GraphicsContext gc;

	public final static int WINDOW_WIDTH = 1280;
	public final static int WINDOW_HEIGHT = 720;
	
	
	// for keeping track of frames
	private int frameIndex = 0;
	private long lastUpdateTime = 0;
	private long lastFrameTime = 0;
	private static final long FRAME_DURATION = 1000 / 24;
	private static final int SPRITESHEET_TOTAL_FRAMES = 16;

	// spawn positions
	private int ninjaX = 500;
	private int boxerX = 650;
	private int knightX = 800; 
	private int ninjaY = 320;
	private int boxerY = 300;
	private int knightY = 280;

	// sprite sheets
	private SpriteSheet boxerRun = new SpriteSheet(this.boxerX, this.boxerY,"/resources/images/spritesheets/BoxerRun.png", 16, 384, 384);
	private SpriteSheet knightRun = new SpriteSheet(this.knightX, this.knightY,"/resources/images/spritesheets/KnightRun.png", 16, 384, 384);
	private SpriteSheet ninjaRun= new SpriteSheet(this.ninjaX, this.ninjaY,"/resources/images/spritesheets/NinjaRun.png", 16, 384, 384);

	// bg sprite sheet
	private Image bgImgGif = new Image(getClass().getResource("/resources/images/background/menu.gif").toExternalForm()); 
	private ImageView imageView;

	// logo / title
	private Image titleImg = new Image(getClass().getResource("/resources/images/ui/title.png").toExternalForm()); 

	// buttons
	private Image playImg = new Image(getClass().getResource("/resources/images/ui/buttons/playBtn.png").toExternalForm()); 
	private Image guideImg = new Image(getClass().getResource("/resources/images/ui/buttons/guideBtn.png").toExternalForm()); 
	private Image aboutImg = new Image(getClass().getResource("/resources/images/ui/buttons/aboutBtn.png").toExternalForm()); 
	private Image exitImg = new Image(getClass().getResource("/resources/images/ui/buttons/exitBtn.png").toExternalForm()); 
	
	// main menu music
	private Media music;
	public static MediaPlayer mediaPlayer; // this is public static so we can manipulate it regardless of what scene we're in
	private final String menuSong = "/resources/audio/jojo.mp3";
	
	public static boolean songPlaying = true; // this is for the main menu music

	// CONSTRUCTOR
	public Menu(Stage stage, boolean b) {
		this.stage = stage;

		this.imageView = new ImageView(bgImgGif);
		this.root = new StackPane();
		this.scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

		this.canvas = new Canvas(WINDOW_WIDTH, WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();
		
		// buttons

		// play button
		Button btnPlay = new Button();
		ImageView btnPlayImg = new ImageView(playImg);
		btnPlay.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
		btnPlay.setGraphic(btnPlayImg);
		StackPane.setAlignment(btnPlay, Pos.CENTER_LEFT);  
		btnPlay.setTranslateX(100);  
		btnPlay.setTranslateY(-150); 

		Button btnGuide = new Button();
		ImageView btnGuideImg = new ImageView(guideImg);
		btnGuide.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
		btnGuide.setGraphic(btnGuideImg);
		StackPane.setAlignment(btnGuide, Pos.CENTER_LEFT);  
		btnGuide.setTranslateX(100);  
		btnGuide.setTranslateY(-50); 

		Button btnAbout = new Button();
		ImageView btnAboutImg = new ImageView(aboutImg);
		btnAbout.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
		btnAbout.setGraphic(btnAboutImg);
		StackPane.setAlignment(btnAbout, Pos.CENTER_LEFT);  
		btnAbout.setTranslateX(100);  
		btnAbout.setTranslateY(50); 

		Button btnExit = new Button();
		ImageView btnExitImg = new ImageView(exitImg);
		btnExit.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
		btnExit.setGraphic(btnExitImg);
		StackPane.setAlignment(btnExit, Pos.CENTER_LEFT);  
		btnExit.setTranslateX(100);  
		btnExit.setTranslateY(150); 

		// animate button
		animateBtn(btnPlay);
		animateBtn(btnGuide);
		animateBtn(btnAbout);
		animateBtn(btnExit);

		// set action to buttons when clicked
		btnPlay.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				Alert alert = new Alert(AlertType.CONFIRMATION);
				alert.setTitle("Network Setup");
				alert.setHeaderText("Choose your mode");
				ButtonType hostBtn = new ButtonType("Host (Player 1)");
				ButtonType joinBtn = new ButtonType("Join (Player 2)");
				ButtonType localBtn = new ButtonType("Local Play");
				alert.getButtonTypes().setAll(hostBtn, joinBtn, localBtn, ButtonType.CANCEL);
				
				Optional<ButtonType> result = alert.showAndWait();
				if (result.isPresent() && result.get() != ButtonType.CANCEL) {
					if (result.get() == hostBtn) {
						Alert waiting = new Alert(AlertType.INFORMATION, "Waiting for Player 2 to join on port 12345...");
						waiting.setTitle("Hosting Game");
						waiting.setHeaderText("Server Started");
						
						// for now, built hardcoded muna yung ip address since same pcs lang
						NetworkManager.startHost(12345, () -> {
							waiting.setResult(ButtonType.OK);
							waiting.close();
							startGameScene();
						});
						waiting.showAndWait();
					} else if (result.get() == joinBtn) {
						Alert connecting = new Alert(AlertType.INFORMATION, "Connecting to localhost:12345...");
						connecting.setTitle("Joining Game");
						connecting.setHeaderText("Connecting...");
						
						NetworkManager.startClient("localhost", 12345, () -> {
							connecting.setResult(ButtonType.OK);
							connecting.close();
							startGameScene();
						}, () -> {
							connecting.setResult(ButtonType.OK);
							connecting.close();
							Alert err = new Alert(AlertType.ERROR, "Failed to connect to host.");
							err.showAndWait();
						});
						connecting.showAndWait();
					} else {
						NetworkManager.isMultiplayer = false;
						startGameScene();
					}
				}
			}
		});
		btnGuide.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				// set to false so that when we switch scene back to Menu, it doesn't overlap in playing the same music\
				Menu.songPlaying = false; 
				Guide guide = new Guide(stage);
				stage.setScene(guide.getScene());
			}
		});
		btnAbout.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				// set to false so that when we switch scene back to Menu, it doesn't overlap in playing the same music\
				Menu.songPlaying = false; 
				About about = new About(stage);
				stage.setScene(about.getScene());
			}
		});
		btnExit.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				System.exit(0);
			}
		});

		this.root.getChildren().addAll(imageView, canvas, btnPlay, btnGuide, btnAbout, btnExit);

		if(b == true) {
			this.setStage(stage);
		}
		
		NetworkManager.stage = stage;
		
		if(Menu.songPlaying) this.playMusic(menuSong); 
	}
	
	private void startGameScene() {
		// we set songPlaying to true so that when we switch back to Menu, we play the song
		if(Menu.songPlaying == false) Menu.songPlaying = true;
		
		// stop the song so we can play our own song for gametimer and gameover
		Menu.mediaPlayer.stop(); 
		
		Select select = new Select(stage);
		stage.setScene(select.getScene());
	}

	public void setStage(Stage stage) {	
		// Make the ImageView fill the VBox
		this.imageView.setFitWidth(Menu.WINDOW_WIDTH); // Adjust width
		this.imageView.setFitHeight(Menu.WINDOW_HEIGHT); // Adjust height
		this.imageView.setPreserveRatio(false);

		// this is for when user pressed the 'X' button of the window, stopping the thread
		this.stage.setOnCloseRequest(new javafx.event.EventHandler<WindowEvent>() {
			@Override
			public void handle(WindowEvent event) {
				Player.runningStatus(false); // stops the player threads
			}
		});

		stage.setFullScreen(false); // makes the screen not resizable
		stage.setResizable(false);

		stage.setTitle("LABAN JAN! JAN MADUGO!");
		stage.setScene(this.scene);
		stage.show();
		this.start();
	}
	
	private void playMusic(String chooseMusic) {
		this.music = new Media(getClass().getResource(chooseMusic).toExternalForm());
		Menu.mediaPlayer = new MediaPlayer(music);
    	Menu.mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
    	Menu.mediaPlayer.play();    	
    }

	public static void animateBtn(Button btnBack) {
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

	private void update() {
		long now = System.currentTimeMillis();
		if (now - lastUpdateTime > FRAME_DURATION) {
			frameIndex = (frameIndex + 1) % SPRITESHEET_TOTAL_FRAMES;
			lastUpdateTime = now;
		}
	}

	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		// title
		gc.drawImage(titleImg, 400, 30);

		// sprites
		gc.drawImage(boxerRun.getImage(),
				frameIndex * boxerRun.getFrameWidth(), 0,
				boxerRun.getFrameWidth(), boxerRun.getFrameHeight(),
				boxerX, boxerY, boxerRun.getFrameWidth(), boxerRun.getFrameHeight());

		gc.drawImage(ninjaRun.getImage(),
				frameIndex * ninjaRun.getFrameWidth(), 0,
				ninjaRun.getFrameWidth(), ninjaRun.getFrameHeight(),
				ninjaX, ninjaY, ninjaRun.getFrameWidth(), ninjaRun.getFrameHeight());

		gc.drawImage(knightRun.getImage(),
				frameIndex * knightRun.getFrameWidth(), 0,
				knightRun.getFrameWidth(), knightRun.getFrameHeight(),
				knightX, knightY, knightRun.getFrameWidth(), knightRun.getFrameHeight());
	}

	@Override
	public void handle(long now) {
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			this.update();
			this.render();
			lastFrameTime = now;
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
