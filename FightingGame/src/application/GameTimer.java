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
import javafx.stage.Stage;

public class GameTimer extends AnimationTimer{
	
	private GraphicsContext gc;
	private Stage stage;
	private Scene scene;
	
	public static Set<KeyCode> activeKeys = Collections.synchronizedSet(new HashSet<>());
	
	private static final long FRAME_DURATION = 1000 / 24;
    

    private long lastFrameTime = 0;
	
	private Player playerOne;
	private Player playerTwo;
	private Thread playerOneThread;
	private Thread playerTwoThread;
	
	public final static int P1_START_X = 100;
	public final static int P1_START_Y = 100;
	public final static int P2_START_X = 400;
	public final static int P2_START_Y = 100;
	
	private Image backgroundImage = new Image(getClass().getResource("/bgImage/jungle.png").toExternalForm()); // get image
	
	private final String boxerIdlePath = getClass().getResource("/player/BoxerIdle.png").toExternalForm();
	private final String knightIdlePath = getClass().getResource("/player/KnightIdle.png").toExternalForm();
	
	private final SpriteSheet boxerIdle = new SpriteSheet(boxerIdlePath, 8, 384, 384);
	private final SpriteSheet knightIdle = new SpriteSheet(knightIdlePath, 8, 384, 384);

	public GameTimer(GraphicsContext gc, Scene scene, Stage stage) {
		this.gc = gc;
    	this.stage = stage;
    	this.scene = scene;
    	
 
    	
//    	this.playerOne = new Player(P1_START_X, P1_START_Y, this.boxerIdle, false);
//    	this.playerTwo = new Player(P2_START_X, P2_START_Y, this.knightIdle, true);
    	
    	this.playerOne = new Player(P1_START_X, P1_START_Y, false);
    	this.playerTwo = new Player(P2_START_X, P2_START_Y, true);
    	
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
	    
	    playerOne.update();
	    playerTwo.update();
	}
	
	private void render() {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
		playerOne.render(gc);
		playerTwo.render(gc);
	}
	
	@Override
	public void handle(long now) {
		gc.clearRect(0, 0, Menu.WINDOW_WIDTH,Menu.WINDOW_HEIGHT);
        
        gc.drawImage(backgroundImage, 0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        
        
		this.handleKeyPressEvent();
		
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			update();
			render();
			lastFrameTime = now;
		}
	}

}
