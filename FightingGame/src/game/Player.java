package game;


import java.util.Set;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.shape.Rectangle;
import ui.Menu;
import utils.KeyBinds;
import utils.SpriteSheet;

public class Player  implements Runnable {

	private double x, y;
	private int frameIndex = 0;
	private long lastUpdateTime = 0;

	private int winFrames = 0;
	private int deathFrames = 0;

	private static final long FRAME_DURATION = 1000 / 24; 
	public static double SCALE = 0.40;

//	public static double JUMP_FORCE = -105.0 * SCALE;
//	public static double GRAVITY = 9.0 * SCALE;
//	public static double AIR_SPEED = GameTimer.set_spd * 1.0;
//	public static double AIR_ACCELERATION = 5.0 * SCALE;
//	public static double GROUND_Y = 500.0;

	// define what you want the jump to look like (in pixels and frames)
	public static double TARGET_JUMP_HEIGHT = 150.0; // How many pixels high they jump
	public static double TARGET_APEX_FRAMES = 8.0;   // How many frames it takes to reach the top

	// the game calculates the exact required physics automatically
	public static double GRAVITY = (2 * TARGET_JUMP_HEIGHT) / (TARGET_APEX_FRAMES * TARGET_APEX_FRAMES);
	public static double JUMP_FORCE = - (GRAVITY * TARGET_APEX_FRAMES); 

	public static double AIR_SPEED = GameTimer.set_spd * 1.0;
	public static double AIR_ACCELERATION = 5.0 * SCALE;
	public static double GROUND_Y = 500.0;

	private double velocityY = 0;
	private double velocityX = 0;
	public boolean isAirborne = false;
	private double groundY = GROUND_Y;

	private enum State {IDLE, WALK_LEFT, WALK_RIGHT, JUMP, FALL, BASIC, HEAVY, HURT, BLOCK, DASH_RIGHT, DASH_LEFT, WIN, DEATH}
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
	private SpriteSheet jumpSheet;
	private SpriteSheet fallSheet;

	public Rectangle2D playerHitBox;
	public Rectangle2D playerAttackBox;

	public Rectangle2D player2ndHitBox;
	public Rectangle2D playerKnightAttackBox;

	public Image currentFrame;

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
	private boolean hasAirDashed = false;

	private boolean isWin = false;
	private boolean isDeath = false;

	private boolean finishedWin = false;
	private boolean finishedDeath = false;

	private String character;

	private int whichPlayer;
	private boolean facingRight;

	private long startAttackTime = 0;

	private int lives = 10;

	private int winRounds = 0;

	private long lastFrameTime;

	// Cooldown timer for blocking
	private static final long BLOCK_COOLDOWN_NS = 500_000_000L; // 5 ms
	private long lastBlockEndTime = 0;
	private boolean blockKeyHeld = false;
	
	private boolean jumpKeyHeld = false;
	private boolean basicAttkKeyHeld = false;
	private boolean heavyAttkKeyHeld = false;

	// for the run thread, we stop the thread is this is false
	private static volatile boolean running = true; 

