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
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class HostLobby extends AnimationTimer {
    private Stage stage;
    private Scene scene;
    private StackPane root;
    private Canvas canvas;
    private GraphicsContext gc;

    private Image bgImg = new Image(getClass().getResource("/resources/images/background/game/cityClean.png").toExternalForm());

    // for keeping track of frames
    private long lastFrameTime = 0;
    private static final long FRAME_DURATION = 1000 / 24;

    public HostLobby(Stage stage) {
        this.stage = stage;
        this.root = new StackPane();
        this.scene = new Scene(root, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);

        this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        this.gc = this.canvas.getGraphicsContext2D();

        // Waiting text
        Text waitingText = new Text("Waiting for opponent...");
        waitingText.setFont(Font.loadFont(getClass().getResource("/resources/font/pixelFont.ttf").toExternalForm(), 40));
        waitingText.setFill(Color.WHITE);
        StackPane.setAlignment(waitingText, Pos.CENTER);
        waitingText.setTranslateY(-50);

        // Display IP Address
        String localIp = "Unknown IP";
        try {
            localIp = java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {}
        Text ipText = new Text("Your IP: " + localIp);
        ipText.setFont(Font.loadFont(getClass().getResource("/resources/font/pixelFont.ttf").toExternalForm(), 20));
        ipText.setFill(Color.LIGHTGRAY);
        StackPane.setAlignment(ipText, Pos.CENTER);
        ipText.setTranslateY(0);

        // Cancel button
        Image cancelImg = new Image(getClass().getResource("/resources/images/ui/buttons/cancelBtn.png").toExternalForm());
        Button btnCancel = new Button();
        btnCancel.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        btnCancel.setGraphic(new ImageView(cancelImg));
        StackPane.setAlignment(btnCancel, Pos.CENTER);
        btnCancel.setTranslateY(50);

        Menu.animateBtn(btnCancel);

        btnCancel.setOnAction(new EventHandler<ActionEvent>() {
            public void handle(ActionEvent e) {
                NetworkManager.stopHost();
                switchToMainMenu();
            }
        });

        this.root.getChildren().addAll(this.canvas, waitingText, ipText, btnCancel);

        this.setStage();
        this.start();

        // Start network host on port 12345
        NetworkManager.startHost(12345, () -> {
            startGameScene();
        });
    }

    private void switchToMainMenu() {
        this.stop();
        Menu menu = new Menu(this.stage, true);
        this.stage.setScene(menu.getScene());
    }

    private void startGameScene() {
        this.stop();
        if(Menu.songPlaying == false) Menu.songPlaying = true;
        if(Menu.mediaPlayer != null) Menu.mediaPlayer.stop(); 
        
        Select select = new Select(this.stage);
        this.stage.setScene(select.getScene());
    }

    private void render() {
        gc.clearRect(0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        gc.drawImage(bgImg, 0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT); // set bg
    }

    @Override
    public void handle(long now) {
        if (now - lastFrameTime >= FRAME_DURATION * 1_000_000) {
            this.render();
            lastFrameTime = now;
        }
    }

    public void setStage() {
        stage.setScene(this.scene);
        stage.show();
    }

    public Scene getScene() {
        return scene;
    }
}
