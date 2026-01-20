// File: src/Main.java


import gui.MainDashboard;
import utils.DataInitializer;
import utils.FileManager;
import javax.swing.*;

/**
 * Main Entry Point for Hall Booking Management System
 * This is where the program starts
 */
public class Main {

    public static void main(String[] args) {
        // Initialize data files and create default users/halls
        // Only run this on first startup
        FileManager.initialize();

        // Check if users.txt is empty (first time running)
        if (FileManager.readAllLines(FileManager.USERS_FILE).isEmpty()) {
            System.out.println("First time setup - Creating default data...");
            DataInitializer.initializeDefaultData();
        }

        // Set look and feel to make GUI look modern
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Start the application - Show Main Dashboard
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainDashboard dashboard = new MainDashboard();
                dashboard.setVisible(true);
            }
        });
    }
}