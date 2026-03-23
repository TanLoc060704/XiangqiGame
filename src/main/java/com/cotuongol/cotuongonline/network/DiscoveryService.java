package com.cotuongol.cotuongonline.network;

import java.io.IOException;
import java.net.*;
import java.util.function.Consumer;

public class DiscoveryService {
    private static final int DISCOVERY_PORT = 8889;
    private static final String PACKET_HEADER = "XQ_ROOM:";
    private volatile boolean isBroadcasting = false;
    private volatile boolean isListening = false;
    private DatagramSocket broadcastSocket;
    private DatagramSocket listenSocket;

    public void startBroadcasting(String roomCode) {
        stop();
        isBroadcasting = true;
        new Thread(() -> {
            try {
                broadcastSocket = new DatagramSocket();
                broadcastSocket.setBroadcast(true);
                String msg = PACKET_HEADER + roomCode;
                byte[] buffer = msg.getBytes();

                System.out.println("Broadcasting Room Code: " + roomCode);

                while (isBroadcasting) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length,
                            InetAddress.getByName("255.255.255.255"), DISCOVERY_PORT);
                    broadcastSocket.send(packet);
                    Thread.sleep(1000); // Broadcast every second
                }
            } catch (Exception e) {
                if(isBroadcasting) e.printStackTrace();
            } finally {
                if (broadcastSocket != null && !broadcastSocket.isClosed()) {
                    broadcastSocket.close();
                }
            }
        }).start();
    }

    public void findServer(String roomCode, Consumer<String> onServerFound, Consumer<String> onError) {
        stop();
        isListening = true;
        new Thread(() -> {
            try {
                // Listen on all interfaces
                listenSocket = new DatagramSocket(DISCOVERY_PORT, InetAddress.getByName("0.0.0.0"));
                listenSocket.setBroadcast(true);
                byte[] buffer = new byte[1024];

                System.out.println("Searching for Room Code: " + roomCode);

                while (isListening) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    listenSocket.receive(packet); // Blocks until packet received

                    String msg = new String(packet.getData(), 0, packet.getLength()).trim();
                    if (msg.equals(PACKET_HEADER + roomCode)) {
                        String serverIp = packet.getAddress().getHostAddress();
                        System.out.println("Found Server at: " + serverIp);

                        isListening = false; // Stop searching
                        onServerFound.accept(serverIp);
                        break;
                    }
                }
            } catch (Exception e) {
                if (isListening) {
                    onError.accept("Error finding room: " + e.getMessage());
                }
            } finally {
                if (listenSocket != null && !listenSocket.isClosed()) {
                    listenSocket.close();
                }
            }
        }).start();
    }

    public void stop() {
        isBroadcasting = false;
        isListening = false;
        if (broadcastSocket != null && !broadcastSocket.isClosed()) {
            broadcastSocket.close();
        }
        if (listenSocket != null && !listenSocket.isClosed()) {
            listenSocket.close();
        }
    }
}
