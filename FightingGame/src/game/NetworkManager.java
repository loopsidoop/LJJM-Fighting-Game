package game;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class NetworkManager {
    public static boolean isMultiplayer = false;
    public static boolean isHost = false;
    public static boolean isInjecting = false;
    public static Stage stage;

    private static Socket socket;
    private static ObjectOutputStream out;
    private static ObjectInputStream in;

    public static void startHost(int port, Runnable onConnected) {
        isMultiplayer = true;
        isHost = true;
        new Thread(() -> {
            try {
            	ServerSocket serverSocket = new ServerSocket(port);
                socket = serverSocket.accept();
                setupStreams();
                Platform.runLater(onConnected);
            } catch (IOException e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    System.out.println("Host error: " + e.getMessage());
                });
            }
        }).start();
    }

    public static void startClient(String ip, int port, Runnable onConnected, Runnable onError) {
        isMultiplayer = true;
        isHost = false;
        new Thread(() -> {
            try {
                socket = new Socket(ip, port);
                setupStreams();
                Platform.runLater(onConnected);
            } catch (IOException e) {
                e.printStackTrace();
                Platform.runLater(onError);
            }
        }).start();
    }

    private static void setupStreams() throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream()); // sends out data 
        out.flush(); // Flush the ObjectOutputStream header immediately 
        in = new ObjectInputStream(socket.getInputStream()); // pauses until it receives

        Thread receiveThread = new Thread(() -> {
            try {
                while (true) {
                    boolean pressed = in.readBoolean();
                    String codeName = in.readUTF();
                    KeyCode code = KeyCode.valueOf(codeName);

                    Platform.runLater(() -> {
                        if (stage != null && stage.getScene() != null) {
                            Scene scene = stage.getScene();
                            isInjecting = true;
                            Event.fireEvent(scene, new KeyEvent(
                                    pressed ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED,
                                    "", "", code, false, false, false, false
                            ));
                            isInjecting = false;
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        receiveThread.setDaemon(true);
        receiveThread.start();
    }

    public static void sendKeyEvent(boolean pressed, KeyCode code) {
        if (out != null) {
            try {
                out.writeBoolean(pressed); // true if key is pressed, false if released
                out.writeUTF(code.name()); // converts Keycode (KeyCode.UP) into string ("UP") and send
                out.flush(); // push data across the network IMMEDIATELY
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
