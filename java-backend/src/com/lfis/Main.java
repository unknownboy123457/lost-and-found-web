package com.lfis;

import com.lfis.server.JavaWebServer;
import com.lfis.storage.DataStorage;

/**
 * Main entry point for the Lost and Found Core Java OOP Application.
 */
public class Main {
    public static void main(String[] args) {
        int port = 8080;
        String webRoot = ".";
        String dataDir = "java-backend/data";

        if (args.length >= 1) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }
        if (args.length >= 2) {
            webRoot = args[1];
        }

        try {
            DataStorage storage = DataStorage.getInstance(dataDir);
            JavaWebServer server = new JavaWebServer(port, webRoot, storage);
            server.start();
        } catch (Exception e) {
            System.err.println("Failed to start LFIS Core Java Server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
