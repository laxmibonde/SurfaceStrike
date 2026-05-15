package com.surfacestrike.network;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.concurrent.*;

/**
 * Simple HTTP server to serve the frontend files.
 * Runs on port 8081 alongside the WebSocket server on 8080.
 */
public class HttpFileServer implements Runnable {
    private static final int HTTP_PORT = 8081;
    private final ServerSocket serverSocket;
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public HttpFileServer() throws IOException {
        this.serverSocket = new ServerSocket(HTTP_PORT);
        System.out.println("[HTTP] File server listening on http://localhost:" + HTTP_PORT);
    }

    @Override
    public void run() {
        while (!serverSocket.isClosed()) {
            try {
                Socket client = serverSocket.accept();
                pool.submit(() -> handle(client));
            } catch (IOException e) {
                if (!serverSocket.isClosed()) e.printStackTrace();
            }
        }
    }

    private void handle(Socket client) {
        try (InputStream in = client.getInputStream();
             OutputStream out = client.getOutputStream()) {

            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            String requestLine = reader.readLine();
            if (requestLine == null || requestLine.isEmpty()) return;

            // Read and discard headers
            String line;
            while ((line = reader.readLine()) != null && !line.isEmpty()) { /* consume */ }

            String[] parts = requestLine.split(" ");
            if (parts.length < 2) return;

            String path = parts[1].split("\\?")[0];
            if (path.equals("/")) path = "/index.html";

            // Resolve from frontend directory relative to jar location
            File jarDir = new File(HttpFileServer.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).getParentFile();
            File frontendDir = new File(jarDir.getParentFile(), "frontend");
            File requestedFile = new File(frontendDir, path);

            if (!requestedFile.getCanonicalPath().startsWith(frontendDir.getCanonicalPath())) {
                send403(out);
                return;
            }

            if (!requestedFile.exists() || !requestedFile.isFile()) {
                send404(out, path);
                return;
            }

            byte[] content = Files.readAllBytes(requestedFile.toPath());
            String mime = getMime(path);

            String headers = "HTTP/1.1 200 OK\r\n"
                + "Content-Type: " + mime + "\r\n"
                + "Content-Length: " + content.length + "\r\n"
                + "Connection: close\r\n\r\n";
            out.write(headers.getBytes("UTF-8"));
            out.write(content);
            out.flush();
        } catch (Exception e) {
            // Client disconnected
        } finally {
            try { client.close(); } catch (IOException ignored) {}
        }
    }

    private void send404(OutputStream out, String path) throws IOException {
        String body = "<h1>404 - Not Found: " + path + "</h1>";
        String resp = "HTTP/1.1 404 Not Found\r\nContent-Type: text/html\r\nContent-Length: "
            + body.length() + "\r\nConnection: close\r\n\r\n" + body;
        out.write(resp.getBytes("UTF-8"));
    }

    private void send403(OutputStream out) throws IOException {
        String body = "<h1>403 Forbidden</h1>";
        String resp = "HTTP/1.1 403 Forbidden\r\nContent-Type: text/html\r\nContent-Length: "
            + body.length() + "\r\nConnection: close\r\n\r\n" + body;
        out.write(resp.getBytes("UTF-8"));
    }

    private String getMime(String path) {
        if (path.endsWith(".html")) return "text/html; charset=UTF-8";
        if (path.endsWith(".css"))  return "text/css";
        if (path.endsWith(".js"))   return "application/javascript";
        if (path.endsWith(".png"))  return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        if (path.endsWith(".ico"))  return "image/x-icon";
        return "application/octet-stream";
    }
}
