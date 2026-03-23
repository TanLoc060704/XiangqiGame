package com.cotuongol.cotuongonline.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

public class NetworkManager {
    private Socket socket;
    private DataOutputStream out;
    private DataInputStream in;
    private Thread listenerThread;
    private Consumer<String> onMessageReceived;
    private boolean isServer;
    private Consumer<Boolean> onConnectionStatus; // True = Connected

    public NetworkManager(Consumer<String> onMessageReceived, Consumer<Boolean> onConnectionStatus) {
        this.onMessageReceived = onMessageReceived;
        this.onConnectionStatus = onConnectionStatus;
    }

    public void startServer() throws IOException {
        isServer = true;
        ServerSocket serverSocket = new ServerSocket(8888);
        new Thread(() -> {
            try {
                System.out.println("Waiting for client...");
                socket = serverSocket.accept();
                System.out.println("Client connected!");
                if (onConnectionStatus != null) onConnectionStatus.accept(true);
                setupStreams();
            } catch (IOException e) {
                e.printStackTrace();
                if (onConnectionStatus != null) onConnectionStatus.accept(false);
            }
        }).start();
    }

    public void startClient(String host) throws IOException {
        isServer = false;

        // Simple IP validation check
        if (host == null || !host.matches("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}") && !host.equals("localhost")) {
             System.out.println("Invalid IP format: " + host);
             if (onConnectionStatus != null) onConnectionStatus.accept(false);
             return;
        }

        // Connecting in thread to avoid freezing UI if IP is bad
        new Thread(() -> {
            try {
                socket = new Socket();
                socket.connect(new java.net.InetSocketAddress(host, 8888), 5000); // 5 sec timeout

                if (onConnectionStatus != null) onConnectionStatus.accept(true);
                setupStreams();
            } catch (IOException e) {
                e.printStackTrace();
                if (onConnectionStatus != null) onConnectionStatus.accept(false);
            }
        }).start();
    }

    private void setupStreams() throws IOException {
        out = new DataOutputStream(socket.getOutputStream());
        in = new DataInputStream(socket.getInputStream());
        startListening();
    }

    private void startListening() {
        listenerThread = new Thread(() -> {
            try {
                while (socket != null && !socket.isClosed()) {
                    String msg = in.readUTF();
                    if (onMessageReceived != null) {
                        onMessageReceived.accept(msg);
                    }
                }
            } catch (IOException e) {
                System.out.println("Connection lost: " + e.getMessage());
                if (onConnectionStatus != null) onConnectionStatus.accept(false);
            }
        });
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    public void sendMessage(String msg) {
        if (out != null) {
            try {
                out.writeUTF(msg);
                out.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean isServer() { return isServer; }

    public void close() {
        try {
            if (socket != null) socket.close();
        } catch (IOException e) {}
    }
}
