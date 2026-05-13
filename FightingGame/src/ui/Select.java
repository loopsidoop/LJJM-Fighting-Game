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

public class Select extends AnimationTimer{
	private Stage stage;
	private Scene scene;
	private StackPane root;

	private GraphicsContext gc;
	private Canvas canvas;

	private int frameIndex = 0;
	private int frameIndexp2 = 0;
	private int frameIndexp3 = 0;
	private int frameIndexp4 = 0;
	private long lastUpdateTime = 0;
	private long lastUpdateTimep2 = 0;
	private long lastUpdateTimep3 = 0;
	private long lastUpdateTimep4 = 0;
	private long lastFrameTime = 0;
	private static final long FRAME_DURATION = 1000 / 24;

	private Image charSelectBgImg = new Image(getClass().getResource("/resources/images/background/selection/charSelectBg.png").toExternalForm()); 
	private Image mountain = new Image(getClass().getResource("/resources/images/background/selection/mountainBgSelection.png").toExternalForm()); 
	private Image jungle = new Image(getClass().getResource("/resources/images/background/selection/jungleBgSelection.png").toExternalForm()); 
	private Image desert = new Image(getClass().getResource("/resources/images/background/selection/desertBgSelection.png").toExternalForm()); 
	private Image cityDirty = new Image(getClass().getResource("/resources/images/background/selection/cityDirtyBgSelection.png").toExternalForm()); 
	private Image cityClean = new Image(getClass().getResource("/resources/images/background/selection/cityCleanBgSelection.png").toExternalForm()); 
	private Image bgImg = charSelectBgImg;	
	
	// spawn positions (1280 total width)
	private int p1SelectionX = 50; 
	private int p2SelectionX = 350; 
	private int p3SelectionX = 650;
	private int p4SelectionX = 950;
	private int selectionY = 300;
	private String p1Character = "boxer"; 
	private String p2Character = "boxer"; 
	private String p3Character = "boxer"; 
	private String p4Character = "boxer"; 
	private boolean p1HasSelected = false;
	private boolean p2HasSelected = false;
	private boolean p3HasSelected = false;
	private boolean p4HasSelected = false;
	
	private final int SPRITESHEET_TOTAL_FRAMES = 14;
	
	// sprite sheets
	private SpriteSheet boxerIdleP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdleP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdleP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/NinjaIdleLock.png", 14, 384, 384);
	private SpriteSheet boxerIdleP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdleP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdleP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/NinjaIdleLock.png", 14, 384, 384);
	private SpriteSheet boxerIdleP3 = new SpriteSheet(p3SelectionX, selectionY,"/resources/images/spritesheets/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdleP3 = new SpriteSheet(p3SelectionX, selectionY,"/resources/images/spritesheets/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdleP3 = new SpriteSheet(p3SelectionX, selectionY,"/resources/images/spritesheets/NinjaIdleLock.png", 14, 384, 384);
	private SpriteSheet boxerIdleP4 = new SpriteSheet(p4SelectionX, selectionY,"/resources/images/spritesheets/BoxerIdle.png", 14, 384, 384);
	private SpriteSheet knightIdleP4 = new SpriteSheet(p4SelectionX, selectionY,"/resources/images/spritesheets/KnightIdle.png", 14, 384, 384);
	private SpriteSheet ninjaIdleP4 = new SpriteSheet(p4SelectionX, selectionY,"/resources/images/spritesheets/NinjaIdleLock.png", 14, 384, 384);
	
	private SpriteSheet boxerSelectedP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/BoxerWin.png", 12, 384, 384);
	private SpriteSheet knightSelectedP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/KnightWin.png", 12, 384, 384);
	private SpriteSheet boxerSelectedP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/BoxerWin.png", 12, 384, 384);
	private SpriteSheet knightSelectedP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/KnightWin.png", 12, 384, 384);
	private SpriteSheet boxerSelectedP3 = new SpriteSheet(p3SelectionX, selectionY,"/resources/images/spritesheets/BoxerWin.png", 12, 384, 384);
	private SpriteSheet knightSelectedP3 = new SpriteSheet(p3SelectionX, selectionY,"/resources/images/spritesheets/KnightWin.png", 12, 384, 384);
	private SpriteSheet boxerSelectedP4 = new SpriteSheet(p4SelectionX, selectionY,"/resources/images/spritesheets/BoxerWin.png", 12, 384, 384);
	private SpriteSheet knightSelectedP4 = new SpriteSheet(p4SelectionX, selectionY,"/resources/images/spritesheets/KnightWin.png", 12, 384, 384);
	
	public final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 30);
	
