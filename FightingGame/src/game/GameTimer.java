package game;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
	
	private static final long FRAME_DURATION = 1000 / 24;
    
	public static int set_spd = 15;
	public static int player_move_spd = set_spd;
	public static int dash_dist = 150;

	private Player[] players = new Player[4];
	private Thread[] playerThreads = new Thread[4];
	
	private Player winner;
	
	public final static int P1_START_X = 100; public final static int P1_START_Y = 300;
	public final static int P2_START_X = 1000; public final static int P2_START_Y = 300;
	public final static int P3_START_X = 400; public final static int P3_START_Y = 300;
	public final static int P4_START_X = 700; public final static int P4_START_Y = 300;
	
	private Image backgroundImage;
	private Image jungle = new Image(getClass().getResource("/resources/images/background/game/jungle.png").toExternalForm());
	private Image desert = new Image(getClass().getResource("/resources/images/background/game/desert.png").toExternalForm());
	private Image mountain = new Image(getClass().getResource("/resources/images/background/game/mountain.png").toExternalForm());
	private Image cityClean = new Image(getClass().getResource("/resources/images/background/game/cityClean.png").toExternalForm());
	private Image cityDirty = new Image(getClass().getResource("/resources/images/background/game/cityDirty.png").toExternalForm());
	private final Font pixelFont = Font.loadFont(getClass().getResourceAsStream("/resources/font/pixelFont.ttf"), 70); 
	
	private boolean[] isKeyReleased = new boolean[]{true, true, true, true};
	private boolean disableKeys = false;

	public static volatile int curRound = 0; 	
	
	private static final long DOUBLE_TAP_THRESHOLD = 300;
	private static final long DASH_COOLDOWN = 300;  
	
	private long[] lastKeyPressTime = new long[4];
	private long[] lastLeftDashTime = new long[4];
	private long[] lastRightDashTime = new long[4];
    private KeyCode[] prevCode = new KeyCode[4];
    
    @SuppressWarnings("unchecked")
	private List<KeyCode>[] keyBinds = new List[]{
    	KeyBinds.P1_KEYS, KeyBinds.P2_KEYS, KeyBinds.P3_KEYS, KeyBinds.P4_KEYS
    };
	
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
			String p2, String p3, String p4, String bg, boolean startGame, MediaPlayer mediaPlayer) {
		this.mediaPlayer = mediaPlayer;
		this.gc = gc;
    	this.stage = stage;
    	this.scene = scene;
    	this.bg = bg;
    	setBg(bg);
    	
    	players[0] = new Player(P1_START_X, P1_START_Y, p1, 1);
    	players[1] = new Player(P2_START_X, P2_START_Y, p2, 2);
    	players[2] = new Player(P3_START_X, P3_START_Y, p3, 3);
    	players[3] = new Player(P4_START_X, P4_START_Y, p4, 4);
    
    	// create thread for each plater
    	for(int i=0; i<4; i++) {
    	    playerThreads[i] = new Thread(players[i]);
    	}
        
        this.startTime = System.nanoTime(); 
        
        this.handleKeyPressEvent();
        
        // check is user is not host. if not host, call the applyGameState to properly
        // update the game for the client side
        if (NetworkManager.isMultiplayer && !NetworkManager.isHost) {
            NetworkManager.onGameStateReceived = this::applyGameState;
        }
	}
	
	public void startPlayerThreads() {
		for(int i=0; i<4; i++) {
		    playerThreads[i].start();
		}
	}
	
	private void setBg(String bg) {
		switch (bg) {
		case "mountain": backgroundImage = mountain; break;
		case "cityDirty": backgroundImage = cityDirty; break;
		case "desert": backgroundImage = desert; break;
		case "cityClean": backgroundImage = cityClean; break;
		case "jungle": backgroundImage = jungle; break;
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

            	for(int i=0; i<4; i++) {
            	    if(keyBinds[i].contains(code)) {
            	        prevCode[i] = code;
            	    }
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
				
				for(int i=0; i<4; i++) {
            	    if(keyBinds[i].contains(code)) {
            	        isKeyReleased[i] = true;
            	    }
            	}
			}
		});
    }

    private void doubleTapDash(KeyCode code) {
        long currentTime = System.currentTimeMillis();

        for(int p=0; p<4; p++) {
            if (keyBinds[p].contains(code)) {
                KeyCode rightKey = keyBinds[p].get(1); // MOVE_RIGHT
                KeyCode leftKey = keyBinds[p].get(0);  // MOVE_LEFT
                
                if (code == rightKey) { 
                    if (isKeyReleased[p] && currentTime - lastRightDashTime[p] >= DASH_COOLDOWN 
                            && code == prevCode[p] && currentTime - lastKeyPressTime[p] <= DOUBLE_TAP_THRESHOLD) {
                        players[p].dashRight();
                        lastRightDashTime[p] = currentTime;
                    }
                } else if (code == leftKey) { 
                    if (isKeyReleased[p] && currentTime - lastLeftDashTime[p] >= DASH_COOLDOWN 
                            && code == prevCode[p] && currentTime - lastKeyPressTime[p] <= DOUBLE_TAP_THRESHOLD) {
                        players[p].dashLeft();
                        lastLeftDashTime[p] = currentTime;
                    }
                }
                lastKeyPressTime[p] = currentTime;
                prevCode[p] = code;
                isKeyReleased[p] = false; 
            }
        }
    }
  
	private void updateWalk() {
	    for(int p=0; p<4; p++) {
	        KeyCode left = keyBinds[p].get(0);
	        KeyCode right = keyBinds[p].get(1);
	        KeyCode block = keyBinds[p].get(4);
	        
	        if (activeKeys.contains(right) && !activeKeys.contains(left)) {
                if(players[p].playerHitBox != null && players[p].playerHitBox.getMaxX() > Menu.WINDOW_WIDTH && activeKeys.contains(right)) { 
                    players[p].moveRight(0);
                } else {
                    players[p].moveRight(player_move_spd); 
                }
            } 
            else if (activeKeys.contains(left) && !activeKeys.contains(right)) {
                if(players[p].playerHitBox != null && players[p].playerHitBox.getMinX() < 0 && activeKeys.contains(left)) { 
                    players[p].moveLeft(0);
                } else {
                    players[p].moveLeft(player_move_spd);
                }
            } else if (!activeKeys.contains(block)) {
                players[p].idle(); 
            }
	    }
	}
	
	private void updateBlock() {
	    for(int p=0; p<4; p++) {
	        if(activeKeys.contains(keyBinds[p].get(4))) {
	            players[p].block();
	        } else {
	            players[p].releaseBlockKey();
	        }
	    }
	}
	
	private void updateBasicAttk() {
		long currentTime = System.nanoTime();
		for(int p=0; p<4; p++) {
		    if(activeKeys.contains(keyBinds[p].get(2))) {
                players[p].basicAttk();
                players[p].setStartAttackTime(currentTime);
            }
		}
	}
	
	private void updateHeavyAttk() {
		long currentTime = System.nanoTime();
		for(int p=0; p<4; p++) {
		    if(activeKeys.contains(keyBinds[p].get(3))) {
                players[p].heavyAttk();
                players[p].setStartAttackTime(currentTime);
            }
		}
	}

	private void checkWalkCollision() {
	    // Players are allowed to walk past each other without jittering,
	    // so displacement logic (addX) has been removed.
	}
	
	private void checkAttackCollision() {
	    for(int i=0; i<4; i++) {
	        for(int j=0; j<4; j++) {
	            if(i == j) continue;
	            if(players[i].playerAttackBox != null && players[j].playerHitBox != null) {
	                if(players[i].playerAttackBox.intersects(players[j].playerHitBox)) {
                        if(!players[j].getIsBlock()) {
                            boolean attackerIsOnLeft = players[i].getX() < players[j].getX();
                            if(players[i].getIsBasic()) {
                                players[j].hurt(1, attackerIsOnLeft);
                            } else if(players[i].getIsHeavy()) {
                                players[j].hurt(2, attackerIsOnLeft);
                            }
                        }
                    }
	            }
	        }
	    }
	}
	
	private void dashCollisions() {
//	    for(int i=0; i<4; i++) {
//            for(int j=i+1; j<4; j++) {
//                if(players[i].playerHitBox == null || players[j].playerHitBox == null) continue;
//                if(players[i].playerHitBox.intersects(players[j].playerHitBox) &&
//                   !players[i].getIsBasic() && !players[i].getIsHeavy() && 
//                   !players[j].getIsBasic() && !players[j].getIsHeavy() && 
//                   players[i].getIsDash() && players[j].getIsDash()){
//                    players[i].addX((int) +(players[j].playerHitBox.getMinX() - players[i].playerHitBox.getMaxX()) + 6);
//                    players[j].addX((int) -(players[j].playerHitBox.getMinX() - players[i].playerHitBox.getMaxX()) + 6);
//                }
//            }
//        }
	}
		
	private void checkLives(long time) {
	    int aliveCount = 0;
	    Player lastAlive = null;
        for(int i=0; i<4; i++) {
            if(players[i].getLives() > 0) {
                aliveCount++;
                lastAlive = players[i];
            }
        }
        
        if (aliveCount <= 1 || time == -1) {
            disableKeys = true;
            activeKeys.clear();
            
            boolean allReady = true;
            for(int i=0; i<4; i++) {
                if(players[i].getLives() <= 0 && !players[i].getFinishedDeath()) {
                    if(!players[i].getIsHurt()) players[i].death();
                    allReady = false;
                } else if (players[i].getLives() > 0 && !players[i].getFinishedWin()) {
                    if(!players[i].getIsHurt()) players[i].win();
                    allReady = false;
                }
            }
            if(allReady) {
                for(int i=0; i<4; i++) {
                    players[i].setFinishedDeath(false);
                    players[i].setFinishedWin(false);
                }
                if (lastAlive != null) lastAlive.setWinRounds(lastAlive.getWinRounds() + 1);
                nextRound();
            }
        }
	}
	
	private Player getWinner() {
	    Player w = null;
	    int max = 0;
	    for(int i=0; i<4; i++) {
	        if(players[i].getWinRounds() > max) {
	            max = players[i].getWinRounds();
	            w = players[i];
	        }
	    }
	    return w;
	}
	
	private void endGame() {
		this.stop(); 
		Player.runningStatus(false);
		
		try {
		    for(int i=0; i<4; i++) {
                playerThreads[i].join();
            }
		} catch(Exception e) {};
		
		winner = getWinner();
		
		this.mediaPlayer.stop(); 
		GameOver gameOver = new GameOver(winner, this.stage, bg);
		this.stage.setScene(gameOver.getScene());
		
		for(int i=0; i<4; i++) {
            players[i].setWinRounds(0);
        }
		curRound = 0;
		Player.runningStatus(true);
		GameTimer.activeKeys.clear();
	}
	
	private void nextRound(){
		this.startTime = System.nanoTime();
		curRound ++;

		players[0].setX(P1_START_X);
		players[1].setX(P2_START_X);
		players[2].setX(P3_START_X);
		players[3].setX(P4_START_X);
		
		for(int i=0; i<4; i++) {
            players[i].initialLives();
        }
		
		disableKeys = false;
		
		boolean gameEnd = (curRound == 3);
		for(int i=0; i<4; i++) {
		    if (players[i].getWinRounds() == 2) gameEnd = true;
		}
		
		if(gameEnd) {
			endGame();
		}
	}	

	private void updatePlayers() {		
	    if (!disableKeys) {
            this.updateBlock();	   
            checkWalkCollision();
            // host will calculate collisions
            if (!NetworkManager.isMultiplayer || NetworkManager.isHost) {
                checkAttackCollision();
            }
            dashCollisions(); 
            this.updateWalk();
            this.updateBasicAttk();
            this.updateHeavyAttk();
	    }
	    
	    if (!NetworkManager.isMultiplayer || NetworkManager.isHost) {
	        checkLives(1);
	    }
	    
	    for(int i=0; i<4; i++) {
            players[i].updatePlayer();
            players[i].updateHitBox();
            players[i].updateAttackBox();
        }	    
        
        // if player is host, broadcast the game state
        if (NetworkManager.isMultiplayer && NetworkManager.isHost) {
            byte[] state = buildGameState();
            NetworkManager.broadcastGameState(state);
        }
	}
	
	private byte[] buildGameState() {
		// compress the state of all 4 players into a byte array
        ByteBuffer buf = ByteBuffer.allocate(4 * 7 * 4); // 4 players * 7 vars * 4 bytes = 112 bytes
        for(int i=0; i<4; i++) {
            buf.putInt((int)players[i].getX());
            buf.putInt((int)players[i].getY());
            buf.putInt(players[i].getLives());
            buf.putInt(players[i].getIsHurt() ? 1 : 0);
            buf.putInt(players[i].getIsDeath() ? 1 : 0);
            buf.putInt(players[i].getIsWin() ? 1 : 0);
            buf.putInt(players[i].getWinRounds());
        }
        return buf.array();
    }
    
    private void applyGameState(byte[] data) {
    	// forces the client to match the data sent by host to the game state
        if (data.length < 112) return;
        Platform.runLater(() -> {
            ByteBuffer buf = ByteBuffer.wrap(data);
            for(int i=0; i<4; i++) {
                players[i].setX(buf.getInt());
                players[i].setY(buf.getInt());
                int lives = buf.getInt();
                boolean isHurt = buf.getInt() == 1;
                boolean isDeath = buf.getInt() == 1;
                boolean isWin = buf.getInt() == 1;
                int winRounds = buf.getInt();
                
                players[i].setLivesExact(lives);
                players[i].setWinRounds(winRounds);
                
                if (isHurt && !players[i].getIsHurt()) {
                    players[i].clientHurt();
                }
                if (isDeath && !players[i].getIsDeath()) {
                    players[i].death();
                }
                if (isWin && !players[i].getIsWin()) {
                    players[i].win();
                }
            }
        });
    }
	
	private void renderHealth() {		
        double frameWidth = healthBarSheet.getFrameWidth();
        double frameHeight = healthBarSheet.getFrameHeight();
	
        // P1 Top Left
        gc.save(); 
        gc.scale(1, 1); 
		gc.drawImage(healthBarSheet.getImage(), (10-players[0].getLives()) * frameWidth, 0, frameWidth, frameHeight, -96, HP_Y_TOP, 768, 384);
		gc.restore();
		drawRound(players[0].getWinRounds(), -24, -100);
		
		// P2 Top Right (Flipped)
		gc.save(); 
		gc.scale(-1, 1); 
		gc.drawImage(healthBarSheet.getImage(), (10-players[1].getLives()) * frameWidth, 0, frameWidth, frameHeight, -1350, HP_Y_TOP, 768, 384);	
		gc.restore();
		drawRound(players[1].getWinRounds(), 800, -100);
		
		// P3 Bottom Left
        gc.save(); 
        gc.scale(1, 1); 
		gc.drawImage(healthBarSheet.getImage(), (10-players[2].getLives()) * frameWidth, 0, frameWidth, frameHeight, -96, HP_Y_BOT, 768, 384);
		gc.restore();
		drawRound(players[2].getWinRounds(), -24, 436);
		
		// P4 Bottom Right (Flipped)
		gc.save(); 
		gc.scale(-1, 1); 
		gc.drawImage(healthBarSheet.getImage(), (10-players[3].getLives()) * frameWidth, 0, frameWidth, frameHeight, -1350, HP_Y_BOT, 768, 384);	
		gc.restore();
		drawRound(players[3].getWinRounds(), 800, 436);
	}
	
	private void drawRound(int rounds, int x, int y) {
	    if(rounds == 0) gc.drawImage(round0, x, y);
	    else if(rounds == 1) gc.drawImage(round1, x, y);
	    else gc.drawImage(round2, x, y);
	}
	
	private long countDownTime(long target) {
		long now = System.nanoTime();
		long currentSec = TimeUnit.NANOSECONDS.toSeconds(now); 
		long startSec = TimeUnit.NANOSECONDS.toSeconds(this.startTime); 
		long elapsedTime = currentSec - startSec;
		return (target-elapsedTime);
	}
	
	private void renderTime() {
		long twoMinutesInSec = TimeUnit.MINUTES.toSeconds(2);
		
		long timeLeft = countDownTime(twoMinutesInSec);
		gc.setFont(pixelFont);  
		gc.setFill(Color.WHITE);  
		if(timeLeft >= 100) {
			gc.fillText(""+timeLeft, 576, 104); 
		}
		else if(timeLeft <= 99 && timeLeft >= 10) {
			gc.fillText(""+timeLeft, 600, 104); 
		}
		else if(timeLeft >= 0){
			gc.fillText(""+timeLeft, 624, 104); 
		}
		if(timeLeft <= -1) {
			if (!NetworkManager.isMultiplayer || NetworkManager.isHost) {
			    checkLives(-1);
			}
		}
	}
	
	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(this.backgroundImage, 0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		
		for(int i=0; i<4; i++) {
		    players[i].render(gc);
		}

		renderHealth();
		renderTime();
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