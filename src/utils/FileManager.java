// File: src/utils/FileManager.java
package utils;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * FileManager - Handles all file I/O operations
 * Demonstrates File Handling
 */
public class FileManager {
    private static final String DATA_DIR = "data/";

    // File paths
    public static final String USERS_FILE = DATA_DIR + "users.txt";
    public static final String HALLS_FILE = DATA_DIR + "halls.txt";
    public static final String BOOKINGS_FILE = DATA_DIR + "bookings.txt";
    public static final String ISSUES_FILE = DATA_DIR + "issues.txt";
    public static final String SCHEDULES_FILE = DATA_DIR + "schedules.txt";

    // Initialize data directory and files
    public static void initialize() {
        try {
            // Create data directory if it doesn't exist
            Files.createDirectories(Paths.get(DATA_DIR));

            // Create files if they don't exist
            createFileIfNotExists(USERS_FILE);
            createFileIfNotExists(HALLS_FILE);
            createFileIfNotExists(BOOKINGS_FILE);
            createFileIfNotExists(ISSUES_FILE);
            createFileIfNotExists(SCHEDULES_FILE);

            System.out.println("Data directory initialized successfully!");
        } catch (IOException e) {
            System.err.println("Error initializing data directory: " + e.getMessage());
        }
    }

    private static void createFileIfNotExists(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            Files.createFile(path);
            System.out.println("Created file: " + filePath);
        }
    }

    // Read all lines from a file
    public static List<String> readAllLines(String filePath) {
        try {
            return Files.readAllLines(Paths.get(filePath));
        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath);
            return new ArrayList<>();
        }
    }

    // Write all lines to a file
    public static void writeAllLines(String filePath, List<String> lines) {
        try {
            Files.write(Paths.get(filePath), lines);
        } catch (IOException e) {
            System.err.println("Error writing to file: " + filePath);
        }
    }

    // Append a line to a file
    public static void appendLine(String filePath, String line) {
        try {
            Files.write(Paths.get(filePath),
                    (line + System.lineSeparator()).getBytes(),
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Error appending to file: " + filePath);
        }
    }

    // Generate unique ID
    public static String generateId(String prefix) {
        return prefix + System.currentTimeMillis();
    }

    // Clear file content
    public static void clearFile(String filePath) {
        try {
            Files.write(Paths.get(filePath), new byte[0]);
        } catch (IOException e) {
            System.err.println("Error clearing file: " + filePath);
        }
    }
}