	private Image leftImg = new Image(getClass().getResource("/resources/images/ui/buttons/backBtn.png").toExternalForm());
	private Image rightImg = new Image(getClass().getResource("/resources/images/ui/buttons/rightBtn.png").toExternalForm());
	private Image startImg = new Image(getClass().getResource("/resources/images/ui/buttons/startBtn.png").toExternalForm());
	
	private boolean havePlayersSelected = false;
	private boolean doneWithCharSelect = false;
	private boolean isBgButtonAdded = false;
	private String background = "mountain"; 
	
	private boolean p1ReadyToStart = false;
	private boolean p2ReadyToStart = false;
	private boolean p3ReadyToStart = false;
	private boolean p4ReadyToStart = false;
	
	private Media music;
	private MediaPlayer mediaPlayer;
	private final String gamePlaySong = "/resources/audio/jojo2.mp3";
	
	public Select(Stage stage) {
		this.stage = stage;
		this.root = new StackPane();
		this.scene = new Scene(root);
		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();

		game.MultiplayerInputManager inputManager = null;
		if (game.NetworkManager.isMultiplayer) {
			inputManager = new game.MultiplayerInputManager(game.NetworkManager.localPlayerId);
		}
		final game.MultiplayerInputManager finalInputManager = inputManager;

		scene.setOnKeyPressed(e -> {
			KeyCode code = e.getCode();
			if (game.NetworkManager.isMultiplayer && !game.NetworkManager.isInjecting) {
				KeyCode translated = finalInputManager.translateLocalKey(code);
				if (translated == null) return; // ignore inputs not belonging to the local player
				code = translated;
				game.NetworkManager.sendKeyEvent(true, code);
			}
			handleKeyPress(code);
		});
		this.root.getChildren().add(this.canvas);
		
		this.setStage();
		this.start();
		playMusic(gamePlaySong);
	}
	
	private void playMusic(String chooseMusic) {
		this.music = new Media(getClass().getResource(chooseMusic).toExternalForm());
		this.mediaPlayer = new MediaPlayer(music);
    	mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
    }
	
	private void handleKeyPress(KeyCode key) {
		if (!havePlayersSelected) {			
			// player 1
			if (key == KeyCode.A && !p1HasSelected) { cycleCharacterLeft(1); } 
			else if (key == KeyCode.D && !p1HasSelected) { cycleCharacterRight(1); } 
			else if (key == KeyCode.F && !p1Character.equals("ninja") && !p1HasSelected) { p1HasSelected = true; frameIndex = 0; }
			
			// player 2
			if (key == KeyCode.LEFT && !p2HasSelected) { cycleCharacterLeft(2); } 
			else if (key == KeyCode.RIGHT && !p2HasSelected) { cycleCharacterRight(2); } 
			else if (key == KeyCode.NUMPAD1 && !p2Character.equals("ninja") && !p2HasSelected) { p2HasSelected = true; frameIndexp2 = 0; }
			
			// player 3 (J, L, I)
			if (key == KeyCode.J && !p3HasSelected) { cycleCharacterLeft(3); } 
			else if (key == KeyCode.L && !p3HasSelected) { cycleCharacterRight(3); } 
			else if (key == KeyCode.I && !p3Character.equals("ninja") && !p3HasSelected) { p3HasSelected = true; frameIndexp3 = 0; }
			
			// player 4 (NUMPAD4, NUMPAD6, NUMPAD7)
			if (key == KeyCode.NUMPAD4 && !p4HasSelected) { cycleCharacterLeft(4); } 
			else if (key == KeyCode.NUMPAD6 && !p4HasSelected) { cycleCharacterRight(4); } 
			else if (key == KeyCode.NUMPAD7 && !p4Character.equals("ninja") && !p4HasSelected) { p4HasSelected = true; frameIndexp4 = 0; }
		} 
	}
	
