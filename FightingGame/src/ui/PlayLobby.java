package ui;

import game.NetworkManager;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class PlayLobby extends AnimationTimer {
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
    
    // button images
    private Image backImg  = new Image(getClass().getResource("/resources/images/ui/buttons/backBtn.png").toExternalForm());
    private Image hostImg  = new Image(getClass().getResource("/resources/images/ui/buttons/hostBtn.png").toExternalForm());
    private Image joinImg  = new Image(getClass().getResource("/resources/images/ui/buttons/joinBtn.png").toExternalForm());
    private Image localImg = new Image(getClass().getResource("/resources/images/ui/buttons/localBtn.png").toExternalForm());

    // bg image
    private Image bgImg = new Image(getClass().getResource("/resources/images/background/lobbyBg.png").toExternalForm());
    
    public PlayLobby(Stage stage) {
        this.stage = stage;

        this.root = new StackPane();
        this.scene = new Scene(root);

        this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        this.gc = this.canvas.getGraphicsContext2D();
        
        // back button
        Button btnBack = new Button();
        ImageView btnBackImg = new ImageView(backImg);
		btnBack.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // make transparent background
		btnBack.setGraphic(btnBackImg);
		StackPane.setAlignment(btnBack, Pos.TOP_LEFT);  
	    btnBack.setTranslateX(50);  
	    btnBack.setTranslateY(50); 
	    
		// host button
		Button btnHost = new Button();
		btnHost.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
		btnHost.setGraphic(new ImageView(hostImg));

		// join button
		Button btnJoin = new Button();
		btnJoin.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
		btnJoin.setGraphic(new ImageView(joinImg));

		// local button
		Button btnLocal = new Button();
		btnLocal.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
		btnLocal.setGraphic(new ImageView(localImg));

		// group the three buttons horizontally
		HBox btnGroup = new HBox(40, btnHost, btnJoin, btnLocal);
		btnGroup.setAlignment(Pos.CENTER);
		StackPane.setAlignment(btnGroup, Pos.CENTER);
		btnGroup.setTranslateY(50);

		// animate the buttons
		Menu.animateBtn(btnBack);
		Menu.animateBtn(btnHost);
		Menu.animateBtn(btnJoin);
		Menu.animateBtn(btnLocal);

		// set action to button when the buttons are clicked
		btnBack.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				switchToMainMenu(stage);
			}
		});
				
		// set action to buttons when clicked
		btnHost.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				Menu.songPlaying = false; 
				HostLobby hostLobby = new HostLobby(stage);
			}
		});

		btnJoin.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				Menu.songPlaying = false; 
				JoinLobby joinLobby = new JoinLobby(stage);
			}
		});

		btnLocal.setOnAction(new EventHandler<ActionEvent>() {
			public void handle(ActionEvent e) {
				NetworkManager.isMultiplayer = false;
				startGameScene();
			}
		});
		
		this.root.getChildren().addAll(canvas, btnBack, btnGroup);

        this.setStage();
        this.start();
    }
    
    private void switchToMainMenu(Stage stage) {
		Menu menu = new Menu(this.stage, true);
		this.stage.setScene(menu.getScene());
	}
    
    
	private void startGameScene() {
		// we set songPlaying to true so that when we switch back to Menu, we play the song
		if(Menu.songPlaying == false) Menu.songPlaying = true;
		
		// stop the song so we can play our own song for gametimer and gameover
		Menu.mediaPlayer.stop(); 
		
		Select select = new Select(stage);
		stage.setScene(select.getScene());
	}
    
    // which part of the image to show
    private void update() {
        long now = System.currentTimeMillis();

    }

    
    // actually render/draw the images
    private void render() {
        gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        gc.drawImage(bgImg, 0, 0); // set bg
        
    }
    
    @Override
    public void handle(long now) {
        if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
            this.update();
            this.render();
            lastFrameTime = now;
        }
    }
    
    // SCENE AND STAGE GETTERS ----------------------------------------------------------
    public void setStage() {
        stage.setScene(this.scene);
        stage.show();
    }

    public Scene getScene() {
        return scene;
    }
    
}
