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
    
    private int winFrames = 0;
    private int deathFrames = 0;
    
    private static final long FRAME_DURATION = 1000 / 24; 
    
    private enum State {IDLE, WALK_LEFT, WALK_RIGHT, BASIC, HEAVY, HURT, BLOCK, DASH_RIGHT, DASH_LEFT, WIN, DEATH}
    private State state = State.IDLE;
    
    private SpriteSheet idleSheet;
    private SpriteSheet walkLeftSheet;
    private SpriteSheet walkRightSheet;
    private SpriteSheet basicAttkSheet;
    private SpriteSheet heavyAttkSheetFirst;
    private SpriteSheet heavyAttkSheetSecond;
    private SpriteSheet hurtSheet;
    private SpriteSheet blockSheet;
    private SpriteSheet dashSheetRight;
    private SpriteSheet dashSheetLeft;
    private SpriteSheet winSheet;
    private SpriteSheet deathSheet;
    
    public Rectangle2D playerHitBox;
    public Rectangle2D playerAttackBox;
    
    public Rectangle2D player2ndHitBox;
    public Rectangle2D playerKnightAttackBox;
    

	private String charImageFilePath;
	
	public Image currentFrame;

	private Boolean isWalk = false;
	
	private boolean isBasic = false;
    private boolean canBasic = true;
    private boolean isHeavy = false;
    private boolean canHeavy = true;
    
    private boolean isHurt = false;
    private boolean canHurt = true;
    
    private boolean canBlock = true;
    private boolean isBlock = false;
    
    private boolean isDash = false;
    private boolean canDash = true;

    private boolean isWin = false;
    private boolean isDeath = false;
    
    private boolean finishedWin = false;
    private boolean finishedDeath = false;
    
	private String character;
	
	private int whichPlayer;
	
	private long startAttackTime = 0;
	
	private int lives = 10;
	
	private int winRounds = 0;

	private long lastFrameTime;
	
	// for the run thread, we stop the thread is this is false
	private static volatile boolean running = true; 

    public Player(double x, double y, String character, int isPlayer1) {
        this.x = x;
        this.y = y;
        this.character = character;
        this.whichPlayer = isPlayer1; // 1 for player one, 2 for player 2
        
        // character select
        if(character == "boxer") {
        	this.idleSheet = new SpriteSheet(this.x, this.y,"/player/BoxerIdle.png", 14, 384, 384);
        	this.walkLeftSheet = new SpriteSheet(this.x, this.y,"/player/BoxerWalkLeft.png", 14, 384, 384);
        	this.walkRightSheet = new SpriteSheet(this.x, this.y, "/player/BoxerWalkRight.png", 14, 384, 384);
        	this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/player/BoxerBasic.png", 11, 384, 384);
        	this.heavyAttkSheetFirst = new SpriteSheet(this.x, this.y, "/player/BoxerHeavyFirst.png", 9, 512, 384);
        	this.heavyAttkSheetSecond = new SpriteSheet(this.x, this.y, "/player/BoxerHeavySecond.png", 9, 512, 384);
        	this.hurtSheet = new SpriteSheet(this.x, this.y, "/player/BoxerHurt.png", 10, 384, 384);
        	this.blockSheet = new SpriteSheet(this.x, this.y, "/player/BoxerBlock.png", 5, 384, 384);
        	this.dashSheetRight = new SpriteSheet(this.x, this.y, "/player/BoxerDashRight.png", 5, 384, 384);
        	this.dashSheetLeft = new SpriteSheet(this.x, this.y, "/player/BoxerDashLeft.png", 5, 384, 384);
           	this.winSheet = new SpriteSheet(this.x, this.y, "/player/BoxerWin.png", 12, 384, 384);
        	this.deathSheet = new SpriteSheet(this.x, this.y, "/player/BoxerDeath.png", 12, 512, 384);
        }
        else {
        	this.idleSheet = new SpriteSheet(this.x, this.y,"/player/KnightIdle.png", 14, 384, 384);
        	this.walkLeftSheet = new SpriteSheet(this.x, this.y,"/player/KnightWalkLeft.png", 14, 384, 384);
        	this.walkRightSheet = new SpriteSheet(this.x, this.y, "/player/KnightWalkRight.png", 14, 384, 384);
        	this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/player/KnightBasic.png", 16, 512, 384);
        	this.heavyAttkSheetFirst = new SpriteSheet(this.x, this.y, "/player/KnightHeavyFirst.png", 11, 640, 384);
        	this.heavyAttkSheetSecond = new SpriteSheet(this.x, this.y, "/player/KnightHeavySecond.png", 11, 640, 384);
        	this.hurtSheet = new SpriteSheet(this.x, this.y, "/player/KnightHurt.png", 10, 384, 384);
        	this.blockSheet = new SpriteSheet(this.x, this.y, "/player/KnightBlock.png", 5, 384, 384);
        	this.dashSheetRight = new SpriteSheet(this.x, this.y, "/player/KnightDashRight.png", 5, 384, 384);
        	this.dashSheetLeft = new SpriteSheet(this.x, this.y, "/player/KnightDashLeft.png", 5, 384, 384);
           	this.winSheet = new SpriteSheet(this.x, this.y, "/player/KnightWin.png", 12, 384, 384);
        	this.deathSheet = new SpriteSheet(this.x, this.y, "/player/KnightDeath.png", 12, 512, 384);
        }
        
//        updateCurrentFrame(); // get the overall frame image (why not)
        updateHitBox(); // get (initialize in this case) hitbox
        
        updateAttackBox(); // initialize the attackBox
        
        
    }
    
    // SETTERS AND GETTERS
    public static void runningStatus(boolean b) {
		running = b;
	}
    
    public String getCharacter() {
    	return this.character;
    }
    
    public int getWhichPlayer() {
    	return this.whichPlayer;
    }
    
    public void addX(int dist) {
    	this.x += dist;
    }
    
    public void setX(int dist) {
    	this.x = dist;
    }
    
    public void createNewX(int dist) {
    	this.x = dist;
    }
    
    public double getX() {
    	return this.x;
    }
    public double getY() {
    	return this.y;
    }
    
    public int getFrameIndex() {
    	return this.frameIndex;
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
    
    public boolean getIsHurt() {
    	return this.isHurt;
    }
    
    public boolean getCanHurt() {
    	return this.canHurt;
    }
    
    
    public boolean getIsBlock() {
    	return this.isBlock;
    }
    
    public boolean getCanBlock() {
    	return this.canBlock;
    }
    
    public boolean getIsDash() {
    	return this.isDash;
    }
    
    public boolean getCanDash() {
    	return this.canDash;
    }
    
    public boolean getIsWalk() {
    	return this.isWalk;
    }
    
    public boolean getIsWin() {
    	return this.isWin;
    }
    
    public boolean getIsDeath() {
    	return this.isDeath;
    }
    
    public boolean getFinishedWin() {
    	return this.finishedWin;
    }
    
    public void setFinishedWin(boolean b) {
    	this.finishedWin = b;
    }
    
    public boolean getFinishedDeath() {
    	return this.finishedDeath;
    }
    
    public void setFinishedDeath(boolean b) {
    	this.finishedDeath = b;
    }
    
    public int getLives() {
    	return this.lives;
    }
    
    public void initialLives() {
    	this.lives = 10;
    }
    
    public void setLives(int d) {
    	this.lives += d; 
    }
    
    public int getWinRounds() {
    	return this.winRounds;
    }
    
    public void setWinRounds(int d) {
    	this.winRounds += d; 
    }

    
    public long getStartAttackTime() {
    	return this.startAttackTime;
    }
    
    public void setStartAttackTime(long b) {
    	this.startAttackTime = b;
    }
    
    // UPDATING HIT BOX
	public void updateHitBox() {
		 // default character hitbox, regardless if boxer or knight
	    // the distance of the hitbox from the actual frame
	    int player_x_frame_dist_left = (int) this.x + 144; // looking to the left
	    int player_x_frame_dist_right = (int) this.x + 104; // looking to the right
	    int player_y_frame_dist = (int) this.y + 80;
	    
	    // the size of the hitbox
	    int player_x_hitbox_size = 136;
	    int player_y_hitbox_size = 240;
		
		if(character == "boxer") {
			if(whichPlayer == 1) { // player One (looking right)
				if(isHeavy) {
					if(frameIndex >=7 && frameIndex <= 9) {
						player_x_frame_dist_right += 104;
						player_x_hitbox_size = 176;
					}
					else if(frameIndex >=10 && frameIndex <= 15) {
						player_x_frame_dist_right += 104;
						player_x_hitbox_size = 88;
					}
				}
				playerHitBox = new Rectangle2D(player_x_frame_dist_right, player_y_frame_dist, player_x_hitbox_size, player_y_hitbox_size);
			}
			else if(whichPlayer == 2) { // player Two (looking left)
				if(isHeavy) {
					if(frameIndex >=7 && frameIndex <= 9) {
						player_x_frame_dist_left -= 144;
						player_x_hitbox_size = 184;
					}
					else if(frameIndex >=10 && frameIndex <= 15) {
						player_x_frame_dist_left -= 72;
						player_x_hitbox_size = 88;
					}
				}
				playerHitBox = new Rectangle2D(player_x_frame_dist_left, player_y_frame_dist, player_x_hitbox_size, player_y_hitbox_size);
			}
		}
		else {
			if(whichPlayer == 1) { // player One (looking right)
				if(isBasic) {
					if(frameIndex >= 7 && frameIndex <= 12 && isBasic) {
						player_x_frame_dist_right += 104;
						player_x_hitbox_size = 200;
					}
				}
				else if(isHeavy) {
					if(frameIndex >= 10 && frameIndex <= 15) {
						player_x_hitbox_size = 240;
					}
					else if(frameIndex >= 16 && frameIndex <= 19) {
						player_x_hitbox_size = 158;
					}
				}
				playerHitBox = new Rectangle2D(player_x_frame_dist_right, player_y_frame_dist, player_x_hitbox_size, player_y_hitbox_size);
			}
			else if(whichPlayer == 2) { // player Two (looking left)
//				gc.strokeRect(playerTwo.getX()+144, playerTwo.getY()+80, 136, 240); // player model
				if(isBasic) {
					if(frameIndex >= 7 && frameIndex <= 12 && isBasic) {
						player_x_frame_dist_left -= 64;
					}
				}
				else if(isHeavy) {
					if(frameIndex >= 10 && frameIndex <= 15) {
						player_x_frame_dist_left -= 112;
						player_x_hitbox_size = 240;
					}
					else if(frameIndex >= 16 && frameIndex <= 19) {
						player_x_frame_dist_left -= 40;
						player_x_hitbox_size = 176;
					}
				}
				playerHitBox = new Rectangle2D(player_x_frame_dist_left, player_y_frame_dist, player_x_hitbox_size, player_y_hitbox_size);
			}
		}
		

	}
    
    public void updateAttackBox() {
        int basicAttkXFrameDistRight = (int) this.x;
    	int basicAttkXFrameDistLeft = (int) this.x;
    	int basicAttkYFrameDist = (int) this.y;
    	
    	int basicAttkXSize = 0;
    	int basicAttkYSize = 0;
    	
    	this.playerAttackBox = new Rectangle2D(0,0,0,0); // initialize it at nothing
    	if(this.character == "boxer") {
    		if (whichPlayer == 1 && !isHurt && !isBlock) { // looking right
    			if((frameIndex == 4 || frameIndex == 5 || frameIndex == 6) && isBasic) {
    				basicAttkXFrameDistRight += 240;
    				basicAttkYFrameDist += 168;
    				basicAttkXSize = 104;
    				basicAttkYSize = 40;
    			}
    			else if(isHeavy && (frameIndex >= 7 && frameIndex <= 9)) {
    				basicAttkXFrameDistRight += 208;
    				basicAttkYFrameDist += 184;
    				basicAttkXSize = 232;
    				basicAttkYSize = 40;
    			}
    			this.playerAttackBox = new Rectangle2D(
        				basicAttkXFrameDistRight, 
        				basicAttkYFrameDist,
        				basicAttkXSize,
        				basicAttkYSize);
    		}
    		else if (whichPlayer == 2  && !isHurt && !isBlock) { // looking left
    			if((frameIndex == 4 || frameIndex == 5 || frameIndex == 6) && isBasic) {
    				basicAttkXFrameDistLeft += 40;
    				basicAttkYFrameDist += 168;
    				basicAttkXSize = 104;
    				basicAttkYSize = 40;
    			}
    			else if(isHeavy && (frameIndex >= 7 && frameIndex <= 9)) {
    				basicAttkXFrameDistLeft -= 56;
    				basicAttkYFrameDist += 184;
    				basicAttkXSize = 232;
    				basicAttkYSize = 40;
    			}
    			
    			this.playerAttackBox = new Rectangle2D(
        				basicAttkXFrameDistLeft, 
        				basicAttkYFrameDist,
        				basicAttkXSize,
        				basicAttkYSize);
    		}        	
    	}
    	else { // knight
    		if (whichPlayer == 1 && !isHurt && !isBlock) { // looking right
    			if((frameIndex == 7 || frameIndex == 8 || frameIndex == 9) && isBasic) {
    				basicAttkXFrameDistRight += 232;
    				basicAttkYFrameDist += 192;
    				basicAttkXSize = 200;
    				basicAttkYSize = 40;
    			}
    			else if(isHeavy && (frameIndex >= 10 && frameIndex <= 12)) {
    				basicAttkXFrameDistRight += 104;
    				basicAttkYFrameDist += 192;
    				basicAttkXSize = 416;
    				basicAttkYSize = 40;
    			}
    			this.playerAttackBox = new Rectangle2D(
        				basicAttkXFrameDistRight, 
        				basicAttkYFrameDist,
        				basicAttkXSize,
        				basicAttkYSize);
    		}
    		else if (whichPlayer == 2  && !isHurt && !isBlock) { // looking left
    			if((frameIndex == 7 || frameIndex == 8 || frameIndex == 9) && isBasic) {
    				basicAttkXFrameDistLeft -= 48;
    				basicAttkYFrameDist += 192;
    				basicAttkXSize = 200;
    				basicAttkYSize = 40;
    			}
    			else if(isHeavy && (frameIndex >= 10 && frameIndex <= 12)) {
    				basicAttkXFrameDistLeft -= 144;
    				basicAttkYFrameDist += 192;
    				basicAttkXSize = 416;
    				basicAttkYSize = 40;
    			}
    			this.playerAttackBox = new Rectangle2D(
    					basicAttkXFrameDistLeft, 
        				basicAttkYFrameDist,
        				basicAttkXSize,
        				basicAttkYSize);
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
		currentFrame = frame;
    }
    
	@Override
	public void run() {
//		this.updatePlayer();
		fight();
	}
	
	public void fight() {
		long now = System.nanoTime();
		if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
			this.updatePlayer();
			while(running) {
//				System.out.println("skibid");
				if(this.winRounds == 2 || GameTimer.curRound == 3) { // stop the game
					running = false;
					break;
				}
				try {
//					System.out.println("sleep");
//					Thread.sleep(0);
				} catch (Exception e){}
			}
			lastFrameTime = now;
		}
		
	}
	
	// change states
	public void idle() {
		if(!isBasic && !isHeavy && !isHurt && !isBlock && !isDash && !isWin && !isDeath) { // can't idle during an attack animation
			state = State.IDLE;
			canBlock = false;
			isWalk = false;
			if(whichPlayer == 1) { // player 1
				if(!GameTimer.activeKeys.contains(KeyBinds.P1_BASIC)) {
					canBasic = true; // you can do another basic attack
				}
				if(!GameTimer.activeKeys.contains(KeyBinds.P1_HEAVY)) {
					canHeavy = true; // you can do another heavy attack
				}
			}
			else if(whichPlayer == 2){ // player 2
				if(!GameTimer.activeKeys.contains(KeyBinds.P2_BASIC)) {
					canBasic = true; // you can do another basic attack
				}
				if(!GameTimer.activeKeys.contains(KeyBinds.P2_HEAVY)) {
					canHeavy = true; // you can do another heavy attack
				}
			}
		}
    }
	
	public void moveLeft(int dist) {
		if(!isBasic && !isHeavy && !isHurt && !isBlock && !isDash && !isWin && !isDeath) {
			isWalk = true;
    		canBasic = true;
    		canHeavy = true;
			if(whichPlayer == 1) {
    			canBlock = true;
    		}
    		else {
    			canBlock = false;
    		}
			state = State.WALK_LEFT;
	        x -= dist;
		}
        
    }

    public void moveRight(int dist) {
    	if(!isBasic && !isHeavy && !isHurt && !isBlock && !isDash && !isWin && !isDeath) {
    		isWalk = true;
    		canBasic = true;
    		canHeavy = true;
    		if(whichPlayer == 2) {
    			canBlock = true;
    		}
    		else {
    			canBlock = false;
    		}
            state = State.WALK_RIGHT;
            x += dist;
    	}

    }
    
    public void dashRight() {
    	if(!isBlock && !isBasic && !isHeavy && !isHurt && !isWin && !isDeath) {
    		isDash = true;
        	frameIndex = 0;
        	state = State.DASH_RIGHT;
        	x += GameTimer.dash_dist;
    	}
    	
    }
    
    public void dashLeft() {
    	if(!isBlock  && !isBasic && !isHeavy && !isHurt && !isWin && !isDeath) {
    		isDash = true;
        	frameIndex = 0;
        	state = State.DASH_LEFT;
        	x -= GameTimer.dash_dist;
    	}
    	
    }
    
    public void basicAttk() {
    	if(!isBasic && !isHeavy && !isHurt && !isBlock && !isDash && !isWin && !isDeath) {
    		canBlock = false; // you cant block while attacking
    		isBasic = true; // we set to indicate you're attacking
    		canBasic = false; // you can't cut your basic attack by another basic attack
        	frameIndex = 0; // set to 0 to start the animation
            state = State.BASIC;
    	}
    }
    
    public void heavyAttk() {
		if(!isHeavy && !isBasic && !isHurt && !isBlock && !isDash && !isWin && !isDeath) {
			canBlock = false; // you cant block while attacking
    		isHeavy = true; // we set to indicate you're attacking
    		canHeavy = false; // you can't cut your basic attack by another basic attack
        	frameIndex = 0; // set to 0 to start the animation
        	state = State.HEAVY;
		}
    }
    
    public void hurt(int damageType) {
    	if(!isHurt && !isDeath) { // you cant be chain hurt yeah gets
    		// dont forget minus something sa lives
    		
    		// we reset the basic and heavy conditions
        	isBasic = false;
            canBasic = true;
            isHeavy = false;
            canHeavy = true;
        	
            frameIndex = 0;
        	isHurt = true;
        	
        	state = State.HURT;
        	
        	this.lives -= damageType;
    	}
    }
    
    public void block() {
    	if(canBlock) {
          	isBlock = true;
          	
          	isHurt = false;
          	
          	isBasic = false;
            canBasic = true;
            isHeavy = false;
            canHeavy = true;
          	
    		frameIndex = 0;
        	state = State.BLOCK;
    	}
    	
    }
    
    public void win() {
    	if(!isWin) {
//    		this.lives = 1;
    		isWin = true;
    		isHeavy = false;
    		isBasic = false;
    		
    		isDash = false;
    		
    		isHurt = false;
    		
    		winFrames = 0;
    		frameIndex = 1;
    		state = State.WIN;
    		
    		winRounds += 1;
    	}
    }
    
    public void death() {
    	if(!isDeath) {
    		
//    		this.lives = 1;
    		isDash = false;
    		isHurt = false;
    		
    		isDeath = true;
    		
    		isHeavy = false;
    		isBasic = false;
    		
    		deathFrames = 0;
    		frameIndex = 1;
    		state = State.DEATH;
    	}
    }
    
    
    
    // =========================================
    public void basicAttackAnimation(SpriteSheet sheet) {
    	if (frameIndex+1 < sheet.getFrameCount()) {
    		frameIndex++;
    	} 
		else { // basic animation is finished
    		isBasic = false; 
    		if(whichPlayer == 1) { // player one
        		if(GameTimer.activeKeys.contains(KeyBinds.P1_BASIC)) {
        			canBasic = false;
        		}
        		else canBasic = true;
    		}
    		if(whichPlayer == 2) { // player 2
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
    		if(whichPlayer == 1) { // player 1
        		if(GameTimer.activeKeys.contains(KeyBinds.P1_HEAVY)) {
        			canHeavy = false;
        		}
        		else canHeavy = true;
    		}
    		if(whichPlayer == 2) { // player 2
    			if(GameTimer.activeKeys.contains(KeyBinds.P2_HEAVY)) {
        			canHeavy = false;
        		}
        		else canHeavy = true;
    		}
    	}
    }
    
    public void hurtAnimation(SpriteSheet sheet) {
    	if (frameIndex+1 < sheet.getFrameCount()) {
    		frameIndex++;
    		if(whichPlayer == 1) {
    			if(playerHitBox.getMinX() < 0) {
    				this.x -= 0;
    			}
    			else {
    				this.x -= 15;
    			}
    			
    		}
    		else {
    			if(playerHitBox.getMaxX() > Menu.WINDOW_WIDTH) {
    				this.x += 0;
    			}
    			else {
    				this.x += 15;
    			}
    			
    		}
    		
    	} 
		else { // heavy animation is finished
    		isHurt = false; 
//    		canHurt = true;
    	}
    }
    
    public void blockAnimation(SpriteSheet sheet) {
    	if (frameIndex+1 < sheet.getFrameCount()) {
    		frameIndex++;
    		if(whichPlayer == 1) {
    			if(playerHitBox.getMinX() < 0) {
    				this.x -= 0;
    			}
    			else {
    				this.x -= 3;
    			}
    			
    		}
    		else {
    			if(playerHitBox.getMaxX() > Menu.WINDOW_WIDTH) {
    				this.x += 0;
    			}
    			else {
    				this.x += 3;
    			}
    			
    		}
    	} 
		else { // heavy animation is finished
    		isBlock = false; 
    		
    	}
    }
    
    public void dashAnimation(SpriteSheet sheet) {
    	if (frameIndex+1 < sheet.getFrameCount()) {
    		frameIndex++;
    	} 
		else { // heavy animation is finished
    		isDash = false; 
    	}
    }
    
    public void winAnimation(SpriteSheet sheet) {
    	if (winFrames+1 < sheet.getFrameCount()+27) {
    		if(winFrames >= 7 && winFrames < 17) {
    			winFrames ++;
    			frameIndex++;
    		}
    		else {
    			winFrames ++;
    		}
    	} 
		else { // heavy animation is finished
    		isWin = false; 
    		finishedWin = true;
//    		System.out.println("win finish");
    	}
    }
    
    public void deathAnimation(SpriteSheet sheet) {
    	if (deathFrames+1 < sheet.getFrameCount()+27) {
    		if(deathFrames >=7 && deathFrames < 17) {
    			deathFrames ++;
    			frameIndex ++;
    		}
    		else {
    			deathFrames ++;
    		}
    	} 
		else { // heavy animation is finished
    		isDeath = false;
    		finishedDeath = true;
//    		System.out.println("death finish");
    	}
    }
	
	public void updatePlayer() {
        long now = System.currentTimeMillis();
		if (now - lastUpdateTime > FRAME_DURATION) {
        	SpriteSheet sheet = getCurrentSheet();
        	if(isHurt) {
        		hurtAnimation(sheet);
        	}
        	else if(isBlock) {
        		blockAnimation(sheet);
        	}
        	
        	else if(isDash) {
        		dashAnimation(sheet);
        	}
        	
        	else if(isWin) {
        		winAnimation(sheet);
        	}
        	
        	else if(isDeath) {
        		deathAnimation(sheet);
        	}
        	
        	// check if doing basic or special attack
        	else if(isBasic && !isHeavy &&!isHurt) { // do the basic attack animation
        		basicAttackAnimation(sheet);
        	}
        	else if (isHeavy && !isBasic &&!isHurt) { // do the heavy attack animation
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
        
        if(this.character == "boxer") {
        	// adjust the heavy animation
        	if(whichPlayer == 1 && state == State.HEAVY) {
            	drawX = x - 48;
            }
            
            // we flip the image if you're player two
            if (whichPlayer == 2 && state != State.WALK_LEFT && state != State.WALK_RIGHT
            		&& state != State.DASH_LEFT && state != State.DASH_RIGHT) { // player 2
            	// adjust heavy animation
            	if(state == State.HEAVY) {
            		scaleX = -1; 
                	drawX = x + frameWidth - 80;
            	}
            	else {
            		scaleX = -1; 
                	drawX = x + frameWidth;
            	}
            	
            }
        }
        else { // knight animation
        	
        	// FOR PLAYER 1
        	// adjust basic animation
        	if(whichPlayer == 1 && state == State.BASIC) {
            	drawX = x - 64;
            }
        	if(whichPlayer == 1 && state == State.HEAVY) {
            	drawX = x - 40;
            }
        	
        	// FOR PLAYER 2
        	if (whichPlayer == 2 && state != State.WALK_LEFT && state != State.WALK_RIGHT
            		&& state != State.DASH_LEFT && state != State.DASH_RIGHT) { // player 2
        		// adjust basic animation
            	if(state == State.BASIC) {
            		scaleX = -1; 
                	drawX = x + frameWidth - 64;
            	}
            	else if(state == State.HEAVY) {
            		scaleX = -1; 
                	drawX = x + frameWidth - 224;
            	}
            	else {
            		scaleX = -1; 
                	drawX = x + frameWidth;
            	}
            	
            }
        }
        

        gc.save(); 
        gc.scale(scaleX, 1); 
        if(state == State.HEAVY && !isHurt) { // this is for the animation for the heavy attack, since it is split into two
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

        gc.restore();
        
        // let's render the healthbars
        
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
        case BLOCK: return this.blockSheet;
        case HURT: return this.hurtSheet;
        case DASH_LEFT: return this.dashSheetLeft;
        case DASH_RIGHT: return this.dashSheetRight;
        case WIN: return this.winSheet;
        case DEATH: return this.deathSheet;
        default: return this.idleSheet;
        }
	}


}