	private void cycleCharacterLeft(int playerNum) {
	    String curr = "";
	    if(playerNum == 1) curr = p1Character;
	    if(playerNum == 2) curr = p2Character;
	    if(playerNum == 3) curr = p3Character;
	    if(playerNum == 4) curr = p4Character;
	    
	    String next = "boxer";
        switch (curr) {
            case "boxer": next = "knight"; break;
            case "knight": next = "ninja"; break;
            case "ninja": next = "boxer"; break;
        }
        
        if(playerNum == 1) p1Character = next;
	    if(playerNum == 2) p2Character = next;
	    if(playerNum == 3) p3Character = next;
	    if(playerNum == 4) p4Character = next;
    }
	
	private void cycleCharacterRight(int playerNum) {
        String curr = "";
	    if(playerNum == 1) curr = p1Character;
	    if(playerNum == 2) curr = p2Character;
	    if(playerNum == 3) curr = p3Character;
	    if(playerNum == 4) curr = p4Character;
	    
	    String next = "boxer";
        switch (curr) {
            case "boxer": next = "ninja"; break;
            case "ninja": next = "knight"; break;
            case "knight": next = "boxer"; break;
        }
        
        if(playerNum == 1) p1Character = next;
	    if(playerNum == 2) p2Character = next;
	    if(playerNum == 3) p3Character = next;
	    if(playerNum == 4) p4Character = next;
    }
	
	private void cycleBGLeft() {
		switch (background) {
		case "mountain": background = "cityDirty"; bgImg = cityDirty; break;
		case "cityDirty": background = "desert"; bgImg = desert; break;
		case "desert": background = "cityClean"; bgImg = cityClean; break;
		case "cityClean": background = "jungle"; bgImg = jungle; break;
		case "jungle": background = "mountain"; bgImg = mountain; break;
		}
	}
	
	private void cycleBGRight() {
		switch (background) {
		case "mountain": background = "jungle"; bgImg = jungle; break;
		case "cityDirty": background = "mountain"; bgImg = mountain; break;
		case "desert": background = "cityDirty"; bgImg = cityDirty; break;
		case "cityClean": background = "desert"; bgImg = desert; break;
		case "jungle": background = "cityClean"; bgImg = cityClean; break;
		}
	}

	private void update() {
		long now = System.currentTimeMillis();
		// p1
		if (!p1HasSelected) { if (now - lastUpdateTime > FRAME_DURATION) { frameIndex = (frameIndex + 1) % SPRITESHEET_TOTAL_FRAMES; lastUpdateTime = now; } } 
		else { if (now - lastUpdateTime > FRAME_DURATION && frameIndex < 11) { frameIndex++; lastUpdateTime = now; } }
		// p2
		if (!p2HasSelected) { if (now - lastUpdateTimep2 > FRAME_DURATION) { frameIndexp2 = (frameIndexp2 + 1) % SPRITESHEET_TOTAL_FRAMES; lastUpdateTimep2 = now; } } 
		else { if (now - lastUpdateTimep2 > FRAME_DURATION && frameIndexp2 < 11) { frameIndexp2++; lastUpdateTimep2 = now; } }
		// p3
		if (!p3HasSelected) { if (now - lastUpdateTimep3 > FRAME_DURATION) { frameIndexp3 = (frameIndexp3 + 1) % SPRITESHEET_TOTAL_FRAMES; lastUpdateTimep3 = now; } } 
		else { if (now - lastUpdateTimep3 > FRAME_DURATION && frameIndexp3 < 11) { frameIndexp3++; lastUpdateTimep3 = now; } }
		// p4
		if (!p4HasSelected) { if (now - lastUpdateTimep4 > FRAME_DURATION) { frameIndexp4 = (frameIndexp4 + 1) % SPRITESHEET_TOTAL_FRAMES; lastUpdateTimep4 = now; } } 
		else { if (now - lastUpdateTimep4 > FRAME_DURATION && frameIndexp4 < 11) { frameIndexp4++; lastUpdateTimep4 = now; } }
	}

	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(bgImg, 0, 0);

