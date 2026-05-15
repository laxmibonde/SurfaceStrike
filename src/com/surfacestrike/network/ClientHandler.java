package com.surfacestrike.network;

import com.surfacestrike.engine.GameEngine;
import com.surfacestrike.game.Player;
import com.surfacestrike.game.GameState;

import java.io.*;
import java.net.*;
import java.security.*;
import java.util.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Base64;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final GameServer server;
    private final GameEngine gameEngine;
    private InputStream inputStream;
    private OutputStream outputStream;
    private boolean handshakeDone = false;
    private String playerId;
    private volatile boolean running = true;

    public ClientHandler(Socket socket, GameServer server, GameEngine gameEngine) {
        this.socket = socket;
        this.server = server;
        this.gameEngine = gameEngine;
        this.playerId = "player_" + System.currentTimeMillis();
    }

    @Override
    public void run() {
        try {
            inputStream = socket.getInputStream();
            outputStream = socket.getOutputStream();
            doHandshake();
            gameEngine.addPlayer(playerId);
            // Send welcome message so client knows its own ID
            send("{\"type\":\"welcome\",\"playerId\":\"" + playerId + "\"}");
            listen();
        } catch (Exception e) {
            System.out.println("[CLIENT] Disconnected: " + playerId);
        } finally {
            gameEngine.removePlayer(playerId);
            server.removeClient(this);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private void doHandshake() throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder requestBuilder = new StringBuilder();
        String line;
        String wsKey = null;

        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            requestBuilder.append(line).append("\r\n");
            if (line.startsWith("Sec-WebSocket-Key:")) {
                wsKey = line.split(":")[1].trim();
            }
        }

        if (wsKey == null) throw new IOException("Not a WebSocket request");

        String acceptKey = Base64.getEncoder().encodeToString(
            MessageDigest.getInstance("SHA-1").digest(
                (wsKey + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes("UTF-8")
            )
        );

        String response = "HTTP/1.1 101 Switching Protocols\r\n"
            + "Upgrade: websocket\r\n"
            + "Connection: Upgrade\r\n"
            + "Sec-WebSocket-Accept: " + acceptKey + "\r\n\r\n";

        outputStream.write(response.getBytes("UTF-8"));
        outputStream.flush();
        handshakeDone = true;
        System.out.println("[WS] Handshake complete for " + playerId);
    }

    private void listen() throws Exception {
        while (running && !socket.isClosed()) {
            String msg = readFrame();
            if (msg == null) break;
            handleMessage(msg);
        }
    }

    private String readFrame() throws IOException {
        try {
            int b1 = inputStream.read();
            int b2 = inputStream.read();
            if (b1 == -1 || b2 == -1) return null;

            boolean masked = (b2 & 0x80) != 0;
            long payloadLen = b2 & 0x7F;

            if (payloadLen == 126) {
                payloadLen = ((inputStream.read() & 0xFF) << 8) | (inputStream.read() & 0xFF);
            } else if (payloadLen == 127) {
                payloadLen = 0;
                for (int i = 0; i < 8; i++) payloadLen = (payloadLen << 8) | (inputStream.read() & 0xFF);
            }

            byte[] maskKey = new byte[4];
            if (masked) inputStream.read(maskKey);

            byte[] payload = new byte[(int) payloadLen];
            int read = 0;
            while (read < payload.length) {
                int r = inputStream.read(payload, read, payload.length - read);
                if (r == -1) return null;
                read += r;
            }

            if (masked) {
                for (int i = 0; i < payload.length; i++) {
                    payload[i] ^= maskKey[i % 4];
                }
            }

            return new String(payload, "UTF-8");
        } catch (IOException e) {
            return null;
        }
    }

    public synchronized void send(String message) {
        if (!handshakeDone || socket.isClosed()) return;
        try {
            byte[] payload = message.getBytes("UTF-8");
            int len = payload.length;
            ByteArrayOutputStream frame = new ByteArrayOutputStream();
            frame.write(0x81); // FIN + text opcode
            if (len <= 125) {
                frame.write(len);
            } else if (len <= 65535) {
                frame.write(126);
                frame.write((len >> 8) & 0xFF);
                frame.write(len & 0xFF);
            } else {
                frame.write(127);
                for (int i = 7; i >= 0; i--) frame.write((int)((len >> (8*i)) & 0xFF));
            }
            frame.write(payload);
            outputStream.write(frame.toByteArray());
            outputStream.flush();
        } catch (IOException e) {
            running = false;
        }
    }

    private void handleMessage(String msg) {
        try {
            gameEngine.processInput(playerId, msg);
        } catch (Exception e) {
            System.err.println("[CLIENT] Error handling message: " + e.getMessage());
        }
    }

    public String getPlayerId() { return playerId; }
}
