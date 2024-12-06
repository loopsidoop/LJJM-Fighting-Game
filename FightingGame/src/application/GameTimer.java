package application;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class GameTimer extends AnimationTimer{
	
	private GraphicsContext gc;
	private Stage stage;
	private Scene scene;
	
	public static Set<KeyCode> activeKeys = Collections.synchronizedSet(new HashSet<>());
	
	private static final long FRAME_DURATION = 1000 / 24;
    
	public static int player_move_spd = 10;

    private long lastFrameTime = 0;
	
	private Player playerOne;
	private Player playerTwo;
	private Thread playerOneThread;
	private Thread playerTwoThread;
	
	public final static int P1_START_X = 100;
	public final static int P1_START_Y = 300;
	public final static int P2_START_X = 400;
	public final static int P2_START_Y = 300;
	
	private Image backgroundImage = new Image(getClass().getResource("/bgImage/jungle.png").toExternalForm()); // get image



	public GameTimer(GraphicsContext gc, Scene scene, Stage stage) {
		this.gc = gc;
    	this.stage = stage;
    	this.scene = scene;
    
    	
    	this.playerOne = new Player(P1_START_X, P1_START_Y, "boxer", true);
    	this.playerTwo = new Player(P2_START_X, P2_START_Y, "boxer", false);
    
    	
    	this.playerOneThread = new Thread(playerOne);
        this.playerTwoThread = new Thread(playerTwo);
	}

	public void startPlayerThreads() {
		playerOneThread.start();
        playerTwoThread.start();
	}
	
	// LISTENS AND HANDLES THE KEY PRESS EVENTS
	private void handleKeyPressEvent() {
		// on keyboard press, add it to activeKeys
		this.scene.setOnKeyPressed(new EventHandler<KeyEvent>(){
			public void handle(KeyEvent e){
            	KeyCode code = e.getCode();
            	activeKeys.add(code);
			}
		}
	);
		// on keyboard release, remove it from active keys
		this.scene.setOnKeyReleased(new EventHandler<KeyEvent>(){
			public void handle(KeyEvent e){
				KeyCode code = e.getCode();
				activeKeys.remove(code);
			}
		});
    }
	
	private void updateWalk() {
		// playerOne Move sets
		// LEFT AND RIGHT
		if (activeKeys.contains(KeyCode.D) && !activeKeys.contains(KeyCode.A)) {
			playerOne.moveRight(); // ensures moving right without moving left
	    } 
		else if (activeKeys.contains(KeyCode.A) && !activeKeys.contains(KeyCode.D)) {
			playerOne.moveLeft(); // ensures moving left without moving right
	    } else playerOne.idle(); // it means neither or both keys are pressed, so stop moving
		
		// BLUE CAR MOVE SETS
	    // LEFT AND RIGHT
	    if (activeKeys.contains(KeyCode.RIGHT) && !activeKeys.contains(KeyCode.LEFT)) {
	    	playerTwo.moveRight(); // ensures moving right without moving left
	    } 
	    else if (activeKeys.contains(KeyCode.LEFT) && !activeKeys.contains(KeyCode.RIGHT)) {
	    	playerTwo.moveLeft(); // ensures moving left without moving right
	    } else playerTwo.idle(); // it means neither or both keys are pressed, so stop moving
	    

	}
	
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

	
	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(this.backgroundImage, 0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		playerOne.render(gc);
		playerTwo.render(gc);
		
//		gc.setStroke(Color.BLACK);
//		gc.strokeRect(playerOne.getX(), playerOne.getY(), playerOne.currentFrame.getWidth(), playerOne.currentFrame.getHeight());
		gc.setLineWidth(5);
		
		// PLAYER ONE---------------
		
		if(!playerOne.getIsBasic() && !playerOne.getIsHeavy()) {
			gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 136, 240); // player model
		}
		
		if((playerOne.getFrameIndex() == 3 || playerOne.getFrameIndex() == 4 || 
				playerOne.getFrameIndex() == 5) && (playerOne.getIsBasic())) {
			gc.strokeRect(playerOne.getX()+240, playerOne.getY()+168, 120, 32); // attack hit box
			gc.strokeRect(playerOne.getX()+104, playerOne.getY()+80, 136, 240); // player model
		}
		
		// model box
		if(playerOne.getIsHeavy() && (playerOne.getFrameIndex()<= 4)) {
			gc.strokeRect(playerOne.getX()+152, playerOne.getY()+80, 136, 240); // player model;
		}
		else if(playerOne.getIsHeavy() && (playerOne.getFrameIndex()>= 5 && playerOne.getFrameIndex() <= 11)) {
			gc.strokeRect(playerOne.getX()+256, playerOne.getY()+80, 192, 240);
			if(playerOne.getFrameIndex() >= 5 && playerOne.getFrameIndex() <= 9) {
				gc.setStroke(Color.CRIMSON);
				gc.strokeRect(playerOne.getX()+440, playerOne.getY()+200, 72, 40); // attack hit box
			}
		}
		else if (playerOne.getIsHeavy() && (playerOne.getFrameIndex() == 12 || playerOne.getFrameIndex() == 13)) {
			gc.strokeRect(playerOne.getX()+256, playerOne.getY()+80, 88, 240);
		}
		else if(playerOne.getIsHeavy() && (playerOne.getFrameIndex() >= 14)){
			gc.strokeRect(playerOne.getX()+152, playerOne.getY()+80, 112, 240);
		}
		// ------------------
		
		
		gc.setStroke(Color.RED);
		gc.strokeRect(playerTwo.getX()+144, playerTwo.getY()+80, 136, 240);	// looking left
		
		gc.setStroke(Color.RED);
		if((playerTwo.getFrameIndex() == 3 || playerTwo.getFrameIndex() == 4 || 
				playerTwo.getFrameIndex() == 5) && (playerTwo.getIsBasic())) {
			gc.strokeRect(playerTwo.getX()+24, playerTwo.getY()+168, 56, 32);	
		}
		
	
	}
	
	public void checkWalkCollision() {
		if(playerOne.playerHitBox.intersects(playerTwo.playerHitBox)) {
			player_move_spd = 0;
			if(!playerOne.getFlipped()) { // nasa left side si player one;
				if(activeKeys.contains(KeyCode.A) && !activeKeys.contains(KeyCode.D)) {
					player_move_spd = 10;
				}
				else if(activeKeys.contains(KeyCode.RIGHT) && !activeKeys.contains(KeyCode.LEFT)) {
					player_move_spd = 10;
				}
				else if(activeKeys.contains(KeyCode.D) && activeKeys.contains(KeyCode.RIGHT)) {
					player_move_spd = 0;
				}
			}
		}
	}
	
	public void checkAttackCollision() {
		if(playerOne.playerAttackBox.intersects(playerTwo.playerHitBox)) {
			System.out.println("Player One hits Player Two!");
		}
		if(playerTwo.playerAttackBox.intersects(playerOne.playerHitBox)) {
			System.out.println("Player Two hits Player One!");
		}
//		System.out.println("P1: "+ playerOne.getIsFirstAttack());
//		System.out.println("P2: "+playerTwo.getIsFirstAttack());
		if(playerOne.playerAttackBox.intersects(playerTwo.playerAttackBox)) {
			if(playerOne.getStartAttackTime() < playerTwo.getStartAttackTime()) {
				System.out.println("Player Two Hits first");
			}
			else if (playerTwo.getStartAttackTime() < playerOne.getStartAttackTime()) {
				System.out.println("Player One Hits first");
			}
			else System.out.println("PARRY");
		}
	}
	
	
	private void updatePlayers() {
		// CHECK FOR MOVE LEFT AND RIGHT
		this.updateWalk();
	    
	    // CHECK FOR BASIC ATTACK AND HEAVY ATTACK
	    this.updateBasicAttk();
	    this.updateHeavyAttk();

    	playerOne.updatePlayer();
	    playerTwo.updatePlayer();
	    
//	    playerOne.updateHitBox();
//	    playerTwo.updateHitBox();
	    
//	    playerOne.updateAttackBox();
//	    playerTwo.updateAttackBox();
	    

	    
	}
	
	@Override
	public void handle(long now) {   
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
//			this.checkWalkCollision(); // for walking collisions
//			this.checkAttackCollision();
			
//			System.out.println(activeKeys);
			this.handleKeyPressEvent();
			updatePlayers();
			render();
			lastFrameTime = now;			
		}
	
	}

}