		gc.setFont(pixelFont);
		gc.setFill(javafx.scene.paint.Color.WHITE); 

		SpriteSheet p1Sheet = getCurrentSheet(1, p1Character);
		SpriteSheet p2Sheet = getCurrentSheet(2, p2Character);
		SpriteSheet p3Sheet = getCurrentSheet(3, p3Character);
		SpriteSheet p4Sheet = getCurrentSheet(4, p4Character);
		
		gc.drawImage(p1Sheet.getImage(), frameIndex * p1Sheet.getFrameWidth(), 0, p1Sheet.getFrameWidth(), p1Sheet.getFrameHeight(), p1SelectionX, selectionY, p1Sheet.getFrameWidth(), p1Sheet.getFrameHeight());
		gc.drawImage(p2Sheet.getImage(), frameIndexp2 * p2Sheet.getFrameWidth(), 0, p2Sheet.getFrameWidth(), p2Sheet.getFrameHeight(), p2SelectionX, selectionY, p2Sheet.getFrameWidth(), p2Sheet.getFrameHeight());
		gc.drawImage(p3Sheet.getImage(), frameIndexp3 * p3Sheet.getFrameWidth(), 0, p3Sheet.getFrameWidth(), p3Sheet.getFrameHeight(), p3SelectionX, selectionY, p3Sheet.getFrameWidth(), p3Sheet.getFrameHeight());
		gc.drawImage(p4Sheet.getImage(), frameIndexp4 * p4Sheet.getFrameWidth(), 0, p4Sheet.getFrameWidth(), p4Sheet.getFrameHeight(), p4SelectionX, selectionY, p4Sheet.getFrameWidth(), p4Sheet.getFrameHeight());
		
	    if (p1HasSelected) gc.fillText("P1: " + p1Character, p1SelectionX + 50, selectionY + 50);
	    if (p2HasSelected) gc.fillText("P2: " + p2Character, p2SelectionX + 50, selectionY + 50);
	    if (p3HasSelected) gc.fillText("P3: " + p3Character, p3SelectionX + 50, selectionY + 50);
	    if (p4HasSelected) gc.fillText("P4: " + p4Character, p4SelectionX + 50, selectionY + 50);
	    
