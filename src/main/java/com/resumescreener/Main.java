package com.resumescreener;

import com.resumescreener.db.DatabaseManager;
import com.resumescreener.ui.DashboardFrame;

import javax.swing.*;

/**
 * Main entry point for the AI Resume Screening System.
 *
 * This application:
 * 1. Initializes the SQLite database
 * 2. Launches the Swing dashboard
 *
 * Usage:
 *   mvn clean compile exec:java
 *   OR
 *   mvn clean package && java -jar target/resume-screener-1.0-SNAPSHOT.jar
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  AI Resume Screening System v1.0");
        System.out.println("========================================");

        // Step 1: Initialize database
        DatabaseManager dbManager = new DatabaseManager();
        dbManager.initialize();

        // Step 2: Launch GUI on the Event Dispatch Thread (Swing best practice)
        SwingUtilities.invokeLater(() -> {
            try {
                // Set a modern look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Could not set Look and Feel: " + e.getMessage());
            }

            // Create and show the dashboard
            new DashboardFrame(dbManager);
            System.out.println("[Main] Dashboard launched successfully.");
        });

        // Add shutdown hook to close database on exit
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            dbManager.close();
            System.out.println("[Main] Application shutdown complete.");
        }));
    }
}
