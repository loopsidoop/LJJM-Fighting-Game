package testing;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

public class Main extends Application {
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final long FRAME_DURATION = 1000 / 60; 

    private GraphicsContext gc;
    private Set<KeyCode> activeKeys = new HashSet<>();
    private long lastFrameTime = 0;

    private Player player;

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        gc = canvas.getGraphicsContext2D();

        player = new Player(100, 100);

        Scene scene = new Scene(new StackPane(canvas), WIDTH, HEIGHT);
        scene.setOnKeyPressed(e -> activeKeys.add(e.getCode()));
        scene.setOnKeyReleased(e -> activeKeys.remove(e.getCode()));
       
        stage.setScene(scene);
        stage.setTitle("Hi lumak");
        stage.show();

        AnimationTimer gameTimer= new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
                    update();
                    render();
                    lastFrameTime = now;
                    System.out.println(activeKeys);
                    System.out.println(player.canPunch);
                    System.out.println(player.canStrongPunch);
                }
            }
        };
        gameTimer.start();
    }

    private void update() {
        if (activeKeys.contains(KeyCode.A)) {
            player.moveLeft();
        } else if (activeKeys.contains(KeyCode.D)) {
            player.moveRight();
        } else if (activeKeys.contains(KeyCode.F) && player.canPunch) {
            player.punch();
        } else {
            player.idle(activeKeys);
        }

        player.update(activeKeys);
    }

    private void render() {
        gc.clearRect(0, 0, WIDTH, HEIGHT);
        player.render(gc);
    }

    public static void main(String[] args) {
        launch();
    }
}

class Player {
    private double x, y;
    private int frameIndex = 0;
    private long lastUpdateTime = 0;
    private static final long FRAME_DURATION = 1000 / 60; 

    private static final long STRONG_PUNCH_THRESHOLD = 1000;
    private long startPunchTime;
    
    private enum State { IDLE, WALK_LEFT, WALK_RIGHT, QUICK_PUNCH, STRONG_PUNCH }
    private State state = State.IDLE;

    private final SpriteSheet idleSheet = new SpriteSheet("idle.png", 8, 512, 512);
    private final SpriteSheet walkLeftSheet = new SpriteSheet("walk-left.png", 10, 512, 512);
    private final SpriteSheet walkRightSheet = new SpriteSheet("walk-right.png", 10, 512, 512);
    private final SpriteSheet quickPunchSheet = new SpriteSheet("punch.png", 10, 512, 512);
    private final SpriteSheet strongPunchSheet = new SpriteSheet("strong-punch.png", 8, 512, 512);

    public boolean isPunching = false;
    public boolean canPunch = true;
    public boolean canStrongPunch = false;

    public Player(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void moveLeft() {
        if (!isPunching) {
        	canPunch = true;
            state = State.WALK_LEFT;
            x -= 5;
        }
    }

    public void moveRight() {
        if (!isPunching) {
        	canPunch = true;
            state = State.WALK_RIGHT;
            x += 5;
        }
    }

    public void punch() {
        if (!isPunching) {
            isPunching = true;
            canPunch = false;
            frameIndex = 0;
            state = State.QUICK_PUNCH; 
            startPunchTime = System.currentTimeMillis();
        }
    }
    
    public void strongPunch() {
        if (!isPunching) {
            isPunching = true;
            canPunch = false;
            frameIndex = 0;
            state = State.STRONG_PUNCH; 
        }
    }
    
    public void idle(Set<KeyCode> activeKeys) {
        if (!isPunching) {
            state = State.IDLE;
            if (!activeKeys.contains(KeyCode.F)) {
            	startPunchTime = 0;
            	canPunch = true;
            	if (canStrongPunch) strongPunch();
            }
        }
    }

    public void update(Set<KeyCode> activeKeys) {
        long now = System.currentTimeMillis();
        // System.out.println(now - startPunchTime);
        if (now - startPunchTime > STRONG_PUNCH_THRESHOLD && activeKeys.contains(KeyCode.F)) canStrongPunch = true;
        if (now - lastUpdateTime > FRAME_DURATION) {
            SpriteSheet sheet = getCurrentSheet();
            if (isPunching) {
            	if (frameIndex+1 < sheet.getFrameCount()) {
            		frameIndex++;
            	} else {
            		isPunching = false;   
            		canStrongPunch = false;
            	}
            } else {
            	frameIndex = (frameIndex + 1) % sheet.getFrameCount();            	
            }
            lastUpdateTime = now;
        }
    }

    public void render(GraphicsContext gc) {
        SpriteSheet sheet = getCurrentSheet();
        gc.drawImage(sheet.getImage(),
                frameIndex * sheet.getFrameWidth(), 0,
                sheet.getFrameWidth(), sheet.getFrameHeight(),
                x, y, sheet.getFrameWidth(), sheet.getFrameHeight());
    }

    private SpriteSheet getCurrentSheet() {
        switch (state) {
            case WALK_LEFT: return walkLeftSheet;
            case WALK_RIGHT: return walkRightSheet;
            case QUICK_PUNCH: return quickPunchSheet;
            case STRONG_PUNCH: return strongPunchSheet;
            default: return idleSheet;
        }
    }
}

class SpriteSheet {
    private final Image sheetImage;
    private final int frameCount;
    private final int frameWidth;
    private final int frameHeight;

    public SpriteSheet(String filePath, int frameCount, int frameWidth, int frameHeight) {
        this.sheetImage = new Image(filePath);
        this.frameCount = frameCount;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
    }

    public Image getImage() {
        return sheetImage;
    }

    public int getFrameCount() {
        return frameCount;
    }

    public int getFrameWidth() {
        return frameWidth;
    }

    public int getFrameHeight() {
        return frameHeight;
    }
}