	    if (p1HasSelected && p2HasSelected && p3HasSelected && p4HasSelected && !isBgButtonAdded) {
	        havePlayersSelected = true;
	        addBgBtns();
	        isBgButtonAdded = true;
	    }
	}
	
	private void addBgBtns() {
        Button btnLeft = new Button();
        ImageView btnLeftImg = new ImageView(leftImg);
        btnLeft.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); 
        btnLeft.setGraphic(btnLeftImg);
		StackPane.setAlignment(btnLeft, Pos.CENTER_LEFT);  
		btnLeft.setTranslateX(50);  
		
		Button btnRight = new Button();
        ImageView btnRightImg = new ImageView(rightImg);
        btnRight.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); 
        btnRight.setGraphic(btnRightImg);
		StackPane.setAlignment(btnRight, Pos.CENTER_RIGHT);  
		btnRight.setTranslateX(-50);  
		
		Button btnReady = new Button("READY");
		btnReady.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-font-size: 24px; -fx-font-weight: bold;");
		StackPane.setAlignment(btnReady, Pos.CENTER);  		

		javafx.scene.control.Label p1ReadyLabel = new javafx.scene.control.Label("P1: Not Ready");
		p1ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: red;");
		StackPane.setAlignment(p1ReadyLabel, Pos.CENTER_LEFT);
		p1ReadyLabel.setTranslateX(p1SelectionX + 50); p1ReadyLabel.setTranslateY(150);

		javafx.scene.control.Label p2ReadyLabel = new javafx.scene.control.Label("P2: Not Ready");
		p2ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: red;");
		StackPane.setAlignment(p2ReadyLabel, Pos.CENTER_LEFT);
		p2ReadyLabel.setTranslateX(p2SelectionX + 50); p2ReadyLabel.setTranslateY(150);
		
		javafx.scene.control.Label p3ReadyLabel = new javafx.scene.control.Label("P3: Not Ready");
		p3ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: red;");
		StackPane.setAlignment(p3ReadyLabel, Pos.CENTER_LEFT);
		p3ReadyLabel.setTranslateX(p3SelectionX + 50); p3ReadyLabel.setTranslateY(150);
		
		javafx.scene.control.Label p4ReadyLabel = new javafx.scene.control.Label("P4: Not Ready");
		p4ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: red;");
		StackPane.setAlignment(p4ReadyLabel, Pos.CENTER_LEFT);
		p4ReadyLabel.setTranslateX(p4SelectionX + 50); p4ReadyLabel.setTranslateY(150);

		if (game.NetworkManager.isMultiplayer && !game.NetworkManager.isHost) {
			btnLeft.setDisable(true);
			btnRight.setDisable(true);
		}

		Menu.animateBtn(btnLeft); Menu.animateBtn(btnRight); Menu.animateBtn(btnReady);

		btnLeft.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				cycleBGLeft();
				if (game.NetworkManager.isMultiplayer && game.NetworkManager.isHost) {
					game.NetworkManager.sendArenaUpdate(background);
				}
			}
		});
		btnRight.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				cycleBGRight();
				if (game.NetworkManager.isMultiplayer && game.NetworkManager.isHost) {
					game.NetworkManager.sendArenaUpdate(background);
				}
			}
		});
		btnReady.setOnAction(new EventHandler<ActionEvent>() { 
			public void handle(ActionEvent e) {
				btnReady.setDisable(true);
				if (game.NetworkManager.isMultiplayer) {
				    // Everyone marks themselves ready
					game.NetworkManager.sendClientReady(); 
					
					// Update local label
					if(game.NetworkManager.localPlayerId == 1) { p1ReadyToStart = true; p1ReadyLabel.setText("P1: READY"); p1ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;"); }
					if(game.NetworkManager.localPlayerId == 2) { p2ReadyToStart = true; p2ReadyLabel.setText("P2: READY"); p2ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;"); }
					if(game.NetworkManager.localPlayerId == 3) { p3ReadyToStart = true; p3ReadyLabel.setText("P3: READY"); p3ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;"); }
					if(game.NetworkManager.localPlayerId == 4) { p4ReadyToStart = true; p4ReadyLabel.setText("P4: READY"); p4ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;"); }
					
					if (game.NetworkManager.isHost) checkStartGame();
				} else {
					p1ReadyToStart = true; p2ReadyToStart = true; p3ReadyToStart = true; p4ReadyToStart = true;
					p1ReadyLabel.setText("P1: READY"); p1ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;");
					p2ReadyLabel.setText("P2: READY"); p2ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;");
					p3ReadyLabel.setText("P3: READY"); p3ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;");
					p4ReadyLabel.setText("P4: READY"); p4ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;");
					checkStartGame();
				}
			}
		});

		game.NetworkManager.onArenaUpdate = (arenaName) -> {
			this.background = arenaName;
			switch (arenaName) {
				case "mountain": this.bgImg = mountain; break;
				case "cityDirty": this.bgImg = cityDirty; break;
				case "desert": this.bgImg = desert; break;
				case "cityClean": this.bgImg = cityClean; break;
				case "jungle": this.bgImg = jungle; break;
			}
		};

		game.NetworkManager.onClientReady = (rId) -> {
		    if (rId == 2) { p2ReadyToStart = true; p2ReadyLabel.setText("P2: READY"); p2ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;"); }
		    if (rId == 3) { p3ReadyToStart = true; p3ReadyLabel.setText("P3: READY"); p3ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;"); }
		    if (rId == 4) { p4ReadyToStart = true; p4ReadyLabel.setText("P4: READY"); p4ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;"); }
		    if (rId == 1) { p1ReadyToStart = true; p1ReadyLabel.setText("P1: READY"); p1ReadyLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;"); }
  			if(game.NetworkManager.isHost) checkStartGame();
  		};

		game.NetworkManager.onStartGame = () -> {
			Game gameObj = new Game(stage, p1Character, p2Character, p3Character, p4Character, background, mediaPlayer);
			stage.setScene(gameObj.getScene());
		};

		this.root.getChildren().addAll(btnLeft, btnRight, btnReady, p1ReadyLabel, p2ReadyLabel, p3ReadyLabel, p4ReadyLabel);
	}

	private void checkStartGame() {
		if (p1ReadyToStart && p2ReadyToStart && p3ReadyToStart && p4ReadyToStart) {
			if (game.NetworkManager.isMultiplayer && game.NetworkManager.isHost) {
				game.NetworkManager.sendStartGame();
			}
			Game gameObj = new Game(stage, p1Character, p2Character, p3Character, p4Character, background, mediaPlayer);
			stage.setScene(gameObj.getScene());
		}
	}

	private SpriteSheet getCurrentSheet(int p, String character) {
	    boolean hasSel = false;
	    if(p==1) hasSel = p1HasSelected;
	    if(p==2) hasSel = p2HasSelected;
	    if(p==3) hasSel = p3HasSelected;
	    if(p==4) hasSel = p4HasSelected;
	    
		if (!hasSel) {
			switch (character) {
			case "boxer": return p==1?boxerIdleP1 : p==2?boxerIdleP2 : p==3?boxerIdleP3 : boxerIdleP4;
			case "knight": return p==1?knightIdleP1 : p==2?knightIdleP2 : p==3?knightIdleP3 : knightIdleP4;
			case "ninja": return p==1?ninjaIdleP1 : p==2?ninjaIdleP2 : p==3?ninjaIdleP3 : ninjaIdleP4;
			default: return p==1?boxerIdleP1 : p==2?boxerIdleP2 : p==3?boxerIdleP3 : boxerIdleP4;
			}
		} else {
			switch (character) {
			case "boxer": return p==1?boxerSelectedP1 : p==2?boxerSelectedP2 : p==3?boxerSelectedP3 : boxerSelectedP4;
			case "knight": return p==1?knightSelectedP1 : p==2?knightSelectedP2 : p==3?knightSelectedP3 : knightSelectedP4;
			default: return p==1?boxerIdleP1 : p==2?boxerIdleP2 : p==3?boxerIdleP3 : boxerIdleP4;
			}
		}
	}

	@Override
	public void handle(long now) {
		if (p1HasSelected && p2HasSelected && p3HasSelected && p4HasSelected) {
			havePlayersSelected = true;
			if (!doneWithCharSelect) {
	            background = "mountain";
	            bgImg = mountain;
	            doneWithCharSelect = true;
	        }
		}
		
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			this.update();
			this.render();
			lastFrameTime = now;
		}
	}

	public void setStage() {
		stage.setScene(this.scene);
		stage.show();
	}

	public Scene getScene() {
		return scene;
	}
}