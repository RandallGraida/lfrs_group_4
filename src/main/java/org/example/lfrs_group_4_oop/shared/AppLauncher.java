package org.example.lfrs_group_4_oop.shared;

import javafx.application.Application;

/**
 * Universal entrypoint for the hybrid application.
 * Automatically starts the Spring Boot REST Server in headless environments (like Railway)
 * or the JavaFX Desktop Client in standard graphical environments.
 */
public class AppLauncher {
    public static void main(String[] args) {
        boolean isServerMode = "true".equalsIgnoreCase(System.getProperty("LFRS_SERVER_MODE"))
                || "true".equalsIgnoreCase(System.getenv("LFRS_SERVER_MODE"))
                || "true".equalsIgnoreCase(System.getProperty("java.awt.headless"))
                || System.getenv("PORT") != null; // On Railway, PORT is always set

        if (isServerMode) {
            // Start the Spring Boot REST API Server
            LfrsApplication.main(args);
        } else {
            // Start the JavaFX Desktop Client
            Application.launch(HelloApplication.class, args);
        }
    }
}
