package application;

import java.util.Set;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.shape.Rectangle;

public class Player  implements Runnable {

	private double x, y;
    private int frameIndex = 0;
    private long lastUpdateTime = 0;
    
    private static final long FRAME_DURATION = 1000 / 24; 
    
    private enum State {IDLE, WALK_LEFT, WALK_RIGHT, BASIC, STRONG}
    private State state = State.IDLE;

//    private SpriteSheet idleSheet;
    
//    private final SpriteSheet boxerIdleSheet = new SpriteSheet("/player/BoxerIdle.png", 14, 384, 384);
//    private final SpriteSheet boxerWalkLeftSheet = new SpriteSheet("/player/walkleft.png", 8, 384, 384);
//    private final SpriteSheet boxerWalkRightSheet = new SpriteSheet("/player/walkright.png", 8, 384, 384);
//    private final SpriteSheet knightIdleSheet = new SpriteSheet("/player/KnightIdle.png", 14, 384, 384);
//    private final SpriteSheet knightWalkLeftSheet = new SpriteSheet("/player/walkleft.png", 8, 384, 384);
//    private final SpriteSheet knightWalkRightSheet = new SpriteSheet("/player/walkright.png", 8, 384, 384);
    
    private SpriteSheet idleSheet;
    private SpriteSheet walkLeftSheet;
    private SpriteSheet walkRightSheet;
    private SpriteSheet basicAttkSheet;
    
    public Rectangle2D playerHitBox;
    
    private boolean isFlipped;

	private String charImageFilePath;
	
	public Image currentFrame;

	private boolean isBasic = false;
    private boolean canBasic = true;

    public Player(double x, double y, String character, boolean isPlayer2) {
        this.x = x;
        this.y = y;
        this.isFlipped = isPlayer2; // means you're player two, flip the sprite
        
        // character select
        if(character == "boxer") {
        	this.idleSheet = new SpriteSheet(this.x, this.y,"/player/BoxerIdle.png", 14, 384, 384);
        	this.walkLeftSheet = new SpriteSheet(this.x, this.y,"/player/walkleft.png", 8, 384, 384);;
        	this.walkRightSheet = new SpriteSheet(this.x, this.y, "/player/walkright.png", 8, 384, 384);
        	this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/player/BoxerBasic.png", 10, 384, 384);
        }
        else {
        	this.idleSheet = new SpriteSheet(this.x, this.y, "/player/KnightIdle.png", 14, 384, 384);
        	this.walkLeftSheet = new SpriteSheet(this.x, this.y, "/player/walkleft.png", 8, 384, 384);
        	this.walkRightSheet = new SpriteSheet(this.x, this.y,"/player/walkright.png", 8, 384, 384);
        	this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/player/KnightBasic.png", 6, 512, 384);
        }
        
        updateCurrentFrame(); // get the overall frame image (why not)
        updateHitBox(); // get (initialize in this case) hitbox
        
    }
    
    public double getX() {
    	return this.x;
    }
    public double getY() {
    	return this.y;
    }
    
    public boolean getFlipped() {
    	return this.isFlipped;
    }
    
    public boolean getCanBasic() {
    	return this.canBasic;
    }
   
    public void updateCurrentFrame() {
    	SpriteSheet sheet = getCurrentSheet();
		WritableImage frame = new WritableImage(
		        sheet.getImage().getPixelReader(), // Source image's pixel reader
		        (int) (frameIndex * sheet.getFrameWidth()),	// x-coordinate of the frame
		        0,                                // y-coordinate (assuming one row of sprites)
		        (int) sheet.getFrameWidth(),                 // Width of the frame
		        (int) sheet.getFrameHeight()                 // Height of the frame
		    ); 
		this.currentFrame = frame;
    }
    
	public void updateHitBox() {
		if(isFlipped) {
			this.playerHitBox = new Rectangle2D(this.x+136, this.y+80, 136, 240);
		}else this.playerHitBox = new Rectangle2D(this.x+112, this.y+80, 136, 240);
	}


	@Override
	public void run() {
		this.updatePlayer();
	}
	
	// change states
	public void idle() {
		if(!this.isBasic) { // can't idle during an attaack animation
			state = State.IDLE;
		}
    }
	
	public void moveLeft() {
		if(!this.isBasic) {
			state = State.WALK_LEFT;
	        x -= GameTimer.player_move_spd;
		}
        
    }

    public void moveRight() {
    	if(!this.isBasic) {
            state = State.WALK_RIGHT;
            x += GameTimer.player_move_spd;
    	}

    }
    
    public void basicAttk() {
    	if(!this.isBasic) {
    		this.isBasic = true;
        	this.canBasic = false;
        	frameIndex = 0;
            state = State.BASIC;
    	}
    }
    
	
	public void updatePlayer() {
        long now = System.currentTimeMillis();
		if (now - lastUpdateTime > FRAME_DURATION) {
        	SpriteSheet sheet = getCurrentSheet();
        	// check if doing basic or special attack
        	if(this.isBasic) { // in the middle of a basic attack
        		if (frameIndex+1 < sheet.getFrameCount()) {
            		frameIndex++;
            	} 
        		else { // basic animation is finished
            		isBasic = false; 
            		canBasic= true;
//            		frameIndex = 0; // reset frameIndex so other animations can use it
            	}
        	}
        	else {
        		frameIndex = (frameIndex + 1) % sheet.getFrameCount();  
        	}    	
            lastUpdateTime = now;
        }
    }
	
	public void render(GraphicsContext gc) {
        SpriteSheet sheet = getCurrentSheet();
        double frameWidth = sheet.getFrameWidth();
        double frameHeight = sheet.getFrameHeight();

        double drawX = x; 
        double scaleX = 1;
        
        // we flip the image if you're player two
        if (this.isFlipped == true && this.state != State.WALK_LEFT && this.state != State.WALK_RIGHT) { // player 2
        	scaleX = -1; 
        	drawX = x + frameWidth;
        }

        gc.save(); 
        gc.scale(scaleX, 1); 
        gc.drawImage(sheet.getImage(),
                frameIndex * frameWidth, 0,
                frameWidth, frameHeight,
                drawX * scaleX, y, 
                frameWidth, frameHeight);

        // update current frame and hitbox
        updateCurrentFrame();
        updateHitBox();
        
        gc.restore();
    }

	private SpriteSheet getCurrentSheet() {
        switch (state) {
        case WALK_LEFT: return walkLeftSheet;
        case WALK_RIGHT: return walkRightSheet;
        case BASIC: return basicAttkSheet;
        default: return this.idleSheet;
        }
	}


}
