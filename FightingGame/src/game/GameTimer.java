package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import ui.GameOver;
import ui.Menu;
import utils.KeyBinds;
import utils.SpriteSheet;

public class GameTimer extends AnimationTimer{
	
	private GraphicsContext gc;
	private Stage stage;
	private Scene scene;
	
	public static Set<KeyCode> activeKeys = Collections.synchronizedSet(new HashSet<>());
	
	private static final long FRAME_DURATION = 1000 / 24;
    
	public static int set_spd = 15;
	public static int player_move_spd = set_spd;
	
	public static int set_dash_dist = 150;
	public static int dash_dist = set_dash_dist;
	

    private long lastFrameTime = 0;
	
	private Player playerOne;
	private Player playerTwo;
	private Thread playerOneThread;
	private Thread playerTwoThread;
	
	private Player winner;
	
	public final static int P1_START_X = 100;
	public final static int P1_START_Y = 300;
	public final static int P2_START_X = 820;
	public final static int P2_START_Y = 300;

	
	private Image backgroundImage;
	private Image jungle = new Image(getClass().getResource("/resources/images/background/game/jungle.png").toExternalForm());
	private Image desert = new Image(getClass().getResource("/resources/images/background/game/desert.png").toExternalForm());
	private Image mountain = new Image(getClass().getResource("/resources/images/background/game/mountain.png").toExternalForm());
	private Image cityClean = new Image(getClass().getResource("/resources/images/background/game/cityClean.png").toExternalForm());
	private Image cityDirty = new Image(getClass().getResource("/resources/images/background/game/cityDirty.png").toExternalForm());
	private final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 70); // font
	
	
	private boolean isKeyReleasedP1 = true;
	private boolean isKeyReleasedP2 = true;
	
	private boolean disableKeys = false;

	// this is used for checking the current rounds
	public static volatile int curRound = 0; 	
	
	private static final long DOUBLE_TAP_THRESHOLD = 300; // Time in milliseconds
	private static final long DASH_COOLDOWN = 300;  
	private long lastKeyPressTimeP1 = 0;
	private long lastKeyPressTimeP2 = 0;
	private long lastLeftDashTimeP1 = 0;
	private long lastRightDashTimeP1 = 0;
	private long lastLeftDashTimeP2 = 0;
	private long lastRightDashTimeP2 = 0;
    
    private KeyCode prevCodeP1 = null;
    private KeyCode prevCodeP2 = null;
	
    ArrayList<KeyCode> KeyBindsP1 = new ArrayList<>(List.of(KeyCode.D, KeyCode.A, KeyCode.F, KeyCode.G, KeyCode.H));
    ArrayList<KeyCode> KeyBindsP2 = new ArrayList<>(List.of(KeyCode.RIGHT, KeyCode.LEFT, KeyCode.NUMPAD1, KeyCode.NUMPAD2, KeyCode.NUMPAD3));
	
    private long startTime;

	final int P1_HP_X  = -200;
	final int P2_HP_X  = 600;
	final int HP_Y = -104;
	final Image round0 = new Image(Player.class.getResource("/resources/images/gameui/round0.png").toExternalForm(), 768, 384, false ,false);
	final Image round1 = new Image(Player.class.getResource("/resources/images/gameui/round1.png").toExternalForm(), 768, 384, false ,false);
	final Image round2 = new Image(Player.class.getResource("/resources/images/gameui/round2.png").toExternalForm(), 768, 384, false ,false);
	final SpriteSheet healthBarP1 = new SpriteSheet(P1_HP_X, HP_Y,"/resources/images/gameui/healthBar.png", 12, 576, 288);
	final SpriteSheet healthBarP2 = new SpriteSheet(P2_HP_X, HP_Y,"/resources/images/gameui/healthBar.png", 12, 576, 288);
    
    private String bg;
	private boolean startGame;
	private MediaPlayer mediaPlayer;

	// CONSTRUCTOR
	public GameTimer(GraphicsContext gc, Scene scene, Stage stage, String p1, 
			String p2, String bg, boolean startGame, MediaPlayer mediaPlayer) {
		this.mediaPlayer = mediaPlayer;
		this.gc = gc;
    	this.stage = stage;
    	this.scene = scene;
    	this.bg = bg;
    	setBg(bg);
    	
    	this.startGame = startGame;
    	
    	this.playerOne = new Player(P1_START_X, P1_START_Y, p1, 1); // 1 for player 1
    	this.playerTwo = new Player(P2_START_X, P2_START_Y, p2, 2); // 2 for player 2
    
    	
    	this.playerOneThread = new Thread(playerOne);
        this.playerTwoThread = new Thread(playerTwo);
        
        this.startTime = System.nanoTime(); 
        
        this.handleKeyPressEvent();
	}
	
	// START PLAYER THREADS
	public void startPlayerThreads() {
		playerOneThread.start();
        playerTwoThread.start();
	}
	
	// SET BACKGROUND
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
	
	// LISTENS AND HANDLES THE KEY PRESS EVENTS
	private void handleKeyPressEvent() {
		// on keyboard press, add it to activeKeys
		this.scene.setOnKeyPressed(new EventHandler<KeyEvent>(){
			public void handle(KeyEvent e){
            	KeyCode code = e.getCode();
				if (NetworkManager.isMultiplayer && !NetworkManager.isInjecting) {
					if (NetworkManager.isHost && utils.KeyBinds.P2_KEYS.contains(code)) return;
					if (!NetworkManager.isHost && utils.KeyBinds.P1_KEYS.contains(code)) return;
					NetworkManager.sendKeyEvent(true, code);
				}
            	
            	// for the dash
            	if(code == KeyBinds.P1_MOVE_RIGHT || code == KeyBinds.P1_MOVE_LEFT || 
            			code == KeyBinds.P2_MOVE_LEFT || code == KeyBinds.P2_MOVE_RIGHT) {
            		doubleTapDash(code);
            	}

            	if(KeyBindsP1.contains(code)) {
            		prevCodeP1 = code;
            	}
            	else {
            		prevCodeP2 = code;
            	}
            	activeKeys.add(code);
			}
		}
	);
		// on keyboard release, remove it from active keys
		this.scene.setOnKeyReleased(new EventHandler<KeyEvent>(){
			public void handle(KeyEvent e){
				KeyCode code = e.getCode();
				if (NetworkManager.isMultiplayer && !NetworkManager.isInjecting) {
					if (NetworkManager.isHost && utils.KeyBinds.P2_KEYS.contains(code)) return;
					if (!NetworkManager.isHost && utils.KeyBinds.P1_KEYS.contains(code)) return;
					NetworkManager.sendKeyEvent(false, code);
				}
				activeKeys.remove(code);
				
            	if(KeyBindsP1.contains(code)) {
            		isKeyReleasedP1 = true;
            	}
            	else {
            		isKeyReleasedP2 = true;
            	}
				
				
			}
		});
    }
	
	// HITBOX FOR DEMONSTRATION PURPOSES ONLY
	private void showHitBox() {
		gc.setLineWidth(5);
		gc.setStroke(Color.RED);
		
		// PLAYER ONE---------------
		if(playerOne.getCharacter() == "knight") {
			if(!playerOne.getIsBasic() && !playerOne.getIsHeavy()) {
				gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 136, 240); // player model
			}
			
			// BASIC ATTACK
			if(playerOne.getFrameIndex() >=7 && playerOne.getFrameIndex() <= 12 && playerOne.getIsBasic()) {
				if((playerOne.getFrameIndex() == 7 || playerOne.getFrameIndex() == 8 || 
						playerOne.getFrameIndex() == 9) && (playerOne.getIsBasic())) {
					gc.strokeRect(playerOne.getX()+232, playerOne.getY()+192, 200, 40); // attack hit box
				}
				gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 200, 240); // player model
			}
			if(playerOne.getFrameIndex() <= 6 || (playerOne.getFrameIndex() >= 13 &&
					playerOne.getFrameIndex() <= 16) && (playerOne.getIsBasic())) {
				gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 136, 240); // player model
			}
			
			// HEAVY ATTACK
			if(playerOne.getFrameIndex() >= 10 && playerOne.getFrameIndex() <= 15 && playerOne.getIsHeavy()) {
				if(playerOne.getFrameIndex() <= 12) {
					gc.strokeRect(playerOne.getX()+104, playerOne.getY()+192, 416, 40); // attack hit box
				}
				gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 240, 240); // player model
			}
			if(playerOne.getFrameIndex() >= 16 && playerOne.getFrameIndex() <= 19 && playerOne.getIsHeavy()) {
				gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 168, 240); // player model
			}
			
			
		}
		else { // boxer
			if(!playerOne.getIsBasic() && !playerOne.getIsHeavy()) {
				gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 136, 240); // player model
			}

			// BASIC ATTACK
			if((playerOne.getFrameIndex() == 4 || playerOne.getFrameIndex() == 5 || 
					playerOne.getFrameIndex() == 6) && (playerOne.getIsBasic())) {
				gc.strokeRect(playerOne.getX()+240, playerOne.getY()+160, 104, 40); // attack hit box
				gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 136, 240); // player model
			}
			
			// model box
			// HEAVY ATTACK
			if(playerOne.getIsHeavy() && (playerOne.getFrameIndex()<= 6) || playerOne.getFrameIndex() >= 16) {
				gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 136, 240); // player model
			}
			else if(playerOne.getIsHeavy() && (playerOne.getFrameIndex()>= 7 && playerOne.getFrameIndex() <= 9)) {
				gc.strokeRect(playerOne.getX()+208, playerOne.getY()+80, 176, 240); // player model
				gc.strokeRect(playerOne.getX()+208, playerOne.getY()+184, 232, 40); // attack hit box
				
			}
			else if (playerOne.getIsHeavy() && (playerOne.getFrameIndex()>= 10 && playerOne.getFrameIndex() <= 15)) {
				gc.strokeRect(playerOne.getX()+208, playerOne.getY()+80, 88, 240); // player model
			}
		}
		
		// ------------------
		
		// PLAYER TWO---------
		// knight
		if(playerTwo.getCharacter() == "knight") {
			if(!playerTwo.getIsBasic() && !playerTwo.getIsHeavy()) {
				gc.strokeRect(playerTwo.getX()+144, playerTwo.getY()+80, 136, 240); // player model
			}
			
			// BASIC ATTACK
			if(playerTwo.getFrameIndex() >=7 && playerTwo.getFrameIndex() <= 12 && playerTwo.getIsBasic()) {
				if((playerTwo.getFrameIndex() == 7 || playerTwo.getFrameIndex() == 8 || 
						playerTwo.getFrameIndex() == 9) && (playerTwo.getIsBasic())) {
					gc.strokeRect(playerTwo.getX()-48, playerTwo.getY()+192, 200, 40); // attack hit box
				}
				gc.strokeRect(playerTwo.getX()+80, playerTwo.getY()+80, 136, 240); // player model
			}
			if(playerTwo.getFrameIndex() <= 6 || (playerTwo.getFrameIndex() >= 13 &&
					playerTwo.getFrameIndex() <= 16) && (playerTwo.getIsBasic())) {
				gc.strokeRect(playerTwo.getX()+144, playerTwo.getY()+80, 136, 240); // player model	
			}
			
			// HEAVY ATTACK			
			if(playerTwo.getFrameIndex() >= 10 && playerTwo.getFrameIndex() <= 15 && playerTwo.getIsHeavy()) {
				if(playerTwo.getFrameIndex() <= 12) {
					gc.strokeRect(playerTwo.getX()-144, playerTwo.getY()+192, 416, 40); // attack hit box
				}
				gc.strokeRect(playerTwo.getX()+32, playerTwo.getY()+80, 240, 240); // player model
			}
			if(playerTwo.getFrameIndex() >= 16 && playerTwo.getFrameIndex() <= 19 && playerTwo.getIsHeavy()) {
				gc.strokeRect(playerTwo.getX()+104, playerTwo.getY()+80, 176, 240); // player model
			}
		}
		else { // boxer
			if(!playerTwo.getIsBasic() && !playerTwo.getIsHeavy()) {
				gc.strokeRect(playerTwo.getX()+144, playerTwo.getY()+80, 136, 240); // player model
			}
			
//			 BASIC ATTACK
			if((playerTwo.getFrameIndex() == 4 || playerTwo.getFrameIndex() == 5 || 
					playerTwo.getFrameIndex() == 6) && (playerTwo.getIsBasic())) {
				gc.strokeRect(playerTwo.getX()+40, playerTwo.getY()+160, 104, 40); // attack hit box
				gc.strokeRect(playerTwo.getX()+144, playerOne.getY()+80, 136, 240); // player model
			}
//			
//			// model box
			// HEAVY ATTACK
			if(playerTwo.getIsHeavy() && playerTwo.getFrameIndex()<= 6 || playerTwo.getFrameIndex() >= 16) {
				gc.strokeRect(playerTwo.getX()+144, playerTwo.getY()+80, 136, 240); // player model
			}
			else if(playerTwo.getIsHeavy() && (playerTwo.getFrameIndex()>= 7 && playerTwo.getFrameIndex() <= 9)) {
				gc.strokeRect(playerTwo.getX(), playerTwo.getY()+80, 184, 240); // player model
				gc.strokeRect(playerTwo.getX()-56, playerTwo.getY()+184, 232, 40); // attack hit box
				
			}
			else if (playerTwo.getIsHeavy() && (playerTwo.getFrameIndex()>= 10 && playerTwo.getFrameIndex() <= 15)) {
				gc.strokeRect(playerTwo.getX()+72, playerTwo.getY()+80, 88, 240); // player model
			}
		}

	}

	// FOR THE DASH
    private void doubleTapDash(KeyCode code) {
        long currentTime = System.currentTimeMillis();

        // Player 1 handling
        if (KeyBindsP1.contains(code)) {
            if (code == KeyCode.D) { // Dash Right
                if (isKeyReleasedP1 && currentTime - lastRightDashTimeP1 >= DASH_COOLDOWN 
                        && code == prevCodeP1 && currentTime - lastKeyPressTimeP1 <= DOUBLE_TAP_THRESHOLD) {
                    // Handle collision with playerTwo
                    if (playerOne.playerHitBox.getMaxX() + dash_dist > playerTwo.playerHitBox.getMinX()) {
                        dash_dist = (int) (playerTwo.playerHitBox.getMinX() - playerOne.playerHitBox.getMaxX()) + 6;
                    }
                    playerOne.dashRight();
                    lastRightDashTimeP1 = currentTime;
                }
            } else if (code == KeyCode.A) { // Dash Left
                if (isKeyReleasedP1 && currentTime - lastLeftDashTimeP1 >= DASH_COOLDOWN 
                        && code == prevCodeP1 && currentTime - lastKeyPressTimeP1 <= DOUBLE_TAP_THRESHOLD) {
                    // Handle collision with screen boundary
                    if (playerOne.playerHitBox.getMinX() - dash_dist < 0) {
                        dash_dist = (int) playerOne.playerHitBox.getMinX();
                    }
                    playerOne.dashLeft();
                    lastLeftDashTimeP1 = currentTime;
                }
            }
            // Reset state after dash
            dash_dist = set_dash_dist;
            player_move_spd = set_spd;
            lastKeyPressTimeP1 = currentTime;
            prevCodeP1 = code;
            isKeyReleasedP1 = false; // Set key as pressed
        }

        // Player 2 handling
        if (KeyBindsP2.contains(code)) {
            if (code == KeyCode.RIGHT) { // Dash Right
                if (isKeyReleasedP2 && currentTime - lastRightDashTimeP2 >= DASH_COOLDOWN 
                        && code == prevCodeP2 && currentTime - lastKeyPressTimeP2 <= DOUBLE_TAP_THRESHOLD) {
                    // Handle collision with screen boundary
                    if (playerTwo.playerHitBox.getMaxX() + dash_dist > Menu.WINDOW_WIDTH) {
                        dash_dist = (int) (Menu.WINDOW_WIDTH - playerTwo.playerHitBox.getMaxX());
                    }
                    playerTwo.dashRight();
                    lastRightDashTimeP2 = currentTime;
                }
            } else if (code == KeyCode.LEFT) { // Dash Left
                if (isKeyReleasedP2 && currentTime - lastLeftDashTimeP2 >= DASH_COOLDOWN 
                        && code == prevCodeP2 && currentTime - lastKeyPressTimeP2 <= DOUBLE_TAP_THRESHOLD) {
                    // Handle collision with playerOne
                    if (playerTwo.playerHitBox.getMinX() - dash_dist < playerOne.playerHitBox.getMaxX()) {
                        dash_dist = (int) (playerTwo.playerHitBox.getMinX() - playerOne.playerHitBox.getMaxX()) + 6;
                    }
                    playerTwo.dashLeft();
                    lastLeftDashTimeP2 = currentTime;
                }
            }
            // Reset state after dash
            dash_dist = set_dash_dist;
            player_move_spd = set_spd;
            lastKeyPressTimeP2 = currentTime;
            prevCodeP2 = code;
            isKeyReleasedP2 = false; // Set key as pressed
        }
    }
  
    // UPDATES IF PLAYER IS WALKING
	private void updateWalk() {
		// playerOne Move sets
		// LEFT AND RIGHT
		if (activeKeys.contains(KeyBinds.P1_MOVE_RIGHT) && !activeKeys.contains(KeyBinds.P1_MOVE_LEFT)) {
			playerOne.moveRight(player_move_spd); // ensures moving right without moving left
	    } 
		else if (activeKeys.contains(KeyBinds.P1_MOVE_LEFT) && !activeKeys.contains(KeyBinds.P1_MOVE_RIGHT)) {
			if(playerOne.playerHitBox.getMinX() < 0 && activeKeys.contains(KeyBinds.P1_MOVE_LEFT)) { // border 
				playerOne.moveLeft(0);
			}else {
				playerOne.moveLeft(player_move_spd); // ensures moving left without moving right
			}
	    } else if (!activeKeys.contains(KeyBinds.P1_BLOCK)) {
	        playerOne.idle(); 
	    } // it means neither or both keys are pressed, so stop moving
		
		// playerTwo
	    // LEFT AND RIGHT
	    if (activeKeys.contains(KeyBinds.P2_MOVE_RIGHT) && !activeKeys.contains(KeyBinds.P2_MOVE_LEFT)) {
	    	if(playerTwo.playerHitBox.getMaxX() > Menu.WINDOW_WIDTH && activeKeys.contains(KeyBinds.P2_MOVE_RIGHT)) { // border
				playerTwo.moveRight(0);
			}
	    	else {
	    		playerTwo.moveRight(player_move_spd); // ensures moving right without moving left
	    	}
	    	
	    } 
	    else if (activeKeys.contains(KeyBinds.P2_MOVE_LEFT) && !activeKeys.contains(KeyBinds.P2_MOVE_RIGHT)) {
	    	playerTwo.moveLeft(player_move_spd); // ensures moving left without moving right
	    } else if (!activeKeys.contains(KeyBinds.P2_BLOCK)) {
	        playerTwo.idle(); 
	    } // it means neither or both keys are pressed, so stop moving
	    

	}
	// UPDATES IF PLAYER IS DOING A BLOCK
	private void updateBlock() {
		System.out.println(activeKeys);
		if(activeKeys.contains(KeyBinds.P1_BLOCK)) {
			System.out.println("block!!");
	    	playerOne.block();
	    }
		if(activeKeys.contains(KeyBinds.P2_BLOCK)) {
			playerTwo.block();
	    }
	}
	
	// UPDATES IF PLAYER IS DOING A BASIC ATTACK
	private void updateBasicAttk() {
		long currentTime = System.nanoTime();
		if(activeKeys.contains(KeyBinds.P1_BASIC) && playerOne.getCanBasic()) {
	    	playerOne.basicAttk();
	    	playerOne.setStartAttackTime(currentTime);
	    	
	    }
		
	    if(activeKeys.contains(KeyBinds.P2_BASIC) && playerTwo.getCanBasic()) {
	    	playerTwo.basicAttk();
	    	playerTwo.setStartAttackTime(currentTime);
	    }
	    
	}
	
	// UPDATES IF PLAYER IS DOING A BASIC ATTACK
	private void updateHeavyAttk() {
		long currentTime = System.nanoTime();
		if(activeKeys.contains(KeyBinds.P1_HEAVY) && playerOne.getCanHeavy()) { // to avoid spamming (holding the same button)
	    	playerOne.heavyAttk();
	    	playerOne.setStartAttackTime(currentTime);
	    }
		
	
	    if(activeKeys.contains(KeyBinds.P2_HEAVY) && playerTwo.getCanHeavy()) {
	    	playerTwo.heavyAttk();
	    	playerTwo.setStartAttackTime(currentTime);
	    }   
	}

	private void checkWalkCollision() {
		if(!playerOne.getIsHeavy() && !playerTwo.getIsHeavy() && 
				!playerOne.getIsBasic() && !playerTwo.getIsBasic()) {
			if(playerOne.playerHitBox.intersects(playerTwo.playerHitBox)) {
				player_move_spd = 0;
				if(activeKeys.contains(KeyCode.A) && !activeKeys.contains(KeyCode.D) &&
						!(playerOne.playerHitBox.getMinX()<0 && activeKeys.contains(KeyBinds.P1_MOVE_LEFT))) {
					player_move_spd = set_spd;
				}
				else if(activeKeys.contains(KeyCode.RIGHT) && !activeKeys.contains(KeyCode.LEFT) && 
						!(playerTwo.playerHitBox.getMaxX() > Menu.WINDOW_WIDTH && activeKeys.contains(KeyBinds.P2_MOVE_RIGHT))) {
					player_move_spd = set_spd;
				}
				else if(activeKeys.contains(KeyCode.D) && activeKeys.contains(KeyCode.RIGHT)) {
					player_move_spd = 0;
				}
			}
		}
	}
	
	private void checkAttackCollision() {
		if(playerOne.playerAttackBox.intersects(playerTwo.playerHitBox)) {
			player_move_spd = set_spd;
			if(playerTwo.getCanBlock() && !playerTwo.getIsBasic() && !playerTwo.getIsHeavy()) {
				playerTwo.block();
			}
			else {
				if(playerOne.getIsBasic()) {
					playerTwo.hurt(1);
				}
				else {
					playerTwo.hurt(2);
				}
			}
			
		}
		if(playerTwo.playerAttackBox.intersects(playerOne.playerHitBox)) {
			player_move_spd = set_spd;
			if(playerOne.getCanBlock() && !playerOne.getIsBasic() && !playerOne.getIsHeavy()) {
				playerOne.block();
			}
			else {
				if(playerTwo.getIsBasic()) {
					playerOne.hurt(1);
				}
				else  {
					playerOne.hurt(2);
				}
			}
			
		}
	}
	
	// DASH COLLISIONS
	private void dashCollisions() {
		if(playerOne.playerHitBox.intersects(playerTwo.playerHitBox) &&
				!playerOne.getIsBasic() && !playerOne.getIsHeavy() && 
				!playerTwo.getIsBasic() && !playerTwo.getIsHeavy() && 
				playerOne.getIsDash() && playerTwo.getIsDash()){
			playerOne.addX((int) +(playerTwo.playerHitBox.getMinX() - playerOne.playerHitBox.getMaxX()) + 6);
			playerTwo.addX((int) -(playerTwo.playerHitBox.getMinX() - playerOne.playerHitBox.getMaxX()) + 6);
			player_move_spd = set_spd;
		}
	}
		
	
	// CHECK CURRENT LIVES AND DO THE APPROPRIATE ANIMATIONS
	private void checkLives(long time) {
		if(playerOne.getLives() <= 0 && playerTwo.getLives() <= 0 ||
				(playerOne.getLives() == playerTwo.getLives() && time == -1)) { // tie
			disableKeys = true;
			activeKeys.clear();
			if(playerOne.getFinishedDeath() && playerTwo.getFinishedDeath()) {
				playerOne.setFinishedDeath(false);
				playerTwo.setFinishedDeath(false);
				nextRound();
			}
			else {
				if(!playerOne.getIsHurt() || !playerTwo.getIsHurt()) {
					playerOne.death();
					playerTwo.death();
				}
			}
			
			
		}
		else if(playerOne.getLives() <= 0 || 
				(time == -1 && playerOne.getLives() < playerTwo.getLives())) { // player two wins
			disableKeys = true;
			activeKeys.clear();
			if(playerOne.getFinishedDeath() && playerTwo.getFinishedWin()) {
				playerOne.setFinishedDeath(false);
				playerTwo.setFinishedWin(false);
				nextRound();
			}
			else {
				if(!playerOne.getIsHurt()) {
					playerOne.death();
					playerTwo.win();
				}
			}
		}
		else if(playerTwo.getLives() <= 0 ||
				(time == -1 && playerTwo.getLives() < playerOne.getLives())) { // player one wins
			disableKeys = true;
			activeKeys.clear();
			if(playerOne.getFinishedWin() && playerTwo.getFinishedDeath()) {
				playerOne.setFinishedWin(false);
				playerTwo.setFinishedDeath(false);
				nextRound();
			}
			else {
				if(!playerTwo.getIsHurt()) {
					playerOne.win();
					playerTwo.death();
				}
				
			}
		}
	}
	
	// returns the player who won the game
	private Player getWinner(Player playerOne, Player playerTwo) {
		if(playerOne.getWinRounds() > playerTwo.getWinRounds()) {
			return playerOne;
		}
		else if (playerTwo.getWinRounds() > playerOne.getWinRounds()) {
			return playerTwo;
		}
		else {
			return null; // if tie
		}
	}
	
	// ends the game, stopping the player threads
	private void endGame() {
		this.stop(); // stop animation timer
		Player.runningStatus(false);
		
		try {
			this.playerOneThread.join();
			this.playerTwoThread.join();
		} catch(Exception e) {};
		
		// get winner
		winner = getWinner(playerOne, playerTwo);
		
		// switch screen
		this.mediaPlayer.stop(); // stop the music
		GameOver gameOver = new GameOver(winner, this.stage, bg);
		this.stage.setScene(gameOver.getScene());

		// reset everything to its initial game state
		
		this.playerOne.setWinRounds(0);
		this.playerOne.setWinRounds(0);
		curRound = 0;
		
		// reset player flag
		Player.runningStatus(true);
		
		// reset/clear the activeKeys
		GameTimer.activeKeys.clear();
	}
	
	// we move to the next round 
	private void nextRound(){
		// reset everything to its original state
		this.startTime = System.nanoTime();
		curRound ++;

		playerOne.setX(P1_START_X);
		playerTwo.setX(P2_START_X);
		
		playerOne.initialLives();
		playerTwo.initialLives();
		
		disableKeys = false;
		
		
		if(curRound == 3 || playerOne.getWinRounds() == 2 || playerTwo.getWinRounds() == 2
				|| !this.playerOneThread.isAlive() || !this.playerTwoThread.isAlive()) {
			//end game, switch scene to game over screen
			endGame();
		}
	}	

	// update the hitboxes, collisions, and everything related to the players
	private void updatePlayers() {		
		checkWalkCollision(); // for walking collisions
		checkAttackCollision(); // check for attack collisions
		dashCollisions(); // check for dash collisions
		
		
		// CHECK FOR MOVE LEFT AND RIGHT
		this.updateWalk();
	    
	    // CHECK FOR BASIC ATTACK AND HEAVY ATTACK
	    this.updateBasicAttk();
	    this.updateHeavyAttk();
	    
	    this.updateBlock();	   
	    
	    checkLives(1);  // check for winner
	    
    	playerOne.updatePlayer(); // for animation
	    playerTwo.updatePlayer();
	    
	    playerOne.updateHitBox();
	    playerTwo.updateHitBox();
	    
	    playerOne.updateAttackBox();
	    playerTwo.updateAttackBox();		    
	}
	
	private void renderHealth() {		
		// PLAYER ONE
        double frameWidth = healthBarP1.getFrameWidth();
        double frameHeight = healthBarP1.getFrameHeight();
	
        gc.save(); 
        gc.scale(1, 1); 
		gc.drawImage(healthBarP1.getImage(),
                 (10-(playerOne.getLives())) * frameWidth, 0,
                 frameWidth, frameHeight,
                 -96 * 1, HP_Y, 
                 768, 384);
		gc.restore();
		
		if(playerOne.getWinRounds() == 0) {
			gc.drawImage(round0, -24, -100);
		}
		else if(playerOne.getWinRounds() == 1) {
			gc.drawImage(round1, -24, -100);
		}
		else gc.drawImage(round2, -24, -100);
		
		// PLAYER TWO		
		gc.save(); 
		gc.scale(-1, 1); 
		gc.drawImage(healthBarP2.getImage(),
				(10-(playerTwo.getLives())) * frameWidth, 0,
				frameWidth, frameHeight,
				(800+frameWidth) * -1, HP_Y, 
				768, 384);	
		gc.restore();
		
		
		if(playerTwo.getWinRounds() == 0) {
			gc.drawImage(round0, 224, -100);
		}
		else if(playerTwo.getWinRounds() == 1) {
			gc.drawImage(round1, 224, -100);
		}
		else gc.drawImage(round2, 224, -100);
	
	}
	
	// COUNTDOWN
	private long countDownTime(long target) {
		long now = System.nanoTime();
		long currentSec = TimeUnit.NANOSECONDS.toSeconds(now); // current time
		long startSec = TimeUnit.NANOSECONDS.toSeconds(this.startTime); // starting time
		long elapsedTime = currentSec - startSec;
		
		return (target-elapsedTime);
	}
	
	// RENDER GAME TIME
	private void renderTime() {
		long twoMinutesInSec = TimeUnit.MINUTES.toSeconds(2);
		
		long timeLeft = countDownTime(twoMinutesInSec); // time left
		gc.setFont(pixelFont);  
		gc.setFill(Color.WHITE);  
		if(timeLeft >= 100) {
			gc.fillText(""+timeLeft, 576, 104); // Draw the time at the coordinates 
		}
		else if(timeLeft <= 99 && timeLeft >= 10) {
			gc.fillText(""+timeLeft, 600, 104); // Draw the time at the coordinates 
		}
		else if(timeLeft >= 0){
			gc.fillText(""+timeLeft, 624, 104); // Draw the time at the coordinates
		}
//		System.out.println("timeleft: "+ timeLeft);
		if(timeLeft <= -1) {
			checkLives(-1);
		}
	}
	
	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(this.backgroundImage, 0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		playerOne.render(gc);
		playerTwo.render(gc);

		// show health
		renderHealth();
		// show hitbbox
//		showHitBox();
	
	}
	
	// RUN THIS IF THE GAME IS RAN FOR THE FIRST TIME
	// TO DISPLAY THE STARTING COUNTDOWN
	public void initialGameStart() {
		render();
		long countDown = 4;
		
		long timeLeft = countDownTime(countDown); // time left
		
		Font newPixelFont = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 200); // font
		gc.setFont(newPixelFont);   
		gc.setFill(Color.WHITE);  
		if(timeLeft == 4) {
			
		}
		else if(timeLeft >= 1) {
			gc.fillText(""+timeLeft, 584, 450); // Draw the time at the coordinates 
		}
		else if(timeLeft >= 0) {
			gc.fillText("FIGHT", 350, 450);
		}
		
		else if(timeLeft >= -2) {
			disableKeys = false;
			this.startTime = System.nanoTime();
			this.startGame = false;
		}
	}

	@Override
	public void handle(long now) {   
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			if(this.startGame) {
				initialGameStart();
			}
			else {
				updatePlayers();
				render();
				renderTime();
				lastFrameTime = now;	
			}
					
		}
	
	}

}