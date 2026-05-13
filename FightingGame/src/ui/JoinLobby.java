package ui;

import game.NetworkManager;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class JoinLobby extends AnimationTimer {
    private Stage stage;
    private Scene scene;
    private StackPane root;
    private Canvas canvas;
    private GraphicsContext gc;

    private Image bgImg = new Image(getClass().getResource("/resources/images/background/game/cityClean.png").toExternalForm());

    private ListView<String> serverList;

    private long lastFrameTime = 0;
    private static final long FRAME_DURATION = 1000 / 24;

    public JoinLobby(Stage stage) {
        this.stage = stage;
        this.root = new StackPane();
        this.scene = new Scene(root, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);

        this.canvas = new Canvas(Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
        this.gc = this.canvas.getGraphicsContext2D();

        VBox vbox = new VBox(20);
        vbox.setAlignment(Pos.CENTER);
        vbox.setMaxWidth(400);

        Text title = new Text("Local Servers");
        title.setFont(Font.font("Verdana", FontWeight.BOLD, 30));
        title.setFill(Color.WHITE);

        serverList = new ListView<>();
        serverList.setPrefHeight(300);

        HBox btnBox = new HBox(20);
        btnBox.setAlignment(Pos.CENTER);

        Button btnConnect = new Button("Connect");
        btnConnect.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        btnConnect.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
        
        Button btnBack = new Button("Back");
        btnBack.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        btnBack.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");

        Menu.animateBtn(btnConnect);
        Menu.animateBtn(btnBack);

        btnBox.getChildren().addAll(btnConnect, btnBack);
        vbox.getChildren().addAll(title, serverList, btnBox);

        this.root.getChildren().addAll(this.canvas, vbox);

        btnBack.setOnAction(e -> {
            NetworkManager.stopDiscoveryClient();
            switchToMainMenu();
        });

        btnConnect.setOnAction(e -> {
            String selectedIp = serverList.getSelectionModel().getSelectedItem();
            if (selectedIp != null) {
                NetworkManager.stopDiscoveryClient();
                connectToServer(selectedIp);
            }
        });

        this.setStage();
        this.start();

        // start discovering hosts
        NetworkManager.startDiscoveryClient((ip) -> {
            if (!serverList.getItems().contains(ip)) {
                serverList.getItems().add(ip);
            }
        });
    }

    private void connectToServer(String ip) {
        Alert connecting = new Alert(AlertType.INFORMATION, "Connecting to " + ip + ":12345...");
        connecting.setTitle("Joining Game");
        connecting.setHeaderText("Connecting...");
        connecting.show();

        NetworkManager.startClient(ip, 12345, () -> {
            connecting.close();
            startGameScene();
        }, () -> {
            connecting.close();
            Alert err = new Alert(AlertType.ERROR, "Failed to connect to host.");
            err.showAndWait();
            // Resume discovery if failed
            NetworkManager.startDiscoveryClient((newIp) -> {
                if (!serverList.getItems().contains(newIp)) {
                    serverList.getItems().add(newIp);
                }
            });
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
        gc.drawImage(bgImg, 0, 0, Menu.WINDOW_WIDTH, Menu.WINDOW_HEIGHT);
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