	// CONSTRUCTOR
	public Player(int x, int y, String character, int isPlayer1) {
		this.x = x;
		this.y = y;
		this.groundY = GROUND_Y;
		this.character = character;
		this.whichPlayer = isPlayer1; // 1 for player one, 2 for player 2
		this.facingRight = (this.whichPlayer == 1);

		// character select, load necessary spritesheets
		if(character.equals("blueBoxer")) {
			this.idleSheet = new SpriteSheet(this.x, this.y,"/resources/images/spritesheets/BlueBoxerIdle.png", 14, 384, 384);
			this.walkLeftSheet = new SpriteSheet(this.x, this.y,"/resources/images/spritesheets/BlueBoxerWalkLeft.png", 8, 384, 384);
			this.walkRightSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerWalkRight.png", 8, 384, 384);
			this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerBasic.png", 11, 384, 384);
			this.heavyAttkSheetFirst = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerHeavyFirst.png", 9, 512, 384);
			this.heavyAttkSheetSecond = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerHeavySecond.png", 9, 512, 384);
			this.hurtSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerHurt.png", 10, 384, 384);
			this.blockSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerBlock.png", 8, 384, 384);
			this.dashSheetRight = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerDashRight.png", 5, 384, 384);
			this.dashSheetLeft = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerDashLeft.png", 5, 384, 384);
			this.winSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerWin.png", 12, 384, 384);
			this.deathSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerLose.png", 12, 512, 384);
			this.jumpSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerJump.png", 4, 384, 384);
			this.fallSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/BlueBoxerFall.png", 4, 384, 384);
		}
		if(character.equals("greenBoxer")) {
			this.idleSheet = new SpriteSheet(this.x, this.y,"/resources/images/spritesheets/GreenBoxerIdle.png", 14, 384, 384);
			this.walkLeftSheet = new SpriteSheet(this.x, this.y,"/resources/images/spritesheets/GreenBoxerWalkLeft.png", 8, 384, 384);
			this.walkRightSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerWalkRight.png", 8, 384, 384);
			this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerBasic.png", 11, 384, 384);
			this.heavyAttkSheetFirst = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerHeavyFirst.png", 9, 512, 384);
			this.heavyAttkSheetSecond = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerHeavySecond.png", 9, 512, 384);
			this.hurtSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerHurt.png", 10, 384, 384);
			this.blockSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerBlock.png", 8, 384, 384);
			this.dashSheetRight = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerDashRight.png", 5, 384, 384);
			this.dashSheetLeft = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerDashLeft.png", 5, 384, 384);
			this.winSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerWin.png", 12, 384, 384);
			this.deathSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerLose.png", 12, 512, 384);
			this.jumpSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerJump.png", 4, 384, 384);
			this.fallSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/GreenBoxerFall.png", 4, 384, 384);
		}
		if(character.equals("pinkBoxer")) {
			this.idleSheet = new SpriteSheet(this.x, this.y,"/resources/images/spritesheets/PinkBoxerIdle.png", 14, 384, 384);
			this.walkLeftSheet = new SpriteSheet(this.x, this.y,"/resources/images/spritesheets/PinkBoxerWalkLeft.png", 8, 384, 384);
			this.walkRightSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerWalkRight.png", 8, 384, 384);
			this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerBasic.png", 11, 384, 384);
			this.heavyAttkSheetFirst = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerHeavyFirst.png", 9, 512, 384);
			this.heavyAttkSheetSecond = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerHeavySecond.png", 9, 512, 384);
			this.hurtSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerHurt.png", 10, 384, 384);
			this.blockSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerBlock.png", 8, 384, 384);
			this.dashSheetRight = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerDashRight.png", 5, 384, 384);
			this.dashSheetLeft = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerDashLeft.png", 5, 384, 384);
			this.winSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerWin.png", 12, 384, 384);
			this.deathSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerLose.png", 12, 512, 384);
			this.jumpSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerJump.png", 4, 384, 384);
			this.fallSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/PinkBoxerFall.png", 4, 384, 384);
		}
		if(character.equals("redBoxer")) {
			this.idleSheet = new SpriteSheet(this.x, this.y,"/resources/images/spritesheets/RedBoxerIdle.png", 14, 384, 384);
			this.walkLeftSheet = new SpriteSheet(this.x, this.y,"/resources/images/spritesheets/RedBoxerWalkLeft.png", 8, 384, 384);
			this.walkRightSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerWalkRight.png", 8, 384, 384);
			this.basicAttkSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerBasic.png", 11, 384, 384);
			this.heavyAttkSheetFirst = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerHeavyFirst.png", 9, 512, 384);
			this.heavyAttkSheetSecond = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerHeavySecond.png", 9, 512, 384);
			this.hurtSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerHurt.png", 10, 384, 384);
			this.blockSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerBlock.png", 8, 384, 384);
			this.dashSheetRight = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerDashRight.png", 5, 384, 384);
			this.dashSheetLeft = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerDashLeft.png", 5, 384, 384);
			this.winSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerWin.png", 12, 384, 384);
			this.deathSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerLose.png", 12, 512, 384);
			this.jumpSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerJump.png", 4, 384, 384);
			this.fallSheet = new SpriteSheet(this.x, this.y, "/resources/images/spritesheets/RedBoxerFall.png", 4, 384, 384);
		}

//        updateCurrentFrame(); // get the overall frame image (why not)
		updateHitBox(); // get (initialize in this case) hitbox

		updateAttackBox(); // initialize the attackBox
	}

	@Override
	public void run() {
		fight();
	}

