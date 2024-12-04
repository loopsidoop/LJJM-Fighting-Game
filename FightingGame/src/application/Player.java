package application;

import java.util.Set;


import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

public class Player implements Runnable{

	private double x, y;
    private int frameIndex = 0;
    private long lastUpdateTime = 0;
    
    private static final long FRAME_DURATION = 1000 / 24; 
    
    private enum State { IDLE, WALK_LEFT, WALK_RIGHT, QUICK_PUNCH, STRONG_PUNCH }
    private State state = State.IDLE;

//    private SpriteSheet idleSheet;
    
    private SpriteSheet idleSheet;
    private final SpriteSheet walkLeftSheet = new SpriteSheet("/player/walkleft.png", 8, 384, 384);
    private final SpriteSheet walkRightSheet = new SpriteSheet("/player/walkright.png", 8, 384, 384);
//    private final SpriteSheet quickPunchSheet = new SpriteSheet("punch.png", 10, 512, 512);
    
    private boolean isFlipped;

	private String charImageFilePath;

    public Player(double x, double y, String charImageFilePath, boolean flip) {
        this.x = x;
        this.y = y;
        this.isFlipped = flip;
        
        // set the image
//        this.charImageFilePath = charImageFilePath;
        this.idleSheet = new SpriteSheet(charImageFilePath, 10, 384, 384);
        System.out.println(this.idleSheet.getFrameCount());
    }
    
    
    
	@Override
	public void run() {
		this.update();
		
	}

	public void idle() {
		state = State.IDLE;
    }
	
	public void moveLeft() {
        state = State.WALK_LEFT;
        x -= 10;
        
    }

    public void moveRight() {
        state = State.WALK_RIGHT;
        x += 10;
    }
	
	public void update() {
        long now = System.currentTimeMillis();
		if (now - lastUpdateTime > FRAME_DURATION) {
        	SpriteSheet sheet = getCurrentSheet();
            frameIndex = (frameIndex + 1) % sheet.getFrameCount();            	
            lastUpdateTime = now;
        }
    }
	
	public void render(GraphicsContext gc) {
        SpriteSheet sheet = getCurrentSheet();
        double frameWidth = sheet.getFrameWidth();
        double frameHeight = sheet.getFrameHeight();

        double drawX = x; 
        double scaleX = 1;
        if (this.isFlipped == true && this.state == state.IDLE) {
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
        gc.restore();
    }

	private SpriteSheet getCurrentSheet() {
        switch (state) {
        case WALK_LEFT: return walkLeftSheet;
        case WALK_RIGHT: return walkRightSheet;
        default: return this.idleSheet;
    }
	}


}
