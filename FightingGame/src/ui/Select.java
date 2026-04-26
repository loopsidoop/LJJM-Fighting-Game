package ui;

import game.Game;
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
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import utils.SpriteSheet;

// CHARACTER AND BACKGROUND SELECTION
public class Select extends AnimationTimer{
	private Stage stage;
	private Scene scene;
	private StackPane root;

	private GraphicsContext gc;
	private Canvas canvas;

	// for keeping track of frames
	private int frameIndex = 0;
	private int frameIndexp2 = 0;
	private long lastUpdateTime = 0;
	private long lastUpdateTimep2 = 0;
	private long lastFrameTime = 0;
	private static final long FRAME_DURATION = 1000 / 24;

	// background images
	private Image charSelectBgImg = new Image(getClass().getResource("/resources/images/background/selection/charSelectBg.png").toExternalForm()); 
	
	private Image mountain = new Image(getClass().getResource("/resources/images/background/selection/mountainBgSelection.png").toExternalForm()); 
	private Image jungle = new Image(getClass().getResource("/resources/images/background/selection/jungleBgSelection.png").toExternalForm()); 
	private Image desert = new Image(getClass().getResource("/resources/images/background/selection/desertBgSelection.png").toExternalForm()); 
	private Image cityDirty = new Image(getClass().getResource("/resources/images/background/selection/cityDirtyBgSelection.png").toExternalForm()); 
	private Image cityClean = new Image(getClass().getResource("/resources/images/background/selection/cityCleanBgSelection.png").toExternalForm()); 
	
	private Image bgImg = charSelectBgImg;	// the actual background being shown
	
	// spawn positions
	private int p1SelectionX = 150; 
	private int p2SelectionX = 750; 
	private int selectionY = 300;
	private String p1Character = "boxer"; // default character
	private String p2Character = "boxer"; 
	private boolean p1HasSelected = false;
	private boolean p2HasSelected = false;
	
	private final int SPRITESHEET_TOTAL_FRAMES = 14;
	
	// sprite sheets
	private SpriteSheet boxerIdleP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/resources/images/spritesheets/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdleP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/resources/images/spritesheets/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdleP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/resources/images/spritesheets/NinjaIdleLock.png", 14, 384, 384);
	private SpriteSheet boxerIdleP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/resources/images/spritesheets/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdleP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/resources/images/spritesheets/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdleP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/resources/images/spritesheets/NinjaIdleLock.png", 14, 384, 384);
	private SpriteSheet boxerSelectedP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/resources/images/spritesheets/BoxerWin.png", 12, 384, 384);
	private SpriteSheet knightSelectedP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/resources/images/spritesheets/KnightWin.png", 12, 384, 384);
	private SpriteSheet boxerSelectedP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/resources/images/spritesheets/BoxerWin.png", 12, 384, 384);
	private SpriteSheet knightSelectedP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/resources/images/spritesheets/KnightWin.png", 12, 384, 384);
	
