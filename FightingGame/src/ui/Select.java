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
	private long lastUpdateTime = 0;
	private long lastUpdateTimep2 = 0;
	private long lastFrameTime = 0;
	private static final long FRAME_DURATION = 1000 / 24;

	private Image charSelectBgImg = new Image(getClass().getResource("/resources/images/background/selection/charSelectBg.png").toExternalForm());
	private Image localCharSelectBgImg = new Image(getClass().getResource("/resources/images/background/selection/localCharSelectBg.png").toExternalForm());
	private Image mountain = new Image(getClass().getResource("/resources/images/background/selection/mountainBgSelection.png").toExternalForm()); 
	private Image jungle = new Image(getClass().getResource("/resources/images/background/selection/jungleBgSelection.png").toExternalForm()); 
	private Image desert = new Image(getClass().getResource("/resources/images/background/selection/desertBgSelection.png").toExternalForm()); 
	private Image cityDirty = new Image(getClass().getResource("/resources/images/background/selection/cityBgSelection.png").toExternalForm()); 
	private Image cityClean = new Image(getClass().getResource("/resources/images/background/selection/cityCleanBgSelection.png").toExternalForm()); 
	private Image bgImg = charSelectBgImg;	
	
	// spawn positions (1280 total width)
	private int p1SelectionX = game.NetworkManager.isMultiplayer ? 350 : 150;
	private int p2SelectionX = game.NetworkManager.isMultiplayer ? 720 : 750;
	private int selectionY = 300;
	private String p1Character = "blueBoxer"; 
	private String p2Character = "greenBoxer"; 
	private boolean p1HasSelected = false;
	private boolean p2HasSelected = false;
	private static final java.util.List<String> CHARACTERS = java.util.List.of(
		"blueBoxer", "greenBoxer", "pinkBoxer", "redBoxer"
	);
	
	private final int SPRITESHEET_TOTAL_FRAMES = 14;
	
	// sprite sheets
	private SpriteSheet blueBoxerIdleP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/BlueBoxerIdle.png", 14, 384, 384);
	private SpriteSheet greenBoxerIdleP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/GreenBoxerIdle.png", 14, 384, 384);
	private SpriteSheet pinkBoxerIdleP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/PinkBoxerIdle.png", 14, 384, 384);
	private SpriteSheet redBoxerIdleP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/RedBoxerIdle.png", 14, 384, 384);
	
	private SpriteSheet blueBoxerIdleP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/BlueBoxerIdle.png", 14, 384, 384);
	private SpriteSheet greenBoxerIdleP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/GreenBoxerIdle.png", 14, 384, 384);
	private SpriteSheet pinkBoxerIdleP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/PinkBoxerIdle.png", 14, 384, 384);
	private SpriteSheet redBoxerIdleP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/RedBoxerIdle.png", 14, 384, 384);
	
	private SpriteSheet blueBoxerSelectedP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/BlueBoxerWin.png", 12, 384, 384);
	private SpriteSheet greenBoxerSelectedP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/GreenBoxerWin.png", 12, 384, 384);
	private SpriteSheet pinkBoxerSelectedP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/PinkBoxerWin.png", 12, 384, 384);
	private SpriteSheet redBoxerSelectedP1 = new SpriteSheet(p1SelectionX, selectionY,"/resources/images/spritesheets/RedBoxerWin.png", 12, 384, 384);
	
	
	private SpriteSheet blueBoxerSelectedP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/BlueBoxerWin.png", 12, 384, 384);
	private SpriteSheet greenBoxerSelectedP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/GreenBoxerWin.png", 12, 384, 384);
	private SpriteSheet pinkBoxerSelectedP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/PinkBoxerWin.png", 12, 384, 384);
	private SpriteSheet redBoxerSelectedP2 = new SpriteSheet(p2SelectionX, selectionY,"/resources/images/spritesheets/RedBoxerWin.png", 12, 384, 384);

	// font
	public final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 30);
	public final Font pixelFont20 = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 20);
	
	// images
	private Image leftImg = new Image(getClass().getResource("/resources/images/ui/buttons/backBtn.png").toExternalForm());
	private Image rightImg = new Image(getClass().getResource("/resources/images/ui/buttons/rightBtn.png").toExternalForm());
	private Image startImg = new Image(getClass().getResource("/resources/images/ui/buttons/startBtn.png").toExternalForm());
	private Image readyImg = new Image(getClass().getResource("/resources/images/ui/buttons/readyBtn.png").toExternalForm());

	private boolean havePlayersSelected = false;
	private boolean doneWithCharSelect = false;
	private boolean isBgButtonAdded = false;
	private String background = "mountain"; 
	
	private boolean p1ReadyToStart = false;
	private boolean p2ReadyToStart = false;
	
	private Media music;
	private MediaPlayer mediaPlayer;
	private final String gamePlaySong = "/resources/audio/jojo2.mp3";
	private javafx.scene.control.TextField chatInputRef;
	
	public Select(Stage stage) {
		this.stage = stage;
		this.root = new StackPane();
		this.scene = new Scene(root);
		this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		this.gc = this.canvas.getGraphicsContext2D();
		this.bgImg = game.NetworkManager.isMultiplayer ? charSelectBgImg : localCharSelectBgImg;

		game.MultiplayerInputManager inputManager = null;
		if (game.NetworkManager.isMultiplayer) {
			inputManager = new game.MultiplayerInputManager(game.NetworkManager.localPlayerId);
		}
		final game.MultiplayerInputManager finalInputManager = inputManager;

		scene.setOnKeyPressed(e -> {
			if (this.chatInputRef != null && this.chatInputRef.isFocused()) 
				{ 
					return;
				}
			KeyCode code = e.getCode();
			if (game.NetworkManager.isMultiplayer && !game.NetworkManager.isInjecting) {
				KeyCode translated = finalInputManager.translateLocalKey(code);
				if (translated == null) {
					return; // ignore inputs not belonging to the local player
				}
				code = translated;
				game.NetworkManager.sendKeyEvent(true, code);
			}
			handleKeyPress(code);
		});
		this.root.getChildren().add(this.canvas);
		
		// chat box only for multiplayer
		if (game.NetworkManager.isMultiplayer) {
			// create box for the chat
		    javafx.scene.layout.VBox chatBox = new javafx.scene.layout.VBox(5);
		    chatBox.setMaxSize(300, 200);
		    StackPane.setAlignment(chatBox, Pos.BOTTOM_LEFT);
		    chatBox.setTranslateX(20);
		    chatBox.setTranslateY(-20);
		    
		    // chat history design
		    javafx.scene.control.TextArea chatHistory = new javafx.scene.control.TextArea();
		    chatHistory.setEditable(false);
		    chatHistory.setWrapText(true);
		    chatHistory.setPrefHeight(160);
		    chatHistory.setStyle("-fx-control-inner-background: #000000AA; -fx-text-fill: white; -fx-font-family: monospace;");
		    
		    
		    // player can input for chat
		    javafx.scene.control.TextField chatInput = new javafx.scene.control.TextField();
		    chatInput.setPromptText("Type here to chat...");
		    chatInput.setStyle("-fx-background-color: #222222; -fx-text-fill: white;");
		    
		    // add the children of chatBox and add chatBox to root
		    chatBox.getChildren().addAll(chatHistory, chatInput);
		    this.root.getChildren().add(chatBox);
		    
		    this.chatInputRef = chatInput;
		    
		    chatInput.setOnAction(e -> {
		        String msg = chatInput.getText().trim();
		        if (!msg.isEmpty()) {
		            String prefix = game.NetworkManager.isHost ? "P1: " : "P2: ";
		            game.NetworkManager.sendChatMessage(prefix + msg);
		            chatHistory.appendText(prefix + msg + "\n");
		            chatInput.clear();
		        }
		    });
		    
		    game.NetworkManager.onChatMessage = (msg) -> {
		        chatHistory.appendText(msg + "\n");
		    };
		}
		
		this.root.setFocusTraversable(true);
		this.root.setOnMouseClicked(e -> {
		    this.root.requestFocus();
		});
		
		this.setStage();
		this.root.requestFocus(); // force focus away from the textfield
		this.start();
		playMusic(gamePlaySong);
	}
	
	private void playMusic(String chooseMusic) {
		this.music = new Media(getClass().getResource(chooseMusic).toExternalForm());
		this.mediaPlayer = new MediaPlayer(music);
    	mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
    	Menu.mediaPlayer.play();   
    }
	
	private void handleKeyPress(KeyCode key) {
		if (!havePlayersSelected) {			
			// player 1
			if (key == KeyCode.A && !p1HasSelected) { 
				cycleCharacterLeft(1); 
			} 
			else if (key == KeyCode.D && !p1HasSelected) { 
				cycleCharacterRight(1); 
			} 
			else if (key == KeyCode.F && !p1HasSelected) {
				p1HasSelected = true; frameIndex = 0;
				if (!p2HasSelected && p2Character.equals(p1Character)) {
					p2Character = getNextAvailable(p2Character, p1Character, 1);
					frameIndexp2 = 0;
				}
			}

			// player 2
			if (key == KeyCode.LEFT && !p2HasSelected) {
				cycleCharacterLeft(2);
			}
			else if (key == KeyCode.RIGHT && !p2HasSelected) {
				cycleCharacterRight(2);
			}
			else if (key == KeyCode.NUMPAD1 && !p2HasSelected) {
				p2HasSelected = true; frameIndexp2 = 0;
				if (!p1HasSelected && p1Character.equals(p2Character)) {
					p1Character = getNextAvailable(p1Character, p2Character, 1);
					frameIndex = 0;
				}
			}
		} 
	}
	
	private String getNextAvailable(String current, String locked, int direction) {
		int idx = CHARACTERS.indexOf(current);
		for (int i = 1; i < CHARACTERS.size(); i++) {
			int next = Math.floorMod(idx + direction * i, CHARACTERS.size());
			if (!CHARACTERS.get(next).equals(locked)) return CHARACTERS.get(next);
		}
		return current;
	}

	private void cycleCharacterLeft(int playerNum) {
		if (playerNum == 1 && !p1HasSelected) {
			String locked = p2HasSelected ? p2Character : null;
			p1Character = (locked != null)
				? getNextAvailable(p1Character, locked, -1)
				: CHARACTERS.get(Math.floorMod(CHARACTERS.indexOf(p1Character) - 1, CHARACTERS.size()));
			frameIndex = 0;
		} else if (playerNum == 2 && !p2HasSelected) {
			String locked = p1HasSelected ? p1Character : null;
			p2Character = (locked != null)
				? getNextAvailable(p2Character, locked, -1)
				: CHARACTERS.get(Math.floorMod(CHARACTERS.indexOf(p2Character) - 1, CHARACTERS.size()));
			frameIndexp2 = 0;
		}
	}

	private void cycleCharacterRight(int playerNum) {
		if (playerNum == 1 && !p1HasSelected) {
			String locked = p2HasSelected ? p2Character : null;
			p1Character = (locked != null)
				? getNextAvailable(p1Character, locked, 1)
				: CHARACTERS.get((CHARACTERS.indexOf(p1Character) + 1) % CHARACTERS.size());
			frameIndex = 0;
		} else if (playerNum == 2 && !p2HasSelected) {
			String locked = p1HasSelected ? p1Character : null;
			p2Character = (locked != null)
				? getNextAvailable(p2Character, locked, 1)
				: CHARACTERS.get((CHARACTERS.indexOf(p2Character) + 1) % CHARACTERS.size());
			frameIndexp2 = 0;
		}
	}
	
	private void cycleBGLeft() {
		switch (background) {
		case "mountain": background = "cityDirty"; bgImg = cityDirty; break;
		case "cityDirty": background = "desert"; bgImg = desert; break;
		case "desert": background = "jungle"; bgImg = jungle; break;
		case "jungle": background = "mountain"; bgImg = mountain; break;
		}
	}
	
	private void cycleBGRight() {
		switch (background) {
		case "mountain": background = "jungle"; bgImg = jungle; break;
		case "cityDirty": background = "mountain"; bgImg = mountain; break;
		case "desert": background = "cityDirty"; bgImg = cityDirty; break;
		case "jungle": background = "desert"; bgImg = desert; break;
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
	}

	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(bgImg, 0, 0);

		gc.setFont(pixelFont);
		gc.setFill(javafx.scene.paint.Color.WHITE); 

		SpriteSheet p1Sheet = getCurrentSheet(1, p1Character);
		SpriteSheet p2Sheet = getCurrentSheet(2, p2Character);
		
		gc.drawImage(p1Sheet.getImage(), frameIndex * p1Sheet.getFrameWidth(), 0, p1Sheet.getFrameWidth(), p1Sheet.getFrameHeight(), p1SelectionX, selectionY, p1Sheet.getFrameWidth(), p1Sheet.getFrameHeight());
		gc.drawImage(p2Sheet.getImage(), frameIndexp2 * p2Sheet.getFrameWidth(), 0, p2Sheet.getFrameWidth(), p2Sheet.getFrameHeight(), p2SelectionX, selectionY, p2Sheet.getFrameWidth(), p2Sheet.getFrameHeight());
		
	    
	    if (p1HasSelected && p2HasSelected && !isBgButtonAdded) {
	        havePlayersSelected = true;
	        addBgBtns();
	        isBgButtonAdded = true;
	    }
	}
	
	private void addBgBtns() {
		// left button
        Button btnLeft = new Button();
        ImageView btnLeftImg = new ImageView(leftImg);
        btnLeft.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); 
        btnLeft.setGraphic(btnLeftImg);
		StackPane.setAlignment(btnLeft, Pos.CENTER_LEFT);  
		btnLeft.setTranslateX(50);  
		
		// right button
		Button btnRight = new Button();
        ImageView btnRightImg = new ImageView(rightImg);
        btnRight.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); 
        btnRight.setGraphic(btnRightImg);
		StackPane.setAlignment(btnRight, Pos.CENTER_RIGHT);  
		btnRight.setTranslateX(-50);  
		
		// ready button
		Button btnReady = new Button();
		ImageView btnReadyImg = new ImageView(readyImg);
		btnReady.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
		btnReady.setGraphic(btnReadyImg);
		if (game.NetworkManager.isMultiplayer) {
			StackPane.setAlignment(btnReady, Pos.BOTTOM_CENTER);
			btnReady.setTranslateY(-50);
		} else {
			StackPane.setAlignment(btnReady, Pos.CENTER);
		}

		// default p1, not yet ready
		javafx.scene.control.Label p1ReadyLabel = new javafx.scene.control.Label("P1: Not Ready");
		p1ReadyLabel.setFont(pixelFont20);
		p1ReadyLabel.setStyle("-fx-text-fill: red;");
		StackPane.setAlignment(p1ReadyLabel, Pos.CENTER_LEFT);
		p1ReadyLabel.setTranslateX(p1SelectionX + 110);
		p1ReadyLabel.setTranslateY(selectionY + 50 - Menu.WINDOW_HEIGHT / 2);

		// default p2, not yet ready
		javafx.scene.control.Label p2ReadyLabel = new javafx.scene.control.Label("P2: Not Ready");
		p2ReadyLabel.setFont(pixelFont20);
		p2ReadyLabel.setStyle("-fx-text-fill: red;");
		StackPane.setAlignment(p2ReadyLabel, Pos.CENTER_LEFT);
		p2ReadyLabel.setTranslateX(p2SelectionX + 110);
		p2ReadyLabel.setTranslateY(selectionY + 50 - Menu.WINDOW_HEIGHT / 2);

		// only host can ready
		if (game.NetworkManager.isMultiplayer && !game.NetworkManager.isHost) {
			btnLeft.setDisable(true);
			btnRight.setDisable(true);
		}

		Menu.animateBtn(btnLeft); Menu.animateBtn(btnRight); Menu.animateBtn(btnReady);

		// only host can change bg (left and right)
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
		
		// players ready action
		btnReady.setOnAction(new EventHandler<ActionEvent>() { 
			public void handle(ActionEvent e) {
				btnReady.setDisable(true);
				if (game.NetworkManager.isMultiplayer) {
				    // everyone marks themselves ready
					game.NetworkManager.sendClientReady(); 
					
					// update local label
					if(game.NetworkManager.localPlayerId == 1) { p1ReadyToStart = true; p1ReadyLabel.setText("P1: READY"); p1ReadyLabel.setStyle("-fx-text-fill: #4CAF50;"); }
					if(game.NetworkManager.localPlayerId == 2) { p2ReadyToStart = true; p2ReadyLabel.setText("P2: READY"); p2ReadyLabel.setStyle("-fx-text-fill: #4CAF50;"); }
					
					if (game.NetworkManager.isHost) checkStartGame();
				} else {
					p1ReadyToStart = true; p2ReadyToStart = true;
					p1ReadyLabel.setText("P1: READY"); p1ReadyLabel.setStyle("-fx-text-fill: #4CAF50;");
					p2ReadyLabel.setText("P2: READY"); p2ReadyLabel.setStyle("-fx-text-fill: #4CAF50;");
					checkStartGame();
				}
			}
		});

		// update arena in the network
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

		// client side ready
		game.NetworkManager.onClientReady = (rId) -> {
		    if (rId == 2) { p2ReadyToStart = true; p2ReadyLabel.setText("P2: READY"); p2ReadyLabel.setStyle("-fx-text-fill: #4CAF50;"); }
		    if (rId == 1) { p1ReadyToStart = true; p1ReadyLabel.setText("P1: READY"); p1ReadyLabel.setStyle("-fx-text-fill: #4CAF50;"); }
  			if(game.NetworkManager.isHost) checkStartGame();
  		};

  		// start game
		game.NetworkManager.onStartGame = () -> {
			Game gameObj = new Game(stage, p1Character, p2Character, background, mediaPlayer);
			stage.setScene(gameObj.getScene());
		};

		if (game.NetworkManager.isMultiplayer) {
			javafx.scene.control.Label hostOnlyLabel = new javafx.scene.control.Label("Only the host can choose the battleground");
			hostOnlyLabel.setFont(pixelFont20);
			hostOnlyLabel.setStyle("-fx-text-fill: white;");
			StackPane.setAlignment(hostOnlyLabel, Pos.CENTER);
			hostOnlyLabel.setTranslateY(-150);
			this.root.getChildren().add(hostOnlyLabel);
		}

		this.root.getChildren().addAll(btnLeft, btnRight, btnReady, p1ReadyLabel, p2ReadyLabel);
	}

	private void checkStartGame() {
		if (p1ReadyToStart && p2ReadyToStart) {
			if (game.NetworkManager.isMultiplayer && game.NetworkManager.isHost) {
				game.NetworkManager.sendStartGame();
			}
			Game gameObj = new Game(stage, p1Character, p2Character, background, mediaPlayer);
			stage.setScene(gameObj.getScene());
		}
	}

	private SpriteSheet getCurrentSheet(int p, String character) {
	    boolean hasSel = false;
	    if(p==1) hasSel = p1HasSelected;
	    if(p==2) hasSel = p2HasSelected;
	    
		if (!hasSel) {
			switch (character) {
			case "blueBoxer": return p==1?blueBoxerIdleP1 : blueBoxerIdleP2;
			case "greenBoxer": return p==1?greenBoxerIdleP1 : greenBoxerIdleP2;
			case "pinkBoxer": return p==1?pinkBoxerIdleP1 : pinkBoxerIdleP2;
			case "redBoxer": return p==1?redBoxerIdleP1 : redBoxerIdleP2;
			default: return p==1?blueBoxerIdleP1 : greenBoxerIdleP2;
			}
		} else {
			switch (character) {
			case "blueBoxer": return p==1?blueBoxerSelectedP1 : blueBoxerSelectedP2;
			case "greenBoxer": return p==1?greenBoxerSelectedP1 : greenBoxerSelectedP2;
			case "pinkBoxer": return p==1?pinkBoxerSelectedP1 : pinkBoxerSelectedP2;
			case "redBoxer": return p==1?redBoxerSelectedP1 : redBoxerSelectedP2;
			default: return p==1?blueBoxerSelectedP1 : greenBoxerSelectedP2;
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