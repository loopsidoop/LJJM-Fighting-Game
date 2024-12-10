package application;

import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Guide extends AnimationTimer {
    private Stage stage;
    private Scene scene;
    private StackPane root;

    private GraphicsContext gc;
    private Canvas canvas;

    // for keeping track of frames
    private int frameIndex = 0;
    private long lastUpdateTime = 0;
    private long lastFrameTime = 0;
    private static final long FRAME_DURATION = 1000 / 24;
    
    // button image
    private Image backImg = new Image(getClass().getResource("/bgImage/backBtn.png").toExternalForm());

    // bg image
    private Image bgImg = new Image(getClass().getResource("/bgImage/guideBg.png").toExternalForm()); 
    
    // spawn positions
    private int ninjaX = 70;
    private int boxerX = 450;
    private int knightX = 850; 
    private int y = 300;
    
    // sprite sheets
    private SpriteSheet boxerIdle = new SpriteSheet(this.boxerX, this.y,"/player/BoxerIdle.png", 14, 384, 384);
    private SpriteSheet knightIdle = new SpriteSheet(this.knightX, this.y,"/player/KnightIdle.png", 14, 384, 384);
    private SpriteSheet ninjaIdle = new SpriteSheet(this.ninjaX, this.y,"/player/NinjaIdleLock.png", 14, 384, 384);
    
    // CONSTRUCTOR
    public Guide(Stage stage) {
        this.stage = stage;

        this.root = new StackPane();
        this.scene = new Scene(root);

        this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        this.gc = this.canvas.getGraphicsContext2D();

        scene.setOnKeyPressed(e -> handleKeyPress(e.getCode())); // can be deleted
        
        // back button
        Button btnBack = new Button();
        ImageView btnBackImg = new ImageView(backImg);
		btnBack.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
		btnBack.setGraphic(btnBackImg);
		StackPane.setAlignment(btnBack, Pos.TOP_LEFT);  
	    btnBack.setTranslateX(50);  
	    btnBack.setTranslateY(50); 

		// animate button
		animateBtn(btnBack);

		// set action to button when clicked
		btnBack.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				switchToMainMenu(stage);
			}
		});
        
		this.root.getChildren().add(this.canvas);
		this.root.getChildren().add(btnBack);

        this.setStage();
        this.start();
    }

    public void setStage() {
        stage.setScene(this.scene);
        stage.show();
    }

    public Scene getScene() {
        return scene;
    }

    private static void animateBtn(Button btnBack) {
		// button animation
		btnBack.setOnMouseEntered(new EventHandler<javafx.scene.input.MouseEvent>() {
			@Override
			public void handle(javafx.scene.input.MouseEvent e) {
				btnBack.setScaleX(1.2); 
				btnBack.setScaleY(1.2); 
			}
		});
		btnBack.setOnMouseExited(new EventHandler<javafx.scene.input.MouseEvent>() {
			@Override
			public void handle(javafx.scene.input.MouseEvent e) {
				btnBack.setScaleX(1.0);
				btnBack.setScaleY(1.0);
			}
		});
	}
    
    private void switchToMainMenu(Stage stage) {
		Menu menu = new Menu(this.stage, true);
		this.stage.setScene(menu.getScene());
	}
    
    // handle key presses
    private void handleKeyPress(KeyCode key) {
        // hmmmm parang nakakatamad gawin
    }
    
    private void update() {
        long now = System.currentTimeMillis();

        // animation update
        SpriteSheet sheet = boxerIdle;
        if (now - lastUpdateTime > FRAME_DURATION) {
            frameIndex = (frameIndex + 1) % sheet.getFrameCount();
            lastUpdateTime = now;
        }
    }

    private void render() {
        gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        gc.drawImage(bgImg, 0, 0); // set bg
        
        // draw the boxer sprite
        gc.drawImage(boxerIdle.getImage(),
                frameIndex * boxerIdle.getFrameWidth(), 0,
                boxerIdle.getFrameWidth(), boxerIdle.getFrameHeight(),
                boxerX, y, boxerIdle.getFrameWidth(), boxerIdle.getFrameHeight());

        // knight
        gc.drawImage(knightIdle.getImage(),
                frameIndex * knightIdle.getFrameWidth(), 0,
                knightIdle.getFrameWidth(), knightIdle.getFrameHeight(),
                knightX, y, knightIdle.getFrameWidth(), knightIdle.getFrameHeight());

        // ninja
        gc.drawImage(ninjaIdle.getImage(),
                frameIndex * ninjaIdle.getFrameWidth(), 0,
                ninjaIdle.getFrameWidth(), ninjaIdle.getFrameHeight(),
                ninjaX, y, ninjaIdle.getFrameWidth(), ninjaIdle.getFrameHeight());
    }
    
    @Override
    public void handle(long now) {
        if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
            this.update();
            this.render();
            lastFrameTime = now;
        }
    }
}