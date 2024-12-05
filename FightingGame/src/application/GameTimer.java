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
    
	public static int player_move_spd = 15;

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
//	
	private final String boxerIdlePath = "/player/BoxerIdle.png";
	private final String knightIdlePath = "/player/KnightIdle.png";


	public GameTimer(GraphicsContext gc, Scene scene, Stage stage) {
		this.gc = gc;
    	this.stage = stage;
    	this.scene = scene;
    
    	
    	this.playerOne = new Player(P1_START_X, P1_START_Y, "knight", false);
    	this.playerTwo = new Player(P2_START_X, P2_START_Y, "boxer", true);
    
    	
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
	
	private void update() {
		// RED CAR MOVE SETS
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
//	    
	    playerOne.update();
	    playerTwo.update();
	    
	    playerOne.updateHitBox();
	    playerTwo.updateHitBox();
	    
	  
//	    System.out.println("width frame: "+playerOne.currentFrame.getWidth());
//	    System.out.println("x : "+playerOne.getX());
	    
	}
	
	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		gc.drawImage(this.backgroundImage, 0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		playerOne.render(gc);
		playerTwo.render(gc);
		
//		gc.setStroke(Color.BLACK);
//		gc.strokeRect(playerOne.getX(), playerOne.getY(), playerOne.currentFrame.getWidth(), playerOne.currentFrame.getHeight());
		gc.setStroke(Color.RED);
		gc.strokeRect(playerOne.getX()+112, playerOne.getY()+80, 136, 240);
		
		gc.setStroke(Color.RED);
		gc.strokeRect(playerTwo.getX()+136, playerTwo.getY()+80, 136, 240);
		
		
		
	}
	
	@Override
	public void handle(long now) {   
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			this.handleKeyPressEvent();
			update();
			render();
			lastFrameTime = now;
			System.out.println("Player 1: "+playerOne.getX());
			System.out.println("Player 2: "+playerTwo.getX());
			System.out.println(activeKeys);
			// check intersect
			if(playerOne.playerHitBox.intersects(playerTwo.playerHitBox)) {
				if(!playerOne.getFlipped()) { // nasa left side;
					if(activeKeys.contains(KeyCode.A) || (activeKeys.contains(KeyCode.LEFT) && (this.playerTwo.getX()-this.playerOne.getY()<=115))) {
						player_move_spd = 15;
					}
//					else if(playerTwo.isWalkingRight() && !playerOne.isWalkingRight()) {
//						player_move_spd = 15;
//					}
					else player_move_spd = 0;
				}
				System.out.println("intersect");
			}
			else {
				System.out.println("no");
			}
			
		}
	
	}

}
