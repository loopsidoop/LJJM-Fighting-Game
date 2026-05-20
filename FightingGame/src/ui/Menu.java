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
	private int redBoxerX   = 420;
	private int blueBoxerX  = 570;
	private int greenBoxerX = 740;
	private int pinkBoxerX  = 900;
	private int redBoxerY   = 325;
	private int blueBoxerY  = 280;
	private int greenBoxerY = 310;
	private int pinkBoxerY  = 280;

	// sprite sheets
	private SpriteSheet redBoxerRun   = new SpriteSheet(this.redBoxerX,   this.redBoxerY,   "/resources/images/spritesheets/RedBoxerRun.png",   16, 384, 384);
	private SpriteSheet blueBoxerRun  = new SpriteSheet(this.blueBoxerX,  this.blueBoxerY,  "/resources/images/spritesheets/BlueBoxerRun.png",  16, 384, 384);
	private SpriteSheet greenBoxerRun = new SpriteSheet(this.greenBoxerX, this.greenBoxerY, "/resources/images/spritesheets/GreenBoxerRun.png", 16, 384, 384);
	private SpriteSheet pinkBoxerRun  = new SpriteSheet(this.pinkBoxerX,  this.pinkBoxerY,  "/resources/images/spritesheets/PinkBoxerRun.png",  16, 384, 384);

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
		
		btnPlay.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				// set to false so that when we switch scene back to Menu, it doesn't overlap in playing the same music\
				Menu.songPlaying = false; 
				PlayLobby playLobby = new PlayLobby(stage);
				stage.setScene(playLobby.getScene());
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
//    	Menu.mediaPlayer.play();    	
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
		gc.drawImage(titleImg, 400, 20);

		// sprites — each boxer starts at a different frame offset for staggered animation
		int redFrame   = frameIndex % SPRITESHEET_TOTAL_FRAMES;
		int blueFrame  = (frameIndex + 4)  % SPRITESHEET_TOTAL_FRAMES;
		int greenFrame = (frameIndex + 8)  % SPRITESHEET_TOTAL_FRAMES;
		int pinkFrame  = (frameIndex + 12) % SPRITESHEET_TOTAL_FRAMES;

		gc.drawImage(redBoxerRun.getImage(),
				redFrame * redBoxerRun.getFrameWidth(), 0,
				redBoxerRun.getFrameWidth(), redBoxerRun.getFrameHeight(),
				redBoxerX, redBoxerY, redBoxerRun.getFrameWidth(), redBoxerRun.getFrameHeight());

		gc.drawImage(blueBoxerRun.getImage(),
				blueFrame * blueBoxerRun.getFrameWidth(), 0,
				blueBoxerRun.getFrameWidth(), blueBoxerRun.getFrameHeight(),
				blueBoxerX, blueBoxerY, blueBoxerRun.getFrameWidth(), blueBoxerRun.getFrameHeight());

		gc.drawImage(greenBoxerRun.getImage(),
				greenFrame * greenBoxerRun.getFrameWidth(), 0,
				greenBoxerRun.getFrameWidth(), greenBoxerRun.getFrameHeight(),
				greenBoxerX, greenBoxerY, greenBoxerRun.getFrameWidth(), greenBoxerRun.getFrameHeight());

		gc.drawImage(pinkBoxerRun.getImage(),
				pinkFrame * pinkBoxerRun.getFrameWidth(), 0,
				pinkBoxerRun.getFrameWidth(), pinkBoxerRun.getFrameHeight(),
				pinkBoxerX, pinkBoxerY, pinkBoxerRun.getFrameWidth(), pinkBoxerRun.getFrameHeight());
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
