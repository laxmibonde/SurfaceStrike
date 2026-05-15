package com.surfacestrike.network;

import com.surfacestrike.engine.GameEngine;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * SURFACE STRIKE - Main Server Entry Point
 * 
 * Starts:
 *  - WebSocket server on port 8080 (game communication)
 *  - HTTP server on port 8081 (serves frontend files)
 */
public class GameServer {
    private static final int WS_PORT = 8080;
    private final ServerSocket serverSocket;
    private final GameEngine gameEngine;
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public GameServer() throws IOException {
        this.serverSocket = new ServerSocket(WS_PORT);
        this.gameEngine = new GameEngine(this);
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   SURFACE STRIKE  -  3D Battle Arena     ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  WebSocket : ws://localhost:" + WS_PORT + "          ║");
        System.out.println("║  Frontend  : http://localhost:8081        ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    public void start() throws IOException {
        // Start HTTP file server for frontend
        HttpFileServer httpServer = new HttpFileServer();
        executor.submit(httpServer);

        // Start game engine loop
        executor.submit(gameEngine::start);

        System.out.println("[SERVER] Waiting for WebSocket connections...");
        System.out.println("[SERVER] Open http://localhost:8081 in your browser!");

        while (!serverSocket.isClosed()) {
            try {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, this, gameEngine);
                clients.add(handler);
                executor.submit(handler);
                System.out.println("[SERVER] Player connected: " + clientSocket.getInetAddress());
            } catch (IOException e) {
                if (!serverSocket.isClosed()) e.printStackTrace();
            }
        }
    }

    public void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.send(message);
        }
    }

    public void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    public static void main(String[] args) throws IOException {
        new GameServer().start();
    }
}