	public void fight() {
		while(running) {
			long now = System.nanoTime();
			if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
				this.applyPhysics();
				this.updatePlayer();
				lastFrameTime = now;
			}
			if(this.winRounds == 2 || GameTimer.curRound == 3) { // stop the game
				running = false;
				break;
			}
			try {
				Thread.sleep(1);
			} catch (Exception e){}
		}
	}

	// ----------------------------------------------------------------------------
	
	public void applyPhysics() {
		if (NetworkManager.isMultiplayer && !NetworkManager.isHost) {
	        return;
	    }
		
		// check if player walked off a platform
		if (!isAirborne) {
		    if (this.y < GROUND_Y) {
		        boolean onPlatform = false;
		        this.updateHitBox();
		        if (this.playerHitBox != null) {
		            for (Rectangle2D platform : GameTimer.platforms) {
		                if (this.playerHitBox.getMaxX() >= platform.getMinX() &&
		                    this.playerHitBox.getMinX() <= platform.getMaxX() &&
		                    Math.abs(this.groundY - (platform.getMinY() - (320 * SCALE))) < 2.0) {
		                    onPlatform = true;
		                    break;
		                }
		            }
		        }
		        
		        if (!onPlatform) {
		            // if the hitbox shrinks off the ledge during an attack, ignore it.
		            if (isBasic || isHeavy) {
		                // do nothing, stay planted until the animation finishes.
		            } else {
		                // normal ledge drop-off logic
		                isAirborne = true;
		                groundY = GROUND_Y;
		                this.state = State.FALL;
		                this.frameIndex = 0;
		                
		                this.isBlock = false;
		                this.isDash = false;
		            }
		        }
		    }
		}

	    if (isAirborne) {
	        double prevY = this.y;
	        this.y += velocityY;
	        this.x += velocityX;
	        
	        // avoid out of bounds
	        this.updateHitBox(); // update hitbox to check the new tentative position
	        if (this.playerHitBox != null) {
	            // check left wall
	            if (this.playerHitBox.getMinX() < 0) {
	                this.x += (0 - this.playerHitBox.getMinX());
	                this.velocityX = 0;
	            } 
	            // check right wall
	            else if (this.playerHitBox.getMaxX() > Menu.WINDOW_WIDTH) {
	                this.x -= (this.playerHitBox.getMaxX() - Menu.WINDOW_WIDTH);
	                this.velocityX = 0; 
	            }
	            
	            // ceiling check
	            if (this.playerHitBox.getMinY() < 0) { // bonk head on ceiling
	                this.y += (0 - this.playerHitBox.getMinY());
	                this.velocityY = 0; 
	            }
	        }
	        
	        // hang time and gravity logic
	        // if moving slowly at the peak of the jump, apply lower gravity so you kinda stay in the air a lil bit
	        if (Math.abs(velocityY) < (GRAVITY * 2)) { 
	            velocityY += GRAVITY * 0.5; // 50% gravity at the apex
	        } else {
	            // apply normal gravity when ascending quickly or falling
	            if (velocityY > 0) {
	                velocityY += GRAVITY * 1.2; 
	            } else {
	                velocityY += GRAVITY;       
	            }
	        }

	        // terminal velocity (cap falling speed so they don't fall through the floor)
	        if (velocityY > (GRAVITY * 15)) {
	            velocityY = (GRAVITY * 15);
	        }

	        // platform checks, since every map has different platforms
	        boolean landedOnPlatform = false;
	        if (velocityY > 0 && this.playerHitBox != null) {
	            for (Rectangle2D platform : GameTimer.platforms) {
	                if (this.playerHitBox.intersects(platform)) {
	                    double prevFeetY = prevY + (320 * SCALE);
	                    if (prevFeetY <= platform.getMinY() + Math.max(15, velocityY)) { 
	                        this.y = platform.getMinY() - (320 * SCALE);
	                        this.groundY = this.y;
	                        isAirborne = false;
	                        hasAirDashed = false;
	                        velocityY = 0;
	                        velocityX = 0;
	                        landedOnPlatform = true;
	                        if (state == State.JUMP || state == State.FALL || state == State.HURT || state == State.BLOCK) {
	                            idle();
	                        }
	                        break;
	                    }
	                }
	            }
	        }

	        // ground collision (the very buttom, so you dont fall into the void)
	        if (!landedOnPlatform && this.y >= groundY) {
	            this.y = groundY;
	            isAirborne = false;
	            hasAirDashed = false;
	            velocityY = 0;
	            velocityX = 0;
	            if (state == State.JUMP || state == State.FALL || state == State.HURT || state == State.BLOCK) {
	                idle();
	            }
	        }
	    }
	}

	public void jump(boolean holdingLeft, boolean holdingRight) {
		if (!jumpKeyHeld && !isAirborne && !isHurt && !isDeath && !isBlock && !isBasic && !isHeavy && !isDash) {
			jumpKeyHeld = true;
			isAirborne = true;
			groundY = GROUND_Y;
			velocityY = JUMP_FORCE;
			
			if (holdingLeft) {
				velocityX = -AIR_SPEED;
			}
			else if (holdingRight) {
				velocityX = AIR_SPEED;
			}
			else {
				velocityX = 0;
			}

			if (this.state != State.JUMP) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			state = State.JUMP;
		}
	}

	public void airSteerLeft() {
		if (isAirborne && !isHurt && !isBlock) {
			// allow air strafing (Always update velocity)
			velocityX -= AIR_ACCELERATION;
			if (velocityX < -AIR_SPEED) velocityX = -AIR_SPEED;
			
			// lock Facing Direction (Only turn if NOT attacking)
			if (!isBasic && !isHeavy) {
			    facingRight = false;
			}
		}
	}

	public void airSteerRight() {
		if (isAirborne && !isHurt && !isBlock) {
			// allow Air Strafing (Always update velocity)
			velocityX += AIR_ACCELERATION;
			if (velocityX > AIR_SPEED) velocityX = AIR_SPEED;
			
			// lock Facing Direction (Only turn if NOT attacking)
			if (!isBasic && !isHeavy) {
			    facingRight = true;
			}
		}
	}
	
	public void applyAirDrag() {
	    if (isAirborne && !isHurt && !isBlock) {
	        // reduce velocityX towards 0 when no keys are pressed
	        if (velocityX > 0) {
	            velocityX -= AIR_ACCELERATION;
	            if (velocityX < 0) velocityX = 0; // set velocityX to 0 to avoid jittering
	        } else if (velocityX < 0) {
	            velocityX += AIR_ACCELERATION;
	            if (velocityX > 0) velocityX = 0; // set velocityX to 0 to avoid jittering
	        }
	    }
	}

	// UPDATING HIT BOX
	public void updateHitBox() {
		if (isDeath) {
			playerHitBox = null;
			return;
		}

		double player_x_frame_dist_left = this.x + (144 * SCALE); // looking to the left
		double player_x_frame_dist_right = this.x + (104 * SCALE); // looking to the right
		double player_y_frame_dist = this.y + (80 * SCALE);

		double player_x_hitbox_size = (136 * SCALE);
		double player_y_hitbox_size = (240 * SCALE);


		if(facingRight) {
			if(isHeavy) {
				if(frameIndex >=7 && frameIndex <= 9) {
					player_x_frame_dist_right += (104 * SCALE);
					player_x_hitbox_size = (176 * SCALE);
				}
				else if(frameIndex >=10 && frameIndex <= 15) {
					player_x_frame_dist_right += (104 * SCALE);
					player_x_hitbox_size = (88 * SCALE);
				}
			}
			playerHitBox = new Rectangle2D(player_x_frame_dist_right, player_y_frame_dist, player_x_hitbox_size, player_y_hitbox_size);
		}
		else if(!facingRight) { 
			if(isHeavy) {
				if(frameIndex >=7 && frameIndex <= 9) {
					player_x_frame_dist_left -= (144 * SCALE);
					player_x_hitbox_size = (184 * SCALE);
				}
				else if(frameIndex >=10 && frameIndex <= 15) {
					player_x_frame_dist_left -= (72 * SCALE);
					player_x_hitbox_size = (88 * SCALE);
				}
			}
			playerHitBox = new Rectangle2D(player_x_frame_dist_left, player_y_frame_dist, player_x_hitbox_size, player_y_hitbox_size);
		}
		
	
		if(facingRight) { 
			if(isBasic) {
				if(frameIndex >= 7 && frameIndex <= 12 && isBasic) {
					player_x_frame_dist_right += (104 * SCALE);
					player_x_hitbox_size = (200 * SCALE);
				}
			}
			else if(isHeavy) {
				if(frameIndex >= 10 && frameIndex <= 15) {
					player_x_hitbox_size = (240 * SCALE);
				}
				else if(frameIndex >= 16 && frameIndex <= 19) {
					player_x_hitbox_size = (158 * SCALE);
				}
			}
			playerHitBox = new Rectangle2D(player_x_frame_dist_right, player_y_frame_dist, player_x_hitbox_size, player_y_hitbox_size);
		}
		else if(!facingRight) { 
			if(isBasic) {
				if(frameIndex >= 7 && frameIndex <= 12 && isBasic) {
					player_x_frame_dist_left -= (64 * SCALE);
				}
			}
			else if(isHeavy) {
				if(frameIndex >= 10 && frameIndex <= 15) {
					player_x_frame_dist_left -= (112 * SCALE);
					player_x_hitbox_size = (240 * SCALE);
				}
				else if(frameIndex >= 16 && frameIndex <= 19) {
					player_x_frame_dist_left -= (40 * SCALE);
					player_x_hitbox_size = (176 * SCALE);
				}
			}
			playerHitBox = new Rectangle2D(player_x_frame_dist_left, player_y_frame_dist, player_x_hitbox_size, player_y_hitbox_size);
		}
	}
	

	// UPDATING ATTACK BOX
	public void updateAttackBox() {
		if (isDeath) {
			this.playerAttackBox = null;
			return;
		}

		double basicAttkXFrameDistRight = this.x;
		double basicAttkXFrameDistLeft = this.x;
		double basicAttkYFrameDist = this.y;

		double basicAttkXSize = 0;
		double basicAttkYSize = 0;


		if ((facingRight) && !isHurt && !isBlock) { // looking right
			if((frameIndex == 4 || frameIndex == 5 || frameIndex == 6) && isBasic) {
				basicAttkXFrameDistRight += (240 * SCALE);
				basicAttkYFrameDist += (168 * SCALE);
				basicAttkXSize = (104 * SCALE);
				basicAttkYSize = (40 * SCALE);
			}
			else if(isHeavy && (frameIndex >= 7 && frameIndex <= 9)) {
				basicAttkXFrameDistRight += (208 * SCALE);
				basicAttkYFrameDist += (184 * SCALE);
				basicAttkXSize = (232 * SCALE);
				basicAttkYSize = (40 * SCALE);
			}
			this.playerAttackBox = new Rectangle2D(
					basicAttkXFrameDistRight, 
					basicAttkYFrameDist,
					basicAttkXSize,
					basicAttkYSize);
		}
		else if ((!facingRight)  && !isHurt && !isBlock) { // looking left
			if((frameIndex == 4 || frameIndex == 5 || frameIndex == 6) && isBasic) {
				basicAttkXFrameDistLeft += (40 * SCALE);
				basicAttkYFrameDist += (168 * SCALE);
				basicAttkXSize = (104 * SCALE);
				basicAttkYSize = (40 * SCALE);
			}
			else if(isHeavy && (frameIndex >= 7 && frameIndex <= 9)) {
				basicAttkXFrameDistLeft -= (56 * SCALE);
				basicAttkYFrameDist += (184 * SCALE);
				basicAttkXSize = (232 * SCALE);
				basicAttkYSize = (40 * SCALE);
			}

			this.playerAttackBox = new Rectangle2D(
					basicAttkXFrameDistLeft, 
					basicAttkYFrameDist,
					basicAttkXSize,
					basicAttkYSize);
		}        	
		


	}

	// UPDATE THE CURRENT FRAME BASED ON THE STATE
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

	// STATE RELATED ===========
	public void idle() {
		if(!isBasic && !isHeavy && !isHurt && !isBlock && !isDash && !isWin && !isDeath) { // can't idle during an attack animation
			if (this.state != State.IDLE) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			state = State.IDLE;
			canBlock = true;
			if(whichPlayer == 1) { // player 1
				if(!GameTimer.activeKeys.contains(KeyBinds.P1_BASIC)) {
					canBasic = true; 
				}
				if(!GameTimer.activeKeys.contains(KeyBinds.P1_HEAVY)) {
					canHeavy = true; 
				}
			}
			else if(whichPlayer == 2){ // player 2
				if(!GameTimer.activeKeys.contains(KeyBinds.P2_BASIC)) {
					canBasic = true; 
				}
				if(!GameTimer.activeKeys.contains(KeyBinds.P2_HEAVY)) {
					canHeavy = true; 
				}
			}
		}
	}

	public void moveLeft(int dist) {
		if(!isBasic && !isHeavy && !isHurt && !isBlock && !isDash && !isWin && !isDeath) {
			canBasic = true;
			canHeavy = true;
			canBlock = true;
			if (this.state != State.WALK_LEFT) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			this.state = State.WALK_LEFT;
			this.facingRight = false;
			this.x -= dist;
		}
	}

	public void moveRight(int dist) {
		if(!isBasic && !isHeavy && !isHurt && !isBlock && !isDash && !isWin && !isDeath) {
			canBasic = true;
			canHeavy = true;
			canBlock = true;
			if (this.state != State.WALK_RIGHT) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			this.state = State.WALK_RIGHT;
			this.facingRight = true;
			this.x += dist;
		}
	}

	public void dashRight() {
		if(!isBlock && !isBasic && !isHeavy && !isHurt && !isWin && !isDeath) {
			if (isAirborne && hasAirDashed) return;

			if (this.state != State.DASH_RIGHT) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			this.state = State.DASH_RIGHT;
			this.facingRight = true;
			this.isDash = true;
			this.x += GameTimer.dash_dist;
			
			if (isAirborne) {
			    this.hasAirDashed = true;
			    this.velocityY = 0;
			}
			
			// Boundary check
			this.updateHitBox();
			if (this.playerHitBox != null && this.playerHitBox.getMaxX() > Menu.WINDOW_WIDTH) {
			    this.x -= (this.playerHitBox.getMaxX() - Menu.WINDOW_WIDTH);
			}
		}
	}

	public void dashLeft() {
		if(!isBlock && !isBasic && !isHeavy && !isHurt && !isWin && !isDeath) {
			if (isAirborne && hasAirDashed) return;

			if (this.state != State.DASH_LEFT) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			this.state = State.DASH_LEFT;
			this.facingRight = false;
			this.isDash = true;
			this.x -= GameTimer.dash_dist;
			
			if (isAirborne) {
			    this.hasAirDashed = true;
			    this.velocityY = 0;
			}
			
			// Boundary check
			this.updateHitBox();
			if (this.playerHitBox != null && this.playerHitBox.getMinX() < 0) {
			    this.x += (0 - this.playerHitBox.getMinX());
			}
		}
	}

	public void basicAttk() {
		if (isHurt) {
			basicAttkKeyHeld = true; // Lock the input so it doesn't auto-trigger after hurt ends
			return;
		}
		if(!basicAttkKeyHeld && !isBasic && !isHeavy && !isHurt && !isBlock && !isDash && !isWin && !isDeath) {
			basicAttkKeyHeld = true;
			canBlock = false; // you cant block while attacking
			isBasic = true; // we set to indicate you're attacking
			canBasic = false; // you can't cut your basic attack by another basic attack
			
			if (this.state != State.BASIC) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			state = State.BASIC;
		}
	}

	public void heavyAttk() {
		if (isHurt) {
			heavyAttkKeyHeld = true; // Lock the input so it doesn't auto-trigger after hurt ends
			return;
		}
		if(!heavyAttkKeyHeld && !isHeavy && !isBasic && !isHurt && !isBlock && !isDash && !isWin && !isDeath) {
			heavyAttkKeyHeld = true;
			canBlock = false; // you cant block while attacking
			isHeavy = true; // we set to indicate you're attacking
			canHeavy = false; // you can't cut your basic attack by another basic attack
			
			if (this.state != State.HEAVY) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			state = State.HEAVY;
		}
	}

	public void hurt(int damageType, boolean attackerIsOnLeft) {
		if(!isHurt && !isDeath) { // you cant be chain hurt yeah gets
			// we reset the basic and heavy conditions
			isBasic = false;
			canBasic = true;
			isHeavy = false;
			canHeavy = true;
			isDash = false;
			isBlock = false;

			if (this.state != State.HURT) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			isHurt = true;
			state = State.HURT;

			this.lives -= damageType;
			this.facingRight = !attackerIsOnLeft; // force face attacker
			
			if (isAirborne) {
				velocityY = JUMP_FORCE * 0.5;
				velocityX = (attackerIsOnLeft ? 1 : -1) * (AIR_SPEED * 0.5);
			}

			if (this.lives <= 0) {
			    this.death();
			}
		}
	}

	public void applyAirBlockKnockback(boolean attackerIsOnLeft) {
		if (isAirborne && isBlock) {
			velocityX = (attackerIsOnLeft ? 1 : -1) * AIR_SPEED;
		}
	}

	public void clientHurt() {
		if (!isHurt && !isDeath) {
			isBasic = false;
			canBasic = true;
			isHeavy = false;
			canHeavy = true;
			isDash = false;
			isBlock = false;

			if (this.state != State.HURT) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			isHurt = true;
			state = State.HURT;
		}
	}

	public void block() {
		long now = System.nanoTime();
		if(canBlock && !isBlock && !blockKeyHeld && (now - lastBlockEndTime >= BLOCK_COOLDOWN_NS)) {
			isBlock = true;
			blockKeyHeld = true;

			isHurt = false;

			isBasic = false;
			canBasic = true;
			isHeavy = false;
			canHeavy = true;

			if (this.state != State.BLOCK) {
				this.frameIndex = 0;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			state = State.BLOCK;
		}

	}

	public void releaseBlockKey() {
		// to avoid block spamming
		this.blockKeyHeld = false;
	}

	public void releaseJumpKey() {
		this.jumpKeyHeld = false;
	}

	public void releaseBasicAttkKey() {
		this.basicAttkKeyHeld = false;
	}

	public void releaseHeavyAttkKey() {
		this.heavyAttkKeyHeld = false;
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
			
			if (this.state != State.WIN) {
				this.frameIndex = 1;
				this.lastUpdateTime = System.currentTimeMillis();
			}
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
			
			if (this.state != State.DEATH) {
				this.frameIndex = 1;
				this.lastUpdateTime = System.currentTimeMillis();
			}
			state = State.DEATH;
		}
	}

	// ANIMATION RELATED =========================================
	public void basicAttackAnimation(SpriteSheet sheet) {
		if (frameIndex+1 < sheet.getFrameCount()) {
			frameIndex++;
		} 
		else { // basic animation is finished
			isBasic = false; 
			if (isAirborne) state = State.FALL;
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
			if (isAirborne) state = State.FALL;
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
			if (!NetworkManager.isMultiplayer || NetworkManager.isHost) {
				// facingRight means attacker was on the left, so we knock to the right
				if(facingRight) {
					this.x -= 15;
					this.updateHitBox();
					if(playerHitBox != null && playerHitBox.getMinX() < 0) {
						this.x += (0 - playerHitBox.getMinX());
					}
				}
				else {
					// facingLeft means attacker was on the right, so we knock to the left
					this.x += 15;
					this.updateHitBox();
					if(playerHitBox != null && playerHitBox.getMaxX() > Menu.WINDOW_WIDTH) {
						this.x -= (playerHitBox.getMaxX() - Menu.WINDOW_WIDTH);
					}
				}
			}
		} 
		else { // heavy animation is finished
			isHurt = false; 
			if (isAirborne) state = State.FALL;
		}
	}

	public void blockAnimation(SpriteSheet sheet) {
		if (frameIndex+1 < sheet.getFrameCount()) {
			frameIndex++;
		} 
		else { // animation is finished
			isBlock = false; 
			lastBlockEndTime = System.nanoTime();
			this.idle();
		}
	}

	public void dashAnimation(SpriteSheet sheet) {
		if (frameIndex + 2 < sheet.getFrameCount()) {
			frameIndex += 2;
		} else if (frameIndex + 1 < sheet.getFrameCount()) {
		    frameIndex++;
		}
		else { // animation is finished
			isDash = false; 
			if (isAirborne) {
			    state = State.FALL;
			    frameIndex = 0;
			} else {
			    this.idle();
			}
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
			finishedWin = true;
			// isWin remains true so they hold the final pose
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
		else { // death animation is finished
			// isWin = false; 
			finishedDeath = true;
			// isDeath remains true so they do not resurrect
		}
	}

	private void updateJumpFallAnimation() {
	    // dynamically transition to FALL state on the server when passing the apex exactly
	    if (this.state == State.JUMP && velocityY >= 0) {
	        this.state = State.FALL;
	        this.frameIndex = 0;
	        this.lastUpdateTime = System.currentTimeMillis();
	    }

	    if (this.state == State.JUMP) {
	        // 4 frames are for upward velocity
	        double ratio = Math.abs(velocityY) / Math.abs(JUMP_FORCE); 
	        double progress = 1.0 - ratio; 
	        frameIndex = (int) Math.min(3, Math.max(0, progress * 4));
	    } else if (this.state == State.FALL) {
	        // 4 frames for the downward fall
	        double expectedMaxFall = GRAVITY * TARGET_APEX_FRAMES; 
	        double progress = velocityY / expectedMaxFall;
	        frameIndex = (int) Math.min(3, Math.max(0, progress * 4));
	    }
	}

	public void updatePlayer() {
		long now = System.currentTimeMillis();
		if (NetworkManager.isMultiplayer && !NetworkManager.isHost) {
			// Client-side animation lock for Dash (allows dash to run locally bypassing network jitter)
			if (now - lastUpdateTime > FRAME_DURATION) {
				SpriteSheet sheet = getCurrentSheet();
				if (state == State.DASH_RIGHT || state == State.DASH_LEFT) {
					dashAnimation(sheet);
				}
				lastUpdateTime = now;
			}
			return;
		}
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
			else if (state == State.JUMP || state == State.FALL) {
	            updateJumpFallAnimation(); // let velocity handle the frames
	        }
			else {
				frameIndex = (frameIndex + 1) % sheet.getFrameCount();  
			}    	

			lastUpdateTime = now;
		}
	}

	// PLAYER RENDER
	public void render(GraphicsContext gc) {
		SpriteSheet sheet = getCurrentSheet();
		double frameWidth = sheet.getFrameWidth();
		double frameHeight = sheet.getFrameHeight();

		double drawX = x; 
		double scaleX = 1;


		// adjust the heavy animation
		if((facingRight) && state == State.HEAVY) {
			drawX = x - (48 * SCALE);
		}

		// we flip the image depending on direction
		if ((!facingRight) && state != State.WALK_LEFT && state != State.WALK_RIGHT
				&& state != State.DASH_LEFT && state != State.DASH_RIGHT) { 
			// adjust heavy animation
			if(state == State.HEAVY) {
				scaleX = -1; 
				drawX = x + (frameWidth * SCALE) - (80 * SCALE);
			}
			else {
				scaleX = -1; 
				drawX = x + (frameWidth * SCALE);
			}

		}
		

		gc.save(); 
		gc.scale(scaleX, 1); 
		if(state == State.HEAVY && !isHurt) { // this is for the animation for the heavy attack, since it is split into two
			gc.drawImage(sheet.getImage(),
					(frameIndex/2) * frameWidth, 0,
					frameWidth, frameHeight,
					drawX * scaleX, y, 
					frameWidth * SCALE, frameHeight * SCALE);
		}

		else {
			gc.drawImage(sheet.getImage(),
					(frameIndex) * frameWidth, 0,
					frameWidth, frameHeight,
					drawX * scaleX, y, 
					frameWidth * SCALE, frameHeight * SCALE);
		}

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
		case BLOCK: return this.blockSheet;
		case HURT: return this.hurtSheet;
		case DASH_LEFT: return this.dashSheetLeft;
		case DASH_RIGHT: return this.dashSheetRight;
		case JUMP: return this.jumpSheet;
		case FALL: return this.fallSheet;
		case WIN: return this.winSheet;
		case DEATH: return this.deathSheet;
		default: return this.idleSheet;
		}
	}

	// SETTERS AND GETTERS ======================================================================================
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
	
	public void setY(int dist) {
	    this.y = dist;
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

	public void setIsHurt(boolean hurt) {
		this.isHurt = hurt;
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
		this.isDeath = false;
		this.isHurt = false;
		this.isWin = false;
		this.finishedDeath = false;
		this.finishedWin = false;
		this.isBasic = false;
		this.isHeavy = false;
		this.isBlock = false;
		this.isDash = false;
		this.state = State.IDLE;
		this.frameIndex = 0;
	}

	public void setLives(int d) {
		this.lives += d; 
	}

	public void setLivesExact(int d) {
		this.lives = d;
	}

	public int getWinRounds() {
		return this.winRounds;
	}

	public void setWinRounds(int d) {
		this.winRounds = d; 
	}

	public long getStartAttackTime() {
		return this.startAttackTime;
	}

	public void setStartAttackTime(long b) {
		this.startAttackTime = b;
	}

	public int getStateOrdinal() {
		return this.state.ordinal();
	}

	public void setStateOrdinal(int ordinal) {
		if (ordinal >= 0 && ordinal < State.values().length) {
			this.state = State.values()[ordinal];
		}
	}

	public void setFrameIndex(int index) {
		this.frameIndex = index;
	}

	public boolean isFacingRight() {
		return this.facingRight;
	}

	public void setFacingRight(boolean facingRight) {
		this.facingRight = facingRight;
	}

	public void setVelocityY(double velocityY) {
		this.velocityY = velocityY;
	}

	public void setIsDash(boolean isDash) {
		this.isDash = isDash;
	}
}