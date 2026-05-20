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
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class NetworkManager {
    public static boolean isMultiplayer = false;
    public static boolean isHost = false;
    public static boolean isInjecting = false;
    public static Stage stage;

    public static final byte PACKET_KEY_EVENT = 1;
    public static final byte PACKET_ARENA_UPDATE = 2;
    public static final byte PACKET_CLIENT_READY = 3;
    public static final byte PACKET_START_GAME = 4;
    public static final byte PACKET_JOIN_ACCEPT = 5;
    public static final byte PACKET_LOBBY_FULL = 6;

    public static final byte PACKET_PLAY_AGAIN = 7;
    public static final byte PACKET_OPPONENT_LEFT = 8;
    public static final byte PACKET_MATCH_OVER = 9;
    public static final byte PACKET_CHAT = 10;

    public static Consumer<String> onArenaUpdate;
    public static Consumer<String> onChatMessage;
    public static java.util.function.Consumer<Integer> onClientReady;
    public static java.util.function.Consumer<Integer> onMatchOver;
    public static Runnable onStartGame;
    public static Runnable onPlayAgain;
    public static Runnable onOpponentLeft;

    public static int localPlayerId = 1; // 1 = Host, 2,3,4 = Clients
    
    // Server variables
    public static class ClientConnection {
        public Socket socket;
        public ObjectOutputStream out;
        public ObjectInputStream in;
        public int playerId;
        public InetAddress udpAddress;
        public int udpPort = -1; 
        
        public ClientConnection(Socket socket, int playerId) {
            this.socket = socket;
            this.playerId = playerId;
        }
    }
    public static ClientConnection connectedClient;
    private static ServerSocket serverSocket;
    
    // Client variables
    private static Socket clientSocket;
    private static ObjectOutputStream clientOut;
    private static ObjectInputStream clientIn;

    // Discovery
    private static volatile boolean isBroadcasting = false;
    private static volatile boolean isListening = false;
    private static DatagramSocket discoverySocket;

    // UDP Game Sync
    public static DatagramSocket udpGameSocket;
    private static Thread udpListenerThread;

    public static void startHost(int port, Runnable onConnected) {
        stopHost(); // Clean up any hanging sockets
        isMultiplayer = true;
        isHost = true;
        isBroadcasting = true;
        localPlayerId = 1;
        connectedClient = null;

        // opens a UDP port, will be used in the HOST broadcasting some stuff
        try {
            udpGameSocket = new DatagramSocket(null); 
            // reuse the port
            udpGameSocket.setReuseAddress(true);
            udpGameSocket.bind(new java.net.InetSocketAddress(port));
        } catch(Exception e) {
            e.printStackTrace();
        }

        // let's listen for UDP data
        startUdpListener();

        // thread for LAN discovery (UDP)
        new Thread(() -> {
        	// temporary UDP socket for client connection to host
            InetAddress lanIp = getLocalLanIp();
            try (DatagramSocket udpSocket = lanIp != null
                    ? new DatagramSocket(new java.net.InetSocketAddress(lanIp, 0))
                    : new DatagramSocket()) {
                udpSocket.setBroadcast(true); // host can broadcast its ip to client
                String msg = "GAME_SERVER_ACTIVE_LABAN_JAN"; // secret ping message hehehe
                byte[] buffer = msg.getBytes();

                while (isBroadcasting) {
                    try {
                    	// package secret msg and targets the broadcast address on port 8888
                        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, InetAddress.getByName("255.255.255.255"), 8888);
                        // let's send the packet to the broadcast address
                        udpSocket.send(packet);
                    } catch (Exception e) {}
                    Thread.sleep(1500); // pause the thread to avoid spamming too much
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        // let check for client connection (TCP)
        new Thread(() -> {
            try {
            	// main TCP server	
                serverSocket = new ServerSocket();
                // reuse the port
                serverSocket.setReuseAddress(true);
                serverSocket.bind(new java.net.InetSocketAddress(port));
                // first client join has player id 2
                // pause this thread until a client joins
                Socket client = serverSocket.accept();
                // create a client object using the client socket and its id
                ClientConnection conn = new ClientConnection(client, 2);
                // attach the output streams so the socket
                conn.out = new ObjectOutputStream(client.getOutputStream());
                // ensures the headers are sent immediately
                conn.out.flush();
                // attach the input streams so the socket
                conn.in = new ObjectInputStream(client.getInputStream());
                
                // host sends PACKET_JOIN_ACCEPT = 5 to client to tell
                // the connection is secured
                conn.out.writeByte(PACKET_JOIN_ACCEPT);
                // host sends the client their id
                conn.out.writeInt(conn.playerId);
                conn.out.flush();
                
                // save the new client
                connectedClient = conn;
                
                // start a new thread that listens to whatever the new client says
                startHostClientListener(conn);

                isBroadcasting = false;
                
                // notify client that lobby is full/ready
                connectedClient.out.writeByte(PACKET_LOBBY_FULL);
                connectedClient.out.flush();
                
                // execute the changes in the main application thread when ready
                Platform.runLater(onConnected);
            } catch (SocketException e) {
                System.out.println("Host cancelled");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // host listens to the client
    private static void startHostClientListener(ClientConnection conn) {
    	// create new bg thread
        Thread t = new Thread(() -> {
            try {
                while (true) {
                	// waits for what data type did the client sent
                	// refer to line 29-34
                    byte packetType = conn.in.readByte();
                    // does the actual processing
                    handleIncomingTCPPacket(packetType, conn.in, conn);
                }
            } catch(Exception e) {
                e.printStackTrace();
            }
        });
        // this is a bg task, so when main application is closed, stop the thread
        t.setDaemon(true);
        t.start();
    }

    public static void stopHost() {
        isBroadcasting = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            if (udpGameSocket != null && !udpGameSocket.isClosed()) {
                udpGameSocket.close();
            }
            // close sockets of client
            if (connectedClient != null && connectedClient.socket != null && !connectedClient.socket.isClosed()) {
                connectedClient.socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // client searches for the ip sent by the host on port 8888
    // (done in JoinLobby.java)
    public static void startDiscoveryClient(Consumer<String> onHostFound) {
        isListening = true;
        new Thread(() -> {
            try {
            	// opens a UDP socket exactly on port 8888, which is where the host is sending its broadcast pings.
                discoverySocket = new DatagramSocket(null);
                // reuse port
                discoverySocket.setReuseAddress(true);
                discoverySocket.bind(new java.net.InetSocketAddress(8888));
                byte[] buffer = new byte[256];

                while (isListening) {
                	// create the empty packet 
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    // pauses thread until a packet is received from host
                    // refer to first thread in startHost()
                    discoverySocket.receive(packet);
                    
                    // convert the packet into string
                    String msg = new String(packet.getData(), 0, packet.getLength());
                    // checks the secret msg if correct
                    if ("GAME_SERVER_ACTIVE_LABAN_JAN".equals(msg)) {
                        String ip = packet.getAddress().getHostAddress();
                        Platform.runLater(() -> onHostFound.accept(ip));
                    }
                }
            } catch (SocketException e) {
                System.out.println("Discovery cancelled");
            } catch (Exception e) {
                if (isListening) e.printStackTrace();
            } finally {
                if (discoverySocket != null && !discoverySocket.isClosed()) {
                    discoverySocket.close();
                }
            }
        }).start();
    }

    public static void stopDiscoveryClient() {
        isListening = false;
        if (discoverySocket != null && !discoverySocket.isClosed()) {
            discoverySocket.close();
        }
    }

    // closes all sockets
    public static void shutdown() {
        stopHost();
        stopDiscoveryClient();
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
            if (udpGameSocket != null && !udpGameSocket.isClosed()) {
                udpGameSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // connect the client to the host's ip adress 
    public static void startClient(String ip, int port, Runnable onConnected, Runnable onError) {
        isMultiplayer = true;
        isHost = false;
        
        // open a UDP socket
        try {
        	// create random port, which will be sent to host
        	// via pingHostUdp(hostIp, hostPort)
            udpGameSocket = new DatagramSocket(null); 
            // reuse port 
            udpGameSocket.setReuseAddress(true);
            udpGameSocket.bind(new java.net.InetSocketAddress(0));
        } catch(Exception e) {
            e.printStackTrace();
        }

        startUdpListener();

        // handle TCP connection
        new Thread(() -> {
            try {
            	// client connects to host ip
                clientSocket = new Socket(ip, port);
                // let's talk to the host 
                clientOut = new ObjectOutputStream(clientSocket.getOutputStream());
                clientOut.flush();
                clientIn = new ObjectInputStream(clientSocket.getInputStream());
                
                // let's listen to the data the host sends
                startClientListener(ip, port, onConnected);
            } catch (IOException e) {
                e.printStackTrace();
                Platform.runLater(onError);
            }
        }).start();
    }

    // client constantly listening to host
    private static void startClientListener(String hostIp, int hostPort, Runnable onConnected) {
        Thread receiveThread = new Thread(() -> {
            try {
                while (true) {
                	// lets wait for host to send a byte
                    byte packetType = clientIn.readByte();
                    // host accepts client trying to join, UDP handles this
                    if (packetType == PACKET_JOIN_ACCEPT) {
                    	// the client id 
                        localPlayerId = clientIn.readInt();
                        System.out.println("Assigned Player ID: " + localPlayerId);
                        // send the client's UDP port to the host in the UDP connection
                        pingHostUdp(hostIp, hostPort);
                    } else if (packetType == PACKET_LOBBY_FULL) {
                        Platform.runLater(onConnected);
                    } else {
                    	// this is a key input, so TCP handles this
                        handleIncomingTCPPacket(packetType, clientIn, null);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        receiveThread.setDaemon(true);
        receiveThread.start();
    }

    //  --- FOR TCP
    private static void handleIncomingTCPPacket(byte packetType, ObjectInputStream inStream, ClientConnection senderConn) throws IOException {
    	// THIS IS A KEYBOARD INPUT
        if (packetType == PACKET_KEY_EVENT) {
            boolean pressed = inStream.readBoolean();
            String codeName = inStream.readUTF();
            KeyCode code = KeyCode.valueOf(codeName);



            // update the key input to the local pc
            Platform.runLater(() -> {
                if (stage != null && stage.getScene() != null) {
                    Scene scene = stage.getScene();
                    isInjecting = true;
                    // this makes the local client think
                    // that the local from the other player was pressed
                    Event.fireEvent(scene, new KeyEvent(
                            pressed ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED,
                            "", "", code, false, false, false, false
                    ));
                    isInjecting = false;
                }
            });
        // THIS IS AN ARENA CHANGE
        } else if (packetType == PACKET_ARENA_UPDATE) {
        	// name of new arena
            String arenaName = inStream.readUTF();

            // update the arena
            Platform.runLater(() -> {
                if (onArenaUpdate != null) onArenaUpdate.accept(arenaName);
            });
        // THIS IS A CLIENT CLICK READY CHANGE
        } else if (packetType == PACKET_CLIENT_READY) {
        	// get client id
            int rId = inStream.readInt();

            Platform.runLater(() -> {
                if (onClientReady != null) onClientReady.accept(rId);
            });
        // THIS IS A HOST STARTS GAME
        } else if (packetType == PACKET_START_GAME) {

            Platform.runLater(() -> {
                if (onStartGame != null) onStartGame.run();
            });
        // THIS IS A PLAY AGAIN PACKET
        } else if (packetType == PACKET_PLAY_AGAIN) {
            Platform.runLater(() -> {
                if (onPlayAgain != null) onPlayAgain.run();
            });
        // THIS IS AN OPPONENT LEFT PACKET
        } else if (packetType == PACKET_OPPONENT_LEFT) {
            Platform.runLater(() -> {
                if (onOpponentLeft != null) onOpponentLeft.run();
            });
        // THIS IS A MATCH OVER PACKET
        } else if (packetType == PACKET_MATCH_OVER) {
            int winnerId = inStream.readInt();
            Platform.runLater(() -> {
                if (onMatchOver != null) onMatchOver.accept(winnerId);
            });
        // THIS IS A CHAT PACKET
        } else if (packetType == PACKET_CHAT) {
            String msg = inStream.readUTF();
            Platform.runLater(() -> {
                if (onChatMessage != null) onChatMessage.accept(msg);
            });
        }
    }

    // sends key inputs in the tcp network
    public static void sendKeyEvent(boolean pressed, KeyCode code) {
        new Thread(() -> {
            try {
                if (isHost) {
                	// sends the key input to the client
                    if (connectedClient != null && connectedClient.out != null) {
                        synchronized(connectedClient.out) {
                            connectedClient.out.writeByte(PACKET_KEY_EVENT);
                            connectedClient.out.writeBoolean(pressed);
                            connectedClient.out.writeUTF(code.name());
                            connectedClient.out.flush();
                        }
                    }
                } else if (clientOut != null) {
                	// send key input to host
                    synchronized(clientOut) {
                        clientOut.writeByte(PACKET_KEY_EVENT);
                        clientOut.writeBoolean(pressed);
                        clientOut.writeUTF(code.name());
                        clientOut.flush();
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void sendArenaUpdate(String arenaName) {
        try {
            if (isHost) {
                if (connectedClient != null) {
                    connectedClient.out.writeByte(PACKET_ARENA_UPDATE);
                    connectedClient.out.writeUTF(arenaName);
                    connectedClient.out.flush();
                }
            } else if (clientOut != null) {
                clientOut.writeByte(PACKET_ARENA_UPDATE);
                clientOut.writeUTF(arenaName);
                clientOut.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void sendChatMessage(String msg) {
        try {
            if (isHost) {
                if (connectedClient != null) {
                    connectedClient.out.writeByte(PACKET_CHAT);
                    connectedClient.out.writeUTF(msg);
                    connectedClient.out.flush();
                }
            } else if (clientOut != null) {
                clientOut.writeByte(PACKET_CHAT);
                clientOut.writeUTF(msg);
                clientOut.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void sendClientReady() {
        if (!isMultiplayer) return;
        try {
            if (isHost) {
                if (connectedClient != null) {
                    connectedClient.out.writeByte(PACKET_CLIENT_READY);
                    connectedClient.out.writeInt(localPlayerId);
                    connectedClient.out.flush();
                }
            } else if (clientOut != null) {
                clientOut.writeByte(PACKET_CLIENT_READY);
                clientOut.writeInt(localPlayerId);
                clientOut.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void sendStartGame() {
        try {
            if (isHost) {
                if (connectedClient != null) {
                    connectedClient.out.writeByte(PACKET_START_GAME);
                    connectedClient.out.flush();
                }
            } else if (clientOut != null) {
                clientOut.writeByte(PACKET_START_GAME);
                clientOut.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void sendPlayAgain() {
        try {
            if (isHost) {
                if (connectedClient != null) {
                    connectedClient.out.writeByte(PACKET_PLAY_AGAIN);
                    connectedClient.out.flush();
                }
            } else if (clientOut != null) {
                clientOut.writeByte(PACKET_PLAY_AGAIN);
                clientOut.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void sendOpponentLeft() {
        try {
            if (isHost) {
                if (connectedClient != null) {
                    connectedClient.out.writeByte(PACKET_OPPONENT_LEFT);
                    connectedClient.out.flush();
                }
            } else if (clientOut != null) {
                clientOut.writeByte(PACKET_OPPONENT_LEFT);
                clientOut.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void sendMatchOver(int winnerId) {
        try {
            if (isHost && connectedClient != null) {
                connectedClient.out.writeByte(PACKET_MATCH_OVER);
                connectedClient.out.writeInt(winnerId);
                connectedClient.out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---- UDP STATES 
    // host only uses this to send the positions and health of all players to all clients
    public static void broadcastGameState(byte[] stateData) {
        if (!isHost || udpGameSocket == null) return;
        if (connectedClient != null && connectedClient.udpAddress != null && connectedClient.udpPort != -1) {
            try {
                // sends the data to the udp port
                DatagramPacket packet = new DatagramPacket(stateData, stateData.length, connectedClient.udpAddress, connectedClient.udpPort);
                udpGameSocket.send(packet);
            } catch(Exception e){}
        }
    }

    public static Consumer<byte[]> onGameStateReceived;

    // received udp data
    private static void startUdpListener() {
        udpListenerThread = new Thread(() -> {
            try {
                byte[] buffer = new byte[1024];
                while (true) {
                	// waits for udp data
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    udpGameSocket.receive(packet);
                    
                    if (isHost) {
                        String msg = new String(packet.getData(), 0, packet.getLength());
                        // checks UDP ping from pingHostUdp
                        // gets the port of the client
                        if (msg.startsWith("UDP_PING_FROM_")) {
                            int pId = Integer.parseInt(msg.split("_")[3]);
                            if (connectedClient != null && connectedClient.playerId == pId) {
                                connectedClient.udpAddress = packet.getAddress();
                                connectedClient.udpPort = packet.getPort();
                            }
                        }
                    } else {
                    	// client received game state from host
                        if (onGameStateReceived != null) {
                            byte[] data = new byte[packet.getLength()];
                            System.arraycopy(packet.getData(), 0, data, 0, packet.getLength());
                            onGameStateReceived.accept(data);
                        }
                    }
                }
            } catch(Exception e) {}
        });
        udpListenerThread.setDaemon(true);
        udpListenerThread.start();
    }
    
    private static InetAddress getLocalLanIp() {
        try {
            java.util.Enumeration<java.net.NetworkInterface> interfaces = java.net.NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                java.net.NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp()) continue;
                String name = iface.getDisplayName().toLowerCase();
                if (name.contains("virtual") || name.contains("vethernet") ||
                    name.contains("wsl") || name.contains("loopback")) continue;
                java.util.Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof java.net.Inet4Address && !addr.isLoopbackAddress()) {
                        return addr;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try { return InetAddress.getLocalHost(); } catch (Exception e) { return null; }
    }

    // pings the client UDP port to host
    public static void pingHostUdp(String hostIp, int hostPort) {
        if (isHost || udpGameSocket == null) return;
        new Thread(() -> {
            try {
                String msg = "UDP_PING_FROM_" + localPlayerId;
                byte[] data = msg.getBytes();
                DatagramPacket packet = new DatagramPacket(data, data.length, InetAddress.getByName(hostIp), hostPort);
                for(int i=0; i<5; i++) {
                    udpGameSocket.send(packet);
                    Thread.sleep(500);
                }
            } catch(Exception e){}
        }).start();
    }
}
