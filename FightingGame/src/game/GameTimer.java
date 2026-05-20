package game;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import javafx.geometry.Rectangle2D;
import java.util.concurrent.TimeUnit;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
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
	public static List<Rectangle2D> platforms = new ArrayList<>();
	
	private static final long FRAME_DURATION = 1000 / 24;
    
	public static int set_spd = 15;
	public static int player_move_spd = set_spd;
	public static int dash_dist = 170;

	private Player playerOne;
	private Player playerTwo;
	private Thread playerOneThread;
	private Thread playerTwoThread;
	
	private Player winner;
	
	public final static int P1_START_X = 100; public final static int P1_START_Y = 500;
	public final static int P2_START_X = 1000; public final static int P2_START_Y = 500;
	
	private Image backgroundImage;
	private Image jungle = new Image(getClass().getResource("/resources/images/background/game/junglePlatform.png").toExternalForm());
	private Image desert = new Image(getClass().getResource("/resources/images/background/game/desertPlatform.png").toExternalForm());
	private Image mountain = new Image(getClass().getResource("/resources/images/background/game/mountainPlatform.png").toExternalForm());
	private Image cityClean = new Image(getClass().getResource("/resources/images/background/game/cityClean.png").toExternalForm());
	private Image cityDirty = new Image(getClass().getResource("/resources/images/background/game/cityDirtyPlatform.png").toExternalForm());
	private final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 70); 
	
	private boolean p1KeyReleased = true;
	private boolean p2KeyReleased = true;
	private boolean disableKeys = false;
	
	private boolean isRoundStarting = false;
	private long roundStartTime = 0;

	private boolean isTimeOut = false;
	private int timeOutWinner = 0; // 0 = tie, 1 = P1, 2 = P2

	public static volatile int curRound = 0; 	
	
	private static final long DOUBLE_TAP_THRESHOLD = 300;
	private static final long DASH_COOLDOWN = 300;  
	
	private long p1LastKeyPressTime = 0;
	private long p2LastKeyPressTime = 0;
	private long p1LastLeftDashTime = 0;
	private long p1LastRightDashTime = 0;
	private long p2LastLeftDashTime = 0;
	private long p2LastRightDashTime = 0;
    private KeyCode p1PrevCode = null;
    private KeyCode p2PrevCode = null;
    
	private List<KeyCode> p1KeyBinds = KeyBinds.P1_KEYS;
	private List<KeyCode> p2KeyBinds = KeyBinds.P2_KEYS;
	
    private long startTime;
    private long lastFrameTime = 0;

	final int HP_Y_TOP = -104;
	final int HP_Y_BOT = 432;
	final Image round0 = new Image(Player.class.getResource("/resources/images/gameui/round0.png").toExternalForm(), 768, 384, false ,false);
	final Image round1 = new Image(Player.class.getResource("/resources/images/gameui/round1.png").toExternalForm(), 768, 384, false ,false);
	final Image round2 = new Image(Player.class.getResource("/resources/images/gameui/round2.png").toExternalForm(), 768, 384, false ,false);
	final SpriteSheet healthBarSheet = new SpriteSheet(0, 0,"/resources/images/gameui/healthBar.png", 12, 576, 288);
    
    private String bg;
	private MediaPlayer mediaPlayer;

	public GameTimer(GraphicsContext gc, Scene scene, Stage stage, String p1, 
			String p2, String bg, boolean startGame, MediaPlayer mediaPlayer) {
		this.mediaPlayer = mediaPlayer;
		this.gc = gc;
    	this.stage = stage;
    	this.scene = scene;
    	this.bg = bg;
    	setBg(bg);
    	
    	playerOne = new Player(P1_START_X, P1_START_Y, p1, 1);
    	playerTwo = new Player(P2_START_X, P2_START_Y, p2, 2);
    
    	playerOneThread = new Thread(playerOne);
    	playerTwoThread = new Thread(playerTwo);
        
        curRound = 0;
        this.startTime = System.nanoTime(); 
        this.isRoundStarting = true;
        this.roundStartTime = System.nanoTime();
        this.disableKeys = true;
        
        this.handleKeyPressEvent();
        
        // check is user is not host. if not host, call the applyGameState to properly
        // update the game for the client side
        if (NetworkManager.isMultiplayer && !NetworkManager.isHost) {
            NetworkManager.onGameStateReceived = this::applyGameState;
            NetworkManager.onMatchOver = this::clientEndGame;
        }
	}
	
	public void startPlayerThreads() {
		playerOneThread.start();
		playerTwoThread.start();
	}
	
	private void setBg(String bg) {
		platforms.clear();
		switch (bg) {
		case "mountain": 
			backgroundImage = mountain; 
			platforms.add(new Rectangle2D(100, 475, 360, 20)); // left platform
			platforms.add(new Rectangle2D(865, 475, 360, 20)); // right platform
			platforms.add(new Rectangle2D(490, 315, 360, 20)); // middle platform
			break;
		case "cityDirty": 
			backgroundImage = cityDirty; 
			platforms.add(new Rectangle2D(120, 475, 320, 20)); // left platform
			platforms.add(new Rectangle2D(885, 475, 320, 20)); // right platform
			break;
		case "desert": 
			backgroundImage = desert; 
			platforms.add(new Rectangle2D(330, 475, 630, 20)); // middle platform
			break;
		case "jungle": 
			backgroundImage = jungle; 
			platforms.add(new Rectangle2D(125, 315, 300, 20)); // left platform
			platforms.add(new Rectangle2D(930, 315, 275, 20)); // right platform
			platforms.add(new Rectangle2D(510, 475, 320, 20)); // middle platform
			break;
		}
	}
	
	private void handleKeyPressEvent() {
		MultiplayerInputManager inputManager = null;
		if (NetworkManager.isMultiplayer) {
			inputManager = new MultiplayerInputManager(NetworkManager.localPlayerId);
		}
		final MultiplayerInputManager finalInputManager = inputManager;

		this.scene.setOnKeyPressed(new EventHandler<KeyEvent>(){
			public void handle(KeyEvent e){
				if (disableKeys) return;
            	KeyCode code = e.getCode();
				if (NetworkManager.isMultiplayer && !NetworkManager.isInjecting) {
					KeyCode translated = finalInputManager.translateLocalKey(code);
					if (translated == null) return;
					code = translated;
					NetworkManager.sendKeyEvent(true, code);
				}
            	
            	doubleTapDash(code);

            	if(p1KeyBinds.contains(code)) {
            	    p1PrevCode = code;
            	}
            	if(p2KeyBinds.contains(code)) {
            	    p2PrevCode = code;
            	}
            	activeKeys.add(code);
			}
		});

		this.scene.setOnKeyReleased(new EventHandler<KeyEvent>(){
			public void handle(KeyEvent e){
				KeyCode code = e.getCode();
				if (NetworkManager.isMultiplayer && !NetworkManager.isInjecting) {
					KeyCode translated = finalInputManager.translateLocalKey(code);
					if (translated == null) return;
					code = translated;
					NetworkManager.sendKeyEvent(false, code);
				}
				activeKeys.remove(code);
				
				if(p1KeyBinds.contains(code)) {
            	    p1KeyReleased = true;
            	}
				if(p2KeyBinds.contains(code)) {
            	    p2KeyReleased = true;
            	}
			}
		});
    }
	
	private void showHitBox() {
		gc.setLineWidth(5);
		gc.setStroke(Color.RED);
		
		// PLAYER ONE--------------- 
		// boxer
		if(!playerOne.getIsBasic() && !playerOne.getIsHeavy()) {
			gc.strokeRect(playerOne.getX()+(104 * Player.SCALE), playerOne.getY()+(80 * Player.SCALE), 136 * Player.SCALE, 240 * Player.SCALE); // player model
		}

		// BASIC ATTACK
		if((playerOne.getFrameIndex() == 4 || playerOne.getFrameIndex() == 5 || 
				playerOne.getFrameIndex() == 6) && (playerOne.getIsBasic())) {
			gc.strokeRect(playerOne.getX()+(240 * Player.SCALE), playerOne.getY()+(160 * Player.SCALE), 104 * Player.SCALE, 40 * Player.SCALE); // attack hit box
			gc.strokeRect(playerOne.getX()+(104 * Player.SCALE), playerOne.getY()+(80 * Player.SCALE), 136 * Player.SCALE, 240 * Player.SCALE); // player model
		}
		
		// model box
		// HEAVY ATTACK
		if(playerOne.getIsHeavy() && (playerOne.getFrameIndex()<= 6) || playerOne.getFrameIndex() >= 16) {
			gc.strokeRect(playerOne.getX()+(104 * Player.SCALE), playerOne.getY()+(80 * Player.SCALE), 136 * Player.SCALE, 240 * Player.SCALE); // player model
		}
		else if(playerOne.getIsHeavy() && (playerOne.getFrameIndex()>= 7 && playerOne.getFrameIndex() <= 9)) {
			gc.strokeRect(playerOne.getX()+(208 * Player.SCALE), playerOne.getY()+(80 * Player.SCALE), 176 * Player.SCALE, 240 * Player.SCALE); // player model
			gc.strokeRect(playerOne.getX()+(208 * Player.SCALE), playerOne.getY()+(184 * Player.SCALE), 232 * Player.SCALE, 40 * Player.SCALE); // attack hit box
			
		}
		else if (playerOne.getIsHeavy() && (playerOne.getFrameIndex()>= 10 && playerOne.getFrameIndex() <= 15)) {
			gc.strokeRect(playerOne.getX()+(208 * Player.SCALE), playerOne.getY()+(80 * Player.SCALE), 88 * Player.SCALE, 240 * Player.SCALE); // player model
		}
		
		
		// ------------------
		
		// PLAYER TWO---------
		// boxer
		if(!playerTwo.getIsBasic() && !playerTwo.getIsHeavy()) {
			gc.strokeRect(playerTwo.getX()+(144 * Player.SCALE), playerTwo.getY()+(80 * Player.SCALE), 136 * Player.SCALE, 240 * Player.SCALE); // player model
		}
		
		// BASIC ATTACK
		if((playerTwo.getFrameIndex() == 4 || playerTwo.getFrameIndex() == 5 || 
				playerTwo.getFrameIndex() == 6) && (playerTwo.getIsBasic())) {
			gc.strokeRect(playerTwo.getX()+(40 * Player.SCALE), playerTwo.getY()+(160 * Player.SCALE), 104 * Player.SCALE, 40 * Player.SCALE); // attack hit box
			gc.strokeRect(playerTwo.getX()+(144 * Player.SCALE), playerOne.getY()+(80 * Player.SCALE), 136 * Player.SCALE, 240 * Player.SCALE); // player model
		}
			
		// model box
		// HEAVY ATTACK
		if(playerTwo.getIsHeavy() && playerTwo.getFrameIndex()<= 6 || playerTwo.getFrameIndex() >= 16) {
			gc.strokeRect(playerTwo.getX()+(144 * Player.SCALE), playerTwo.getY()+(80 * Player.SCALE), 136 * Player.SCALE, 240 * Player.SCALE); // player model
		}
		else if(playerTwo.getIsHeavy() && (playerTwo.getFrameIndex()>= 7 && playerTwo.getFrameIndex() <= 9)) {
			gc.strokeRect(playerTwo.getX(), playerTwo.getY()+(80 * Player.SCALE), 184 * Player.SCALE, 240 * Player.SCALE); // player model
			gc.strokeRect(playerTwo.getX()-(56 * Player.SCALE), playerTwo.getY()+(184 * Player.SCALE), 232 * Player.SCALE, 40 * Player.SCALE); // attack hit box
			
		}
		else if (playerTwo.getIsHeavy() && (playerTwo.getFrameIndex()>= 10 && playerTwo.getFrameIndex() <= 15)) {
			gc.strokeRect(playerTwo.getX()+(72 * Player.SCALE), playerTwo.getY()+(80 * Player.SCALE), 88 * Player.SCALE, 240 * Player.SCALE); // player model
		}
		

	}

    private void doubleTapDash(KeyCode code) {
        long currentTime = System.currentTimeMillis();

        // player 1 dash 
        if (p1KeyBinds.contains(code)) {
            KeyCode rightKey = p1KeyBinds.get(2); // MOVE_RIGHT
            KeyCode leftKey = p1KeyBinds.get(1);  // MOVE_LEFT
            
            if (code == rightKey) { 
                if (p1KeyReleased && currentTime - p1LastRightDashTime >= DASH_COOLDOWN 
                        && code == p1PrevCode && currentTime - p1LastKeyPressTime <= DOUBLE_TAP_THRESHOLD) {
                    playerOne.dashRight();
                    p1LastRightDashTime = currentTime;
                }
            } else if (code == leftKey) { 
                if (p1KeyReleased && currentTime - p1LastLeftDashTime >= DASH_COOLDOWN 
                        && code == p1PrevCode && currentTime - p1LastKeyPressTime <= DOUBLE_TAP_THRESHOLD) {
                    playerOne.dashLeft();
                    p1LastLeftDashTime = currentTime;
                }
            }
            p1LastKeyPressTime = currentTime;
            p1PrevCode = code;
            p1KeyReleased = false; 
        }

        // player 2 dash
        if (p2KeyBinds.contains(code)) {
            KeyCode rightKey = p2KeyBinds.get(2); // MOVE_RIGHT
            KeyCode leftKey = p2KeyBinds.get(1);  // MOVE_LEFT
            
            if (code == rightKey) { 
                if (p2KeyReleased && currentTime - p2LastRightDashTime >= DASH_COOLDOWN 
                        && code == p2PrevCode && currentTime - p2LastKeyPressTime <= DOUBLE_TAP_THRESHOLD) {
                    playerTwo.dashRight();
                    p2LastRightDashTime = currentTime;
                }
            } else if (code == leftKey) { 
                if (p2KeyReleased && currentTime - p2LastLeftDashTime >= DASH_COOLDOWN 
                        && code == p2PrevCode && currentTime - p2LastKeyPressTime <= DOUBLE_TAP_THRESHOLD) {
                    playerTwo.dashLeft();
                    p2LastLeftDashTime = currentTime;
                }
            }
            p2LastKeyPressTime = currentTime;
            p2PrevCode = code;
            p2KeyReleased = false; 
        }
    }
  
	private void updateWalk() {
		// p1
		// get keybinds for walking, consider the jump and block
	    KeyCode p1Jump = p1KeyBinds.get(0);
	    KeyCode p1Left = p1KeyBinds.get(1);
        KeyCode p1Right = p1KeyBinds.get(2);
        KeyCode p1Block = p1KeyBinds.get(5);
        
        if (activeKeys.contains(p1Jump)) {
            playerOne.jump(activeKeys.contains(p1Left), activeKeys.contains(p1Right));
        } else {
            playerOne.releaseJumpKey();
        }

        if (playerOne.isAirborne) {
            if (activeKeys.contains(p1Left)) playerOne.airSteerLeft();
            else if (activeKeys.contains(p1Right)) playerOne.airSteerRight();
            else playerOne.applyAirDrag(); 
        } else {
            if (activeKeys.contains(p1Right) && !activeKeys.contains(p1Left)) {
                if(playerOne.playerHitBox != null && playerOne.playerHitBox.getMaxX() > Menu.WINDOW_WIDTH && activeKeys.contains(p1Right)) { 
                    playerOne.moveRight(0);
                } else {
                    playerOne.moveRight(player_move_spd); 
                }
            } 
            else if (activeKeys.contains(p1Left) && !activeKeys.contains(p1Right)) {
                if(playerOne.playerHitBox != null && playerOne.playerHitBox.getMinX() < 0 && activeKeys.contains(p1Left)) { 
                    playerOne.moveLeft(0);
                } else {
                    playerOne.moveLeft(player_move_spd);
                }
            } else if (!activeKeys.contains(p1Block)) {
                playerOne.idle(); 
            }
        }
        
		// p2
		// get keybinds for walking, consider the jump and bloc
        KeyCode p2Jump = p2KeyBinds.get(0);
        KeyCode p2Left = p2KeyBinds.get(1);
        KeyCode p2Right = p2KeyBinds.get(2);
        KeyCode p2Block = p2KeyBinds.get(5);
        
        if (activeKeys.contains(p2Jump)) {
            playerTwo.jump(activeKeys.contains(p2Left), activeKeys.contains(p2Right));
        } else {
            playerTwo.releaseJumpKey();
        }

        if (playerTwo.isAirborne) {
            if (activeKeys.contains(p2Left)) playerTwo.airSteerLeft();
            else if (activeKeys.contains(p2Right)) playerTwo.airSteerRight();
            else playerTwo.applyAirDrag(); 
        } else {
            if (activeKeys.contains(p2Right) && !activeKeys.contains(p2Left)) {
                if(playerTwo.playerHitBox != null && playerTwo.playerHitBox.getMaxX() > Menu.WINDOW_WIDTH && activeKeys.contains(p2Right)) { 
                    playerTwo.moveRight(0);
                } else {
                    playerTwo.moveRight(player_move_spd); 
                }
            } 
            else if (activeKeys.contains(p2Left) && !activeKeys.contains(p2Right)) {
                if(playerTwo.playerHitBox != null && playerTwo.playerHitBox.getMinX() < 0 && activeKeys.contains(p2Left)) { 
                    playerTwo.moveLeft(0);
                } else {
                    playerTwo.moveLeft(player_move_spd);
                }
            } else if (!activeKeys.contains(p2Block)) {
                playerTwo.idle(); 
            }
        }
	}
	
	private void updateBlock() {
	    if(activeKeys.contains(p1KeyBinds.get(5))) {
            playerOne.block();
        } else {
            playerOne.releaseBlockKey();
        }

        if(activeKeys.contains(p2KeyBinds.get(5))) {
            playerTwo.block();
        } else {
            playerTwo.releaseBlockKey();
        }
	}
	
	private void updateBasicAttk() {
		long currentTime = System.nanoTime();
		if(activeKeys.contains(p1KeyBinds.get(3))) {
            playerOne.basicAttk();
            playerOne.setStartAttackTime(currentTime);
        } else {
            playerOne.releaseBasicAttkKey();
        }
        if(activeKeys.contains(p2KeyBinds.get(3))) {
            playerTwo.basicAttk();
            playerTwo.setStartAttackTime(currentTime);
        } else {
            playerTwo.releaseBasicAttkKey();
        }
	}
	
	private void updateHeavyAttk() {
		long currentTime = System.nanoTime();
		if(activeKeys.contains(p1KeyBinds.get(4))) {
            playerOne.heavyAttk();
            playerOne.setStartAttackTime(currentTime);
        } else {
            playerOne.releaseHeavyAttkKey();
        }
        if(activeKeys.contains(p2KeyBinds.get(4))) {
            playerTwo.heavyAttk();
            playerTwo.setStartAttackTime(currentTime);
        } else {
            playerTwo.releaseHeavyAttkKey();
        }
	}
	
	private void checkAttackCollision() {
	    if(playerOne.playerAttackBox != null && playerTwo.playerHitBox != null) {
            if(playerOne.playerAttackBox.intersects(playerTwo.playerHitBox)) {
                if(!playerTwo.getIsBlock()) {
                    boolean attackerIsOnLeft = playerOne.getX() < playerTwo.getX();
                    if(playerOne.getIsBasic()) {
                        playerTwo.hurt(1, attackerIsOnLeft);
                    } else if(playerOne.getIsHeavy()) {
                        playerTwo.hurt(2, attackerIsOnLeft);
                    }
                } else {
                    boolean attackerIsOnLeft = playerOne.getX() < playerTwo.getX();
                    playerTwo.applyAirBlockKnockback(attackerIsOnLeft);
                }
            }
        }

        if(playerTwo.playerAttackBox != null && playerOne.playerHitBox != null) {
            if(playerTwo.playerAttackBox.intersects(playerOne.playerHitBox)) {
                if(!playerOne.getIsBlock()) {
                    boolean attackerIsOnLeft = playerTwo.getX() < playerOne.getX();
                    if(playerTwo.getIsBasic()) {
                        playerOne.hurt(1, attackerIsOnLeft);
                    } else if(playerTwo.getIsHeavy()) {
                        playerOne.hurt(2, attackerIsOnLeft);
                    }
                } else {
                    boolean attackerIsOnLeft = playerTwo.getX() < playerOne.getX();
                    playerOne.applyAirBlockKnockback(attackerIsOnLeft);
                }
            }
        }
	}
	
		
	private void checkLives(long time) {
	    int aliveCount = 0;
	    Player lastAlive = null;
        
        if(playerOne.getLives() > 0) {
            aliveCount++;
            lastAlive = playerOne;
        }
        if(playerTwo.getLives() > 0) {
            aliveCount++;
            lastAlive = playerTwo;
        }
        
        if (aliveCount <= 1 || time == -1 || isTimeOut) {
            disableKeys = true;
            activeKeys.clear();
            
            boolean allReady = true;
            
            if (isTimeOut) {
                // when time rans out
                if (timeOutWinner == 1) { // P1 Wins, P2 Loses
                    if (!playerOne.getFinishedWin()) {
                        if (!playerOne.getIsHurt()) playerOne.win();
                        allReady = false;
                    }
                    if (!playerTwo.getFinishedDeath()) {
                        if (!playerTwo.getIsHurt()) playerTwo.death();
                        allReady = false;
                    }
                } else if (timeOutWinner == 2) { // P2 Wins, P1 Loses
                    if (!playerOne.getFinishedDeath()) {
                        if (!playerOne.getIsHurt()) playerOne.death();
                        allReady = false;
                    }
                    if (!playerTwo.getFinishedWin()) {
                        if (!playerTwo.getIsHurt()) playerTwo.win();
                        allReady = false;
                    }
                } else { // both wins if tie
                    if (!playerOne.getFinishedWin()) {
                        if (!playerOne.getIsHurt()) playerOne.win();
                        allReady = false;
                    }
                    if (!playerTwo.getFinishedWin()) {
                        if (!playerTwo.getIsHurt()) playerTwo.win();
                        allReady = false;
                    }
                }
            } else {
                // player lives ran out
                if(playerOne.getLives() <= 0 && !playerOne.getFinishedDeath()) {
                    if(!playerOne.getIsHurt()) playerOne.death();
                    allReady = false;
                } else if (playerOne.getLives() > 0 && !playerOne.getFinishedWin()) {
                    if(!playerOne.getIsHurt()) playerOne.win();
                    allReady = false;
                }

                if(playerTwo.getLives() <= 0 && !playerTwo.getFinishedDeath()) {
                    if(!playerTwo.getIsHurt()) playerTwo.death();
                    allReady = false;
                } else if (playerTwo.getLives() > 0 && !playerTwo.getFinishedWin()) {
                    if(!playerTwo.getIsHurt()) playerTwo.win();
                    allReady = false;
                }
            }

            if(allReady) {
                playerOne.setFinishedDeath(false);
                playerOne.setFinishedWin(false);
                playerTwo.setFinishedDeath(false);
                playerTwo.setFinishedWin(false);
                isTimeOut = false; // reset the timeout flag for the next round
                nextRound();
            }
        }
	}
	
	private Player getWinner() {
	    if(playerOne.getWinRounds() > playerTwo.getWinRounds()) {
            return playerOne;
        } else if (playerTwo.getWinRounds() > playerOne.getWinRounds()){
            return playerTwo;
        }
        return null;
	}
	
	private void endGame() {
		this.stop(); 
		Player.runningStatus(false);
		
		try {
		    playerOneThread.join();
            playerTwoThread.join();
		} catch(Exception e) {};
		
		winner = getWinner();
		
        if (NetworkManager.isMultiplayer && NetworkManager.isHost) {
            int winId = (winner == null) ? 0 : winner.getWhichPlayer();
            NetworkManager.sendMatchOver(winId);
        }
		
		this.mediaPlayer.stop(); 
		GameOver gameOver = new GameOver(winner, this.stage, bg);
		this.stage.setScene(gameOver.getScene());
		
		playerOne.setWinRounds(0);
        playerTwo.setWinRounds(0);
		curRound = 0;
		Player.runningStatus(true);
		GameTimer.activeKeys.clear();
	}
	
	private void nextRound(){
		curRound ++;

		playerOne.setX(P1_START_X);
		playerTwo.setX(P2_START_X);
		
		playerOne.initialLives();
        playerTwo.initialLives();
		
		boolean gameEnd = false;
		if (playerOne.getWinRounds() == 2) gameEnd = true;
        if (playerTwo.getWinRounds() == 2) gameEnd = true;
        // fallback in case of ties or excessive rounds
        if (curRound == 3 && !gameEnd) gameEnd = true;
		
		if(gameEnd) {
			endGame();
		} else {
            this.disableKeys = true;
            this.isRoundStarting = true;
            this.roundStartTime = System.nanoTime();
        }
	}	

	private void updatePlayers() {		
	    if (isRoundStarting) {
	        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - roundStartTime);
	        if (elapsed >= 3000 && disableKeys) {
	            disableKeys = false;
	            this.startTime = System.nanoTime(); // Reset game timer when countdown finishes
	        }
	        if (elapsed >= 4000) {
	            isRoundStarting = false;
	        }
	    }

	    if (!disableKeys) {
            // only host or single player processes inputs to prevent weird client sprite flickering
            if (!NetworkManager.isMultiplayer || NetworkManager.isHost) {
                this.updateBlock();	   
                checkAttackCollision();
                this.updateWalk();
                this.updateBasicAttk();
                this.updateHeavyAttk();
            }
	    }
	    
	    // only host can update time
	    if (!NetworkManager.isMultiplayer || NetworkManager.isHost) {
	        if (!isRoundStarting) {
	            long twoMinutesInSec = TimeUnit.MINUTES.toSeconds(2);
	            long timeLeft = countDownTime(twoMinutesInSec);
	            if (timeLeft <= 0) {
	                if (!isTimeOut) {
	                    isTimeOut = true;
	                    if (playerOne.getLives() > playerTwo.getLives()) {
	                        timeOutWinner = 1;
	                    } else if (playerTwo.getLives() > playerOne.getLives()) {
	                        timeOutWinner = 2;
	                    } else {
	                        timeOutWinner = 0;
	                    }
	                }
	                checkLives(-1);
	            } else {
	                checkLives(1);
	            }
	        }
	    }
	    
	    playerOne.updatePlayer();
        playerOne.updateHitBox();
        playerOne.updateAttackBox();

        playerTwo.updatePlayer();
        playerTwo.updateHitBox();
        playerTwo.updateAttackBox();
        
        // if player is host, broadcast the game state to client
        if (NetworkManager.isMultiplayer && NetworkManager.isHost) {
            byte[] state = buildGameState();
            NetworkManager.broadcastGameState(state);
        }
	}
	
    private void clientEndGame(int winnerId) {
        this.stop();
        Player.runningStatus(false);
        try {
            playerOneThread.join();
            playerTwoThread.join();
        } catch (Exception e) {}
        
        Player winnerPlayer = null;
        if (winnerId == 1) winnerPlayer = playerOne;
        else if (winnerId == 2) winnerPlayer = playerTwo;
        
        this.mediaPlayer.stop();
        GameOver gameOver = new GameOver(winnerPlayer, this.stage, bg);
        this.stage.setScene(gameOver.getScene());
        
        playerOne.setWinRounds(0);
        playerTwo.setWinRounds(0);
        curRound = 0;
        Player.runningStatus(true);
        GameTimer.activeKeys.clear();
    }
	
	private byte[] buildGameState() {
		// compress the state of all 2 players into a byte array
        ByteBuffer buf = ByteBuffer.allocate(2 * 10 * 4); // 2 players * 10 vars * 4 bytes = 80 bytes
        buf.putInt((int)playerOne.getX());
        buf.putInt((int)playerOne.getY());
        buf.putInt(playerOne.getLives());
        buf.putInt(playerOne.getIsHurt() ? 1 : 0);
        buf.putInt(playerOne.getIsDeath() ? 1 : 0);
        buf.putInt(playerOne.getIsWin() ? 1 : 0);
        buf.putInt(playerOne.getWinRounds());
        buf.putInt(playerOne.getStateOrdinal());
        buf.putInt(playerOne.getFrameIndex());
        buf.putInt(playerOne.isFacingRight() ? 1 : 0);

        buf.putInt((int)playerTwo.getX());
        buf.putInt((int)playerTwo.getY());
        buf.putInt(playerTwo.getLives());
        buf.putInt(playerTwo.getIsHurt() ? 1 : 0);
        buf.putInt(playerTwo.getIsDeath() ? 1 : 0);
        buf.putInt(playerTwo.getIsWin() ? 1 : 0);
        buf.putInt(playerTwo.getWinRounds());
        buf.putInt(playerTwo.getStateOrdinal());
        buf.putInt(playerTwo.getFrameIndex());
        buf.putInt(playerTwo.isFacingRight() ? 1 : 0);
        
        return buf.array();
    }
    
    private void applyGameState(byte[] data) {
    	// forces the client to match the data sent by host to the game state
        if (data.length < 80) return;
        Platform.runLater(() -> {
            ByteBuffer buf = ByteBuffer.wrap(data);
            
            // read P1 Data
            int p1X = buf.getInt();
            int p1Y = buf.getInt();
            int p1Lives = buf.getInt();
            boolean p1IsHurt = buf.getInt() == 1;
            boolean p1IsDeath = buf.getInt() == 1;
            boolean p1IsWin = buf.getInt() == 1;
            int p1WinRounds = buf.getInt();
            int p1StateOrdinal = buf.getInt();
            int p1FrameIndex = buf.getInt();
            boolean p1FacingRight = buf.getInt() == 1;

            // read P2 Data
            int p2X = buf.getInt();
            int p2Y = buf.getInt();
            int p2Lives = buf.getInt();
            boolean p2IsHurt = buf.getInt() == 1;
            boolean p2IsDeath = buf.getInt() == 1;
            boolean p2IsWin = buf.getInt() == 1;
            int p2WinRounds = buf.getInt();
            int p2StateOrdinal = buf.getInt();
            int p2FrameIndex = buf.getInt();
            boolean p2FacingRight = buf.getInt() == 1;

            // detect if a round reset happened (game not over yet)
            boolean roundRestarted = false;
            if (!p1IsDeath && playerOne.getIsDeath()) roundRestarted = true;
            if (!p2IsDeath && playerTwo.getIsDeath()) roundRestarted = true;
            if (!p1IsWin && playerOne.getIsWin()) roundRestarted = true;
            if (!p2IsWin && playerTwo.getIsWin()) roundRestarted = true;

            if (roundRestarted) {
                clientNextRound();
            }

            // apply P1 State
            playerOne.setX(p1X);
            playerOne.setY(p1Y);
            playerOne.setLivesExact(p1Lives);
            playerOne.setWinRounds(p1WinRounds);
            
            if (p1IsHurt && !playerOne.getIsHurt()) {
            	playerOne.clientHurt();
            }
            else if (!p1IsHurt && playerOne.getIsHurt()) {
            	playerOne.setIsHurt(false);
            }
            if (p1IsDeath && !playerOne.getIsDeath()) {
            	playerOne.death();
            }
            if (p1IsWin && !playerOne.getIsWin()) {
            	playerOne.win();
            }

            if (p1StateOrdinal == State.DASH_RIGHT.ordinal() || p1StateOrdinal == State.DASH_LEFT.ordinal()) {
                if (playerOne.getStateOrdinal() != p1StateOrdinal) {
                    playerOne.setStateOrdinal(p1StateOrdinal);
                    playerOne.setFrameIndex(0);
                    playerOne.setIsDash(true);
                    playerOne.setVelocityY(0); // prevent vertical physics jitter during airborne dash
                }
            } else {
                playerOne.setStateOrdinal(p1StateOrdinal);
                playerOne.setFrameIndex(p1FrameIndex);
                playerOne.setIsDash(false);
            }
            playerOne.setFacingRight(p1FacingRight);

            // apply P2 State
            playerTwo.setX(p2X);
            playerTwo.setY(p2Y);
            playerTwo.setLivesExact(p2Lives);
            playerTwo.setWinRounds(p2WinRounds);
            
            if (p2IsHurt && !playerTwo.getIsHurt()) {
            	playerTwo.clientHurt();
            }
            else if (!p2IsHurt && playerTwo.getIsHurt()) {
            	playerTwo.setIsHurt(false);
            }
            if (p2IsDeath && !playerTwo.getIsDeath()) {
            	playerTwo.death();
            }
            if (p2IsWin && !playerTwo.getIsWin()) {
            	playerTwo.win();
            }

            if (p2StateOrdinal == State.DASH_RIGHT.ordinal() || p2StateOrdinal == State.DASH_LEFT.ordinal()) {
                if (playerTwo.getStateOrdinal() != p2StateOrdinal) {
                    playerTwo.setStateOrdinal(p2StateOrdinal);
                    playerTwo.setFrameIndex(0);
                    playerTwo.setIsDash(true);
                    playerTwo.setVelocityY(0); // prevent vertical physics jitter during airborne dash
                }
            } else {
                playerTwo.setStateOrdinal(p2StateOrdinal);
                playerTwo.setFrameIndex(p2FrameIndex);
                playerTwo.setIsDash(false);
            }
            playerTwo.setFacingRight(p2FacingRight);
        });
    }

    private void clientNextRound() {
        this.disableKeys = true;
        this.isRoundStarting = true;
        this.roundStartTime = System.nanoTime();
        playerOne.initialLives();
        playerTwo.initialLives();
    }
	
	private void renderHealth() {		
        double frameWidth = healthBarSheet.getFrameWidth();
        double frameHeight = healthBarSheet.getFrameHeight();
        double S = 0.7; // UI scale factor (70% size)
	
        // p1 top left
        gc.save(); 
        gc.scale(S, S); 
		gc.drawImage(healthBarSheet.getImage(), (10-playerOne.getLives()) * frameWidth, 0, frameWidth, frameHeight, -96, HP_Y_TOP, 768, 384);
		drawRound(playerOne.getWinRounds(), -24, -100);
		gc.restore();
		
		// p2 top right
		gc.save(); 
        gc.translate(Menu.WINDOW_WIDTH, 0);
        gc.scale(S, S);
        gc.translate(-Menu.WINDOW_WIDTH, 0);
        
        // we just flip the health image for player 2
        gc.save();
		gc.scale(-1, 1); 
		gc.drawImage(healthBarSheet.getImage(), (10-playerTwo.getLives()) * frameWidth, 0, frameWidth, frameHeight, (800+frameWidth)*-1, HP_Y_TOP, 768, 384);	
		gc.restore();
        
        // player rounds
		drawRound(playerTwo.getWinRounds(), 224, -100);
		gc.restore();
	}
	
	private void drawRound(int rounds, int x, int y) {
	    if(rounds == 0) {
	    	gc.drawImage(round0, x, y);
	    }
	    else if(rounds == 1) {
	    	gc.drawImage(round1, x, y);
	    }
	    else {
	    	gc.drawImage(round2, x, y);
	    }
	}
	
	private long countDownTime(long target) {
		long now = System.nanoTime();
		long currentSec = TimeUnit.NANOSECONDS.toSeconds(now); 
		long startSec = TimeUnit.NANOSECONDS.toSeconds(this.startTime); 
		long elapsedTime = currentSec - startSec;
		return (target-elapsedTime);
	}
	
	private void renderTime() {
        double S = 0.7; // UI scale factor
        gc.save();
        gc.translate(Menu.WINDOW_WIDTH / 2.0, 0);
        gc.scale(S, S);
        gc.translate(-Menu.WINDOW_WIDTH / 2.0, 0);
        
        if (isRoundStarting && disableKeys) {
            gc.setFont(pixelFont);  
            gc.setFill(Color.WHITE);  
            gc.fillText("120", 576, 104); 
            gc.restore();
            return;
        }

		long twoMinutesInSec = TimeUnit.MINUTES.toSeconds(2);
		
		long timeLeft = countDownTime(twoMinutesInSec);
		if (timeLeft < 0) {
		    timeLeft = 0;
		}
		gc.setFont(pixelFont);  
		gc.setFill(Color.WHITE);  
		if(timeLeft >= 100) {
			gc.fillText(""+timeLeft, 576, 104); 
		}
		else if(timeLeft <= 99 && timeLeft >= 10) {
			gc.fillText(""+timeLeft, 600, 104); 
		}
		else {
			gc.fillText(""+timeLeft, 624, 104); 
		}
        gc.restore();
	}
	
	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(this.backgroundImage, 0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		
		playerOne.render(gc);
        playerTwo.render(gc);

		renderHealth();
		renderTime();
		
        if (isRoundStarting) {
            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - roundStartTime);
            gc.setFont(pixelFont);
            gc.setFill(Color.YELLOW);
            
            if (elapsed < 1000) {
                gc.fillText("3", Menu.WINDOW_WIDTH / 2 - 20, Menu.WINDOW_HEIGHT / 2);
            } else if (elapsed < 2000) {
                gc.fillText("2", Menu.WINDOW_WIDTH / 2 - 20, Menu.WINDOW_HEIGHT / 2);
            } else if (elapsed < 3000) {
                gc.fillText("1", Menu.WINDOW_WIDTH / 2 - 20, Menu.WINDOW_HEIGHT / 2);
            } else if (elapsed < 4000) {
                gc.fillText("FIGHT!", Menu.WINDOW_WIDTH / 2 - 100, Menu.WINDOW_HEIGHT / 2);
            }
        }
	}
	
	@Override
	public void handle(long now) {
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			updatePlayers();
			render();
			lastFrameTime = now;
		}
	}
}