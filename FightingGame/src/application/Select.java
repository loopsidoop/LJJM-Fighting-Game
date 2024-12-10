package application;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Select extends AnimationTimer{
	private Stage stage;
	private Scene scene;
	private StackPane root;

	private GraphicsContext gc;
	private Canvas canvas;

	private int frameIndex = 0;
	private int frameIndexp2 = 0;
	private long lastUpdateTime = 0;
	private long lastUpdateTimep2 = 0;
	private long lastFrameTime = 0;
	private static final long FRAME_DURATION = 1000 / 24;

	// background images
	private Image charSelectBgImg = new Image(getClass().getResource("/bgImage/charSelectBg.png").toExternalForm()); 
	
	private Image mountain = new Image(getClass().getResource("/bgImage/mountainBgSelection.png").toExternalForm()); 
	private Image jungle = new Image(getClass().getResource("/bgImage/jungleBgSelection.png").toExternalForm()); 
	private Image desert = new Image(getClass().getResource("/bgImage/desertBgSelection.png").toExternalForm()); 
	private Image cityDirty = new Image(getClass().getResource("/bgImage/cityDirtyBgSelection.png").toExternalForm()); 
	private Image cityClean = new Image(getClass().getResource("/bgImage/cityCleanBgSelection.png").toExternalForm()); 
	
	private Image bgImg = charSelectBgImg;	// the actual background being shown

	private int p1SelectionX = 125; 
	private int p2SelectionX = 775; 
	private int selectionY = 300;
	private String p1Character = "boxer"; // default character
	private String p2Character = "boxer"; 
	private boolean p1HasSelected = false;
	private boolean p2HasSelected = false;
	
	private final int SPRITESHEET_TOTAL_FRAMES = 14;
	
	// sprite sheets
	private SpriteSheet boxerIdleP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/player/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdleP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/player/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdleP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/player/NinjaIdleLock.png", 14, 384, 384);
	private SpriteSheet boxerIdleP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/player/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdleP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/player/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdleP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/player/NinjaIdleLock.png", 14, 384, 384);
	private SpriteSheet boxerSelectedP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/player/BoxerWin.png", 12, 384, 384);
	private SpriteSheet knightSelectedP1 = new SpriteSheet(this.p1SelectionX, this.selectionY,"/player/KnightWin.png", 12, 384, 384);
	private SpriteSheet boxerSelectedP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/player/BoxerWin.png", 12, 384, 384);
	private SpriteSheet knightSelectedP2 = new SpriteSheet(this.p2SelectionX, this.selectionY,"/player/KnightWin.png", 12, 384, 384);
	
	public final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/fonts/pixelFont.ttf"), 30);
	
	private boolean havePlayersSelected = false;
	private boolean hasSelectedBg = false;
	private boolean doneWithCharSelect = false;
	private String background = "mountain"; 
	
	// CONSTRUCTOR
	public Select(Stage stage) {
		this.stage = stage;

		this.root = new StackPane();
		this.scene = new Scene(root);

		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();

		scene.setOnKeyPressed(e -> handleKeyPress(e.getCode()));

		this.root.getChildren().add(this.canvas);

		this.setStage();
		this.start();
	}

	public void setStage() {
		stage.setScene(this.scene);
		stage.show();
	}

	public Scene getScene() {
		return scene;
	}

	// handle key presses
	private void handleKeyPress(KeyCode key) {
		if (!havePlayersSelected) {			
			// player 1
			if (key == KeyCode.A && !p1HasSelected) {
				cycleCharacterLeftP1();
			} else if (key == KeyCode.D && !p1HasSelected) {
				cycleCharacterRightP1();
			} else if (key == KeyCode.F && p1Character.equals("ninja")) {
				// *WRONG BUZZER* sfx (to be implemented)
			} else if (key == KeyCode.F) {		
				System.out.println("P1 has selected: " + p1Character);
				p1HasSelected = true;
				frameIndex = 0;
			}
			
			// player 2
			if (key == KeyCode.LEFT && !p2HasSelected) {
				cycleCharacterLeftP2();
			} else if (key == KeyCode.RIGHT && !p2HasSelected) {
				cycleCharacterRightP2();
			} else if (key == KeyCode.NUMPAD1 && !p2Character.equals("ninja")) {
				System.out.println("P2 has selected: " + p2Character);
				p2HasSelected = true;
				frameIndexp2 = 0;
			}
		} else {
			if ((key == KeyCode.A || key == KeyCode.LEFT) && !hasSelectedBg) {
				cycleBGLeft();
			} else if ((key == KeyCode.D || key == KeyCode.RIGHT) && !hasSelectedBg) {
				cycleBGRight();
			} else if (key == KeyCode.F) {		
				System.out.println("Background has selected: " + background);
				hasSelectedBg = true;
				Game game = new Game(this.stage, p1Character, p2Character);
				this.stage.setScene(game.getScene());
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
	
	// when pressed A, cycle thru characters to the left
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

	// when pressed D, cycle thru characters to the right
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

	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(bgImg, 0, 0); // set bg

		gc.setFont(pixelFont); // add text when players have selected their character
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
		

	    if (p1HasSelected) {
	        gc.fillText("Player 1: " + p1Character + "!", p1SelectionX + 50, selectionY + p1Sheet.getFrameHeight() + 10);
	    }

	    if (p2HasSelected) {
	        gc.fillText("Player 2: " + p2Character + "!", p2SelectionX + 50, selectionY + p2Sheet.getFrameHeight() + 10);
	    }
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
}
 