	// font
	public final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 30);
	
	// btn images
	private Image leftImg = new Image(getClass().getResource("/resources/images/ui/buttons/backBtn.png").toExternalForm());
	private Image rightImg = new Image(getClass().getResource("/resources/images/ui/buttons/rightBtn.png").toExternalForm());
	private Image startImg = new Image(getClass().getResource("/resources/images/ui/buttons/startBtn.png").toExternalForm());
	
	private boolean havePlayersSelected = false;
	private boolean doneWithCharSelect = false;
	private boolean isBgButtonAdded = false; // for only adding the bg buttons ONCE character selection is done
	private String background = "mountain"; 
	
	// select and gameTimer music
	private Media music;
	private MediaPlayer mediaPlayer;
	private final String gamePlaySong = "/resources/audio/jojo2.mp3";
	
	// CONSTRUCTOR
	public Select(Stage stage) {
		this.stage = stage;

		this.root = new StackPane();
		this.scene = new Scene(root);

		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();

		scene.setOnKeyPressed(e -> {
			KeyCode code = e.getCode();
			if (game.NetworkManager.isMultiplayer && !game.NetworkManager.isInjecting) {
				if (game.NetworkManager.isHost && utils.KeyBinds.P2_KEYS.contains(code)) return;
				if (!game.NetworkManager.isHost && utils.KeyBinds.P1_KEYS.contains(code)) return;
				game.NetworkManager.sendKeyEvent(true, code);
			}
			handleKeyPress(code);
		});
		this.root.getChildren().add(this.canvas);
		
		this.setStage();
		this.start();
		
		playMusic(gamePlaySong);
	}
	
	// PLAY MUSIC
	private void playMusic(String chooseMusic) {
		this.music = new Media(getClass().getResource(chooseMusic).toExternalForm());
		this.mediaPlayer = new MediaPlayer(music);
    	mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
    	mediaPlayer.play();    	
    }
	
	// handle key presses
	private void handleKeyPress(KeyCode key) {
		if (!havePlayersSelected) {			
			// player 1
			if (key == KeyCode.A && !p1HasSelected) {
				cycleCharacterLeftP1();
			} else if (key == KeyCode.D && !p1HasSelected) {
				cycleCharacterRightP1();
			} else if (key == KeyCode.F && !p1Character.equals("ninja") && !p1HasSelected) {		
//				System.out.println("P1 has selected: " + p1Character);
				p1HasSelected = true;
				frameIndex = 0;
			}
			
			// player 2
			if (key == KeyCode.LEFT && !p2HasSelected) {
				cycleCharacterLeftP2();
			} else if (key == KeyCode.RIGHT && !p2HasSelected) {
				cycleCharacterRightP2();
			} else if (key == KeyCode.NUMPAD1 && !p2Character.equals("ninja") && !p2HasSelected) {
//				System.out.println("P2 has selected: " + p2Character);
				p2HasSelected = true;
				frameIndexp2 = 0;
			}
		} 
	}
	
	// when pressed A, cycle thru characters to the left
	private void cycleCharacterLeftP1() {
        switch (p1Character) {
            case "boxer":
                p1Character = "knight";
                break;
            case "knight":
                p1Character = "ninja";
                break;
            case "ninja":
                p1Character = "boxer";
                break;
        }
    }
	
	// when pressed D, cycle thru characters to the right
	private void cycleCharacterRightP1() {
        switch (p1Character) {
            case "boxer":
                p1Character = "ninja";
                break;
            case "ninja":
                p1Character = "knight";
                break;
            case "knight":
                p1Character = "boxer";
                break;
        }
    }
	
	// when pressed left, cycle thru characters to the left
	private void cycleCharacterLeftP2() {
		switch (p2Character) {
		case "boxer":
			p2Character = "knight";
			break;
		case "knight":
			p2Character = "ninja";
			break;
		case "ninja":
			p2Character = "boxer";
			break;
		}
	}

	// when pressed right, cycle thru characters to the right
	private void cycleCharacterRightP2() {
		switch (p2Character) {
		case "boxer":
			p2Character = "ninja";
			break;
		case "ninja":
			p2Character = "knight";
			break;
		case "knight":
			p2Character = "boxer";
			break;
		}
	}
	
	// cycle thru backgrounds
	private void cycleBGLeft() {
		switch (background) {
		case "mountain":
			background = "cityDirty";
			bgImg = cityDirty;
			break;
		case "cityDirty":
			background = "desert";
			bgImg = desert;
			break;
		case "desert":
			background = "cityClean";
			bgImg = cityClean;
			break;
		case "cityClean":
			background = "jungle";
			bgImg = jungle;
			break;
		case "jungle":
			background = "mountain";
			bgImg = mountain;
			break;
		}
	}
	
	// cycle thru backgrounds the other way
	private void cycleBGRight() {
		switch (background) {
		case "mountain":
			background = "jungle";
			bgImg = jungle;
			break;
		case "cityDirty":
			background = "mountain";
			bgImg = mountain;
			break;
		case "desert":
			background = "cityDirty";
			bgImg = cityDirty;
			break;
		case "cityClean":
			background = "desert";
			bgImg = desert;
			break;
		case "jungle":
			background = "cityClean";
			bgImg = cityClean;
			break;
		}
	}

	// which part of the sprite sheet to show
	private void update() {
		long now = System.currentTimeMillis();
		// p1
		if (!p1HasSelected) {			
			if (now - lastUpdateTime > FRAME_DURATION) {
				frameIndex = (frameIndex + 1) % SPRITESHEET_TOTAL_FRAMES;
				lastUpdateTime = now;
			}
		} else {
			if (now - lastUpdateTime > FRAME_DURATION && frameIndex < 11) {
				frameIndex = (frameIndex + 1);
				lastUpdateTime = now;
			}
		}
		// p2
		if (!p2HasSelected) {			
			if (now - lastUpdateTimep2 > FRAME_DURATION) {
				frameIndexp2 = (frameIndexp2 + 1) % SPRITESHEET_TOTAL_FRAMES;
				lastUpdateTimep2 = now;
			}
		} else {
			if (now - lastUpdateTimep2 > FRAME_DURATION && frameIndexp2 < 11) {
				frameIndexp2 = (frameIndexp2 + 1);
				lastUpdateTimep2 = now;
			}
		}
	}

	// render or draw the sprites accordingly
	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(bgImg, 0, 0); // set bg

		gc.setFont(pixelFont); // text for when players have selected their character
		gc.setFill(javafx.scene.paint.Color.WHITE); 

		SpriteSheet p1Sheet = getCurrentSheetP1(p1Character); // get the sheet of the character chosen
		SpriteSheet p2Sheet = getCurrentSheetP2(p2Character);
		
		// draw the sprite
		gc.drawImage(p1Sheet.getImage(),
				frameIndex * p1Sheet.getFrameWidth(), 0,
				p1Sheet.getFrameWidth(), p1Sheet.getFrameHeight(),
				p1SelectionX, selectionY, p1Sheet.getFrameWidth(), p1Sheet.getFrameHeight());
		
		gc.drawImage(p2Sheet.getImage(),
				frameIndexp2 * p2Sheet.getFrameWidth(), 0,
				p2Sheet.getFrameWidth(), p2Sheet.getFrameHeight(),
				p2SelectionX, selectionY, p2Sheet.getFrameWidth(), p2Sheet.getFrameHeight());
		
		// render text that the players have chosen their character
	    if (p1HasSelected) {
	        gc.fillText("Player 1: " + p1Character + "!", p1SelectionX + 50, selectionY + 50);
	    }

	    if (p2HasSelected) {
	        gc.fillText("Player 2: " + p2Character + "!", p2SelectionX + 50, selectionY + 50);
	    }
	    
	    if (p1HasSelected && p2HasSelected && !isBgButtonAdded) {
	        havePlayersSelected = true;
	        addBgBtns();
	        isBgButtonAdded = true; // so btns are only added once
	    }
	}
	
	// only render buttons after choosing character
	private void addBgBtns() {
		// left button
        Button btnLeft = new Button();
        ImageView btnLeftImg = new ImageView(leftImg);
        btnLeft.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
        btnLeft.setGraphic(btnLeftImg);
		StackPane.setAlignment(btnLeft, Pos.CENTER_LEFT);  
		btnLeft.setTranslateX(50);  
		
		// right
		Button btnRight = new Button();
        ImageView btnRightImg = new ImageView(rightImg);
        btnRight.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
        btnRight.setGraphic(btnRightImg);
		StackPane.setAlignment(btnRight, Pos.CENTER_RIGHT);  
		btnRight.setTranslateX(-50);  
		
		// start
		Button btnStart = new Button();
        ImageView btnStartImg = new ImageView(startImg);
        btnStart.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
        btnStart.setGraphic(btnStartImg);
		StackPane.setAlignment(btnStart, Pos.CENTER);  		

		// animate buttons
		Menu.animateBtn(btnLeft);
		Menu.animateBtn(btnRight);
		Menu.animateBtn(btnStart);

		// set action to buttons when clicked
		btnLeft.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				cycleBGLeft();
			}
		});
		btnRight.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				cycleBGRight();
			}
		});
		btnStart.setOnAction(new EventHandler<ActionEvent>() { // create & start a game
			public void handle(ActionEvent e) {
//				System.out.println("Background has selected: " + background);
				Game game = new Game(stage, p1Character, p2Character, background, mediaPlayer);
				stage.setScene(game.getScene());
			}
		});

		this.root.getChildren().add(btnLeft);
		this.root.getChildren().add(btnRight);
		this.root.getChildren().add(btnStart);
	}

	// gets the the sprite sheet of the character being shown
	private SpriteSheet getCurrentSheetP1(String character) {
		if (!p1HasSelected) {
			switch (character) {
			case "boxer": return boxerIdleP1;
			case "knight": return knightIdleP1;
			case "ninja": return ninjaIdleP1;
			default:
				return boxerIdleP1;
			}
		} else {
			switch (character) {
			case "boxer": return boxerSelectedP1;
			case "knight": return knightSelectedP1;
			default:
				return boxerIdleP1;
			}
		}
		
	}
	
	private SpriteSheet getCurrentSheetP2(String character) {
		if (!p2HasSelected) {
			switch (character) {
			case "boxer": return boxerIdleP2;
			case "knight": return knightIdleP2;
			case "ninja": return ninjaIdleP2;
			default:
				return boxerIdleP2;
			}
		} else {
			switch (character) {
			case "boxer": return boxerSelectedP2;
			case "knight": return knightSelectedP2;
			default:
				return boxerIdleP2;
			}
		}		
	}

	@Override
	public void handle(long now) {
		if (p1HasSelected && p2HasSelected) {
			havePlayersSelected = true;
			
			if (!doneWithCharSelect) {
	            background = "mountain";
	            bgImg = mountain;
	            doneWithCharSelect = true; // so this only happens once when character selection is done
	        }
		}
		
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			this.update();
			this.render();
			lastFrameTime = now;
		}
	}

	// SCENE AND STAGE GETTERS ----------------------------------------------------------
	public void setStage() {
		stage.setScene(this.scene);
		stage.show();
	}

	public Scene getScene() {
		return scene;
	}
}
 