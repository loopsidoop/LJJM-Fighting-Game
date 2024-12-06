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
    
    private enum State {IDLE, WALK_LEFT, WALK_RIGHT, BASIC,HEAVY, HEAVY_1, HEAVY_2}
    private State state = State.IDLE;
    
    private SpriteSheet idleSheet;
    private SpriteSheet walkLeftSheet;
    private SpriteSheet walkRightSheet;
    private SpriteSheet basicAttkSheet;
    private SpriteSheet heavyAttkSheetFirst;
    private SpriteSheet heavyAttkSheetSecond;
    
    
    public Rectangle2D playerHitBox;
    public Rectangle2D playerAttackBox;
    
    public Rectangle2D player2ndHitBox;
    public Rectangle2D playerKnightAttackBox;
    
    private int basicAttkXSize;
    private int basicAttkYSize;
    private int basicAttkXFrameDistRight;
    private int basicAttkXFrameDistLeft;
    private int basicAttkYFrameDist;
    
    
    
    private boolean isFlipped;

	private String charImageFilePath;
	
	public Image currentFrame;

	private boolean isBasic = false;
    private boolean canBasic = true;
    private boolean isHeavy = false;
    private boolean canHeavy = true;
    
    private boolean HeavyState = false;
    
    // for the player hitbox
    private final int PLAYER_X_FRAME_DIST_LEFT = 144; // looking to the left
    private final int PLAYER_X_FRAME_DIST_RIGHT = 104; // looking to the right
    private final int PLAYER_Y_FRAME_DIST = 80;
    
    
    private final int PLAYER_X_SIZE = 136;
    private final int PLAYER_Y_SIZE = 240;
    
	private String character;
	
	private Boolean whichPlayer;
	
	private long startAttackTime = 0;


    public Player(double x, double y, String character, boolean isPlayer1) {
        this.x = x;
        this.y = y;
        this.character = character;
        this.whichPlayer = isPlayer1; // true for player one, false for player 2
        this.isFlipped = !isPlayer1; // means you're player two, flip the sprite
        
        // character select
        if(character == "boxer") {
        	this.idleSheet = new SpriteSheet(this.x, this.y,"/player/BoxerIdle.png", 14, 384, 384);
        	this.walkLeftSheet = new SpriteSheet(this.x, this.y,"/player/walkleft.png", 8, 384, 384);
        	this.walkRightSheet = new SpriteSheet(this.x, this.y, "/player/walkright.png", 8, 384, 384);
        	this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/player/BoxerBasic.png", 10, 384, 384);
        	this.heavyAttkSheetFirst = new SpriteSheet(this.x, this.y, "/player/BoxerHeavyFirst.png", 9, 512, 384);
        	this.heavyAttkSheetSecond = new SpriteSheet(this.x, this.y, "/player/BoxerHeavySecond.png", 9, 512, 384);
        }
        else {
        	this.idleSheet = new SpriteSheet(this.x, this.y, "/player/KnightIdle.png", 14, 384, 384);
        	this.walkLeftSheet = new SpriteSheet(this.x, this.y, "/player/walkleft.png", 8, 384, 384);
        	this.walkRightSheet = new SpriteSheet(this.x, this.y,"/player/walkright.png", 8, 384, 384);
        	this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/player/KnightBasic.png", 6, 512, 384);
        }
        
//        updateCurrentFrame(); // get the overall frame image (why not)
//        updateHitBox(); // get (initialize in this case) hitbox
        
//        updateAttackBox(); // initialize the attackBox
        
        
    }
    
    // SETTERS AND GETTERS
    public double getX() {
    	return this.x;
    }
    public double getY() {
    	return this.y;
    }
    
    public int getFrameIndex() {
    	return this.frameIndex;
    }
    
    public boolean getFlipped() {
    	return this.isFlipped;
    }
    
    public boolean getIsBasic() {
    	return this.isBasic;
    }
    
    public boolean getCanBasic() {
    	return this.canBasic;
    }
    
    public boolean getIsHeavy() {
    	return this.isHeavy;
    }
  
    public boolean getCanHeavy() {
    	return this.canHeavy;
    }
    
    public long getStartAttackTime() {
    	return this.startAttackTime;
    }
    
    public void setStartAttackTime(long b) {
    	this.startAttackTime = b;
    }
    
    // UPDATING HIT AND ATTACK BOX
	public void updateHitBox() {
		if(isFlipped) { // looking to the left
			this.playerHitBox = new Rectangle2D(this.x+PLAYER_X_FRAME_DIST_LEFT, this.y+PLAYER_Y_FRAME_DIST, PLAYER_X_SIZE, PLAYER_Y_SIZE);
		}else this.playerHitBox = new Rectangle2D(this.x+PLAYER_X_FRAME_DIST_RIGHT, this.y+PLAYER_Y_FRAME_DIST, PLAYER_X_SIZE, PLAYER_Y_SIZE);
	}
    
    public void updateAttackBox() {
    	if(this.character == "boxer") {
    		if((frameIndex == 3 || frameIndex == 4 || frameIndex == 5) && (isBasic)) {
    			this.basicAttkXFrameDistRight = 304;
            	this.basicAttkXFrameDistLeft = 24;
            	this.basicAttkYFrameDist = 168;
            	
            	this.basicAttkXSize = 56;
            	this.basicAttkYSize = 32;
          
            	
            	if(isFlipped) { // looking to the left
            		this.playerAttackBox = new Rectangle2D(
            				this.x + basicAttkXFrameDistLeft, 
            				this.y+basicAttkYFrameDist,
            				basicAttkXSize,
            				basicAttkYSize);
            	}
            	else { // looking to the right
            		this.playerAttackBox = new Rectangle2D(
            				this.x + basicAttkXFrameDistRight, 
            				this.y+basicAttkYFrameDist,
            				basicAttkXSize,
            				basicAttkYSize);
            	}
    		}
    		else {
    			this.playerAttackBox = new Rectangle2D(0,0,0,0);
    		}
    		
        	
    	}
  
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
    
	@Override
	public void run() {
		this.updatePlayer();
	}
	
	// change states
	public void idle() {
		if(!isBasic && !isHeavy) { // can't idle during an attack animation
			state = State.IDLE;
			if(whichPlayer) { // player 1
				if(!GameTimer.activeKeys.contains(KeyBinds.P1_BASIC)) {
					canBasic = true; // you can do another basic attack
				}
				if(!GameTimer.activeKeys.contains(KeyBinds.P1_HEAVY)) {
					canHeavy = true; // you can do another heavy attack
				}
			}
			else { // player 2
				if(!GameTimer.activeKeys.contains(KeyBinds.P2_BASIC)) {
					canBasic = true; // you can do another basic attack
				}
				if(!GameTimer.activeKeys.contains(KeyBinds.P2_HEAVY)) {
					canHeavy = true; // you can do another heavy attack
				}
			}
		}
    }
	
	public void moveLeft() {
		if(!isBasic && !isHeavy) {
			state = State.WALK_LEFT;
	        x -= GameTimer.player_move_spd;
		}
        
    }

    public void moveRight() {
    	if(!isBasic && !isHeavy) {
            state = State.WALK_RIGHT;
            x += GameTimer.player_move_spd;
    	}

    }
    
    public void basicAttk() {
    	if(!isBasic && !isHeavy) {
    		isBasic = true; // we set to indicate you're attacking
    		canBasic = false; // you can't cut your basic attack by another basic attack
        	frameIndex = 0; // set to 0 to start the animation
            state = State.BASIC;
    	}
    }
    
    public void heavyAttk() {
		if(!isHeavy && !isBasic) {
    		isHeavy = true; // we set to indicate you're attacking
    		canHeavy = false; // you can't cut your basic attack by another basic attack
        	frameIndex = 0; // set to 0 to start the animation
        	state = State.HEAVY;
		}
    	
    }
    // =========================================
    public void basicAttackAnimation(SpriteSheet sheet) {
    	if (frameIndex+1 < sheet.getFrameCount()) {
    		frameIndex++;
    	} 
		else { // basic animation is finished
    		isBasic = false; 
    		if(whichPlayer == true) { // player one
        		if(GameTimer.activeKeys.contains(KeyBinds.P1_BASIC)) {
        			canBasic = false;
        		}
        		else canBasic = true;
    		}
    		if(whichPlayer == false) { // player 2
    			if(GameTimer.activeKeys.contains(KeyBinds.P2_BASIC)) {
        			canBasic = false;
        		}
        		else canBasic = true;
    		}
    	}
    }
    
    public void heavyAttackAnimation(SpriteSheet sheet) {
    	if (frameIndex+1 < sheet.getFrameCount()*2) {
    		frameIndex++;
    	} 
		else { // heavy animation is finished
    		isHeavy = false; 
    		if(whichPlayer == true) { // player 1
        		if(GameTimer.activeKeys.contains(KeyBinds.P1_HEAVY)) {
        			canHeavy = false;
        		}
        		else canHeavy = true;
    		}
    		if(whichPlayer == false) { // player 2
    			if(GameTimer.activeKeys.contains(KeyBinds.P2_HEAVY)) {
        			canHeavy = false;
        		}
        		else canHeavy = true;
    		}
    	}
    }
	
	public void updatePlayer() {
        long now = System.currentTimeMillis();
		if (now - lastUpdateTime > FRAME_DURATION) {
        	SpriteSheet sheet = getCurrentSheet();
        	// check if doing basic or special attack
        	if(isBasic && !isHeavy) { // do the basic attack animation
        		basicAttackAnimation(sheet);
        	}
        	else if (isHeavy && !isBasic) { // do the heavy attack animation
        		heavyAttackAnimation(sheet);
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
        if (isFlipped == true && state != State.WALK_LEFT && state != State.WALK_RIGHT) { // player 2
        	scaleX = -1; 
        	drawX = x + frameWidth;
        }

        gc.save(); 
        gc.scale(scaleX, 1); 
        if(state == State.HEAVY) { // this is for the animation for the heavy attack, since it is split into two
        	gc.drawImage(sheet.getImage(),
                    (frameIndex/2) * frameWidth, 0,
                    frameWidth, frameHeight,
                    drawX * scaleX, y, 
                    frameWidth, frameHeight);
        }
        else {
            gc.drawImage(sheet.getImage(),
                    (frameIndex) * frameWidth, 0,
                    frameWidth, frameHeight,
                    drawX * scaleX, y, 
                    frameWidth, frameHeight);
        }
  

        // update current frame and hitbox
//        updateCurrentFrame();
//        updateHitBox();
        
        gc.restore();
    }

	private SpriteSheet getCurrentSheet() {
        switch (state) {
        case WALK_LEFT: return this.walkLeftSheet;
        case WALK_RIGHT: return this.walkRightSheet;
        case BASIC: {
        	return this.basicAttkSheet;
        }
        case HEAVY:
        	if(frameIndex % 2 == 0) {
        		return this.heavyAttkSheetFirst;
        	}else {
        		return this.heavyAttkSheetSecond;
        	}
        	
        default: return this.idleSheet;
        }
	}


}
