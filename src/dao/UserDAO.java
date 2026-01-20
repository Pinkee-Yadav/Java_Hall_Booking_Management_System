// File: src/dao/UserDAO.java
package dao;

import models.*;
import utils.FileManager;
import java.util.*;

/**
 * UserDAO - Data Access Object for User operations
 * Demonstrates Data Persistence
 */
public class UserDAO {

    // Create/Register a new user
    public static boolean createUser(User user) {
        try {
            FileManager.appendLine(FileManager.USERS_FILE, user.toFileString());
            return true;
        } catch (Exception e) {
            System.err.println("Error creating user: " + e.getMessage());
            return false;
        }
    }

    // Get user by username
    public static User getUserByUsername(String username) {
        List<String> lines = FileManager.readAllLines(FileManager.USERS_FILE);
        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 7 && parts[1].equals(username)) {
                return parseUser(line);
            }
        }
        return null;
    }

    // Get user by ID
    public static User getUserById(String userId) {
        List<String> lines = FileManager.readAllLines(FileManager.USERS_FILE);
        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 7 && parts[0].equals(userId)) {
                return parseUser(line);
            }
        }
        return null;
    }

    // Authenticate user
    public static User authenticate(String username, String password) {
        User user = getUserByUsername(username);
        if (user != null && user.getPassword().equals(password) && user.isActive()) {
            return user;
        }
        return null;
    }

    // Get all users
    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        List<String> lines = FileManager.readAllLines(FileManager.USERS_FILE);
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                users.add(parseUser(line));
            }
        }
        return users;
    }

    // Get users by role
    public static List<User> getUsersByRole(String role) {
        List<User> users = new ArrayList<>();
        List<String> lines = FileManager.readAllLines(FileManager.USERS_FILE);
        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 7 && parts[6].equals(role)) {
                users.add(parseUser(line));
            }
        }
        return users;
    }

    // Update user
    public static boolean updateUser(User user) {
        List<String> lines = FileManager.readAllLines(FileManager.USERS_FILE);
        List<String> updatedLines = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 7 && parts[0].equals(user.getUserId())) {
                updatedLines.add(user.toFileString());
            } else {
                updatedLines.add(line);
            }
        }

        FileManager.writeAllLines(FileManager.USERS_FILE, updatedLines);
        return true;
    }

    // Delete user (soft delete - mark as inactive)
    public static boolean deleteUser(String userId) {
        User user = getUserById(userId);
        if (user != null) {
            user.setActive(false);
            return updateUser(user);
        }
        return false;
    }

    // Parse user from file string
    private static User parseUser(String line) {
        String[] parts = line.split("\\|");
        String role = parts[6];

        switch (role) {
            case "CUSTOMER":
                Customer customer = new Customer(parts[0], parts[1], parts[2],
                        parts[3], parts[4], parts[5],
                        parts.length > 8 ? parts[8] : "");
                customer.setActive(Boolean.parseBoolean(parts[7]));
                if (parts.length > 9) {
                    customer.setTotalBookings(Integer.parseInt(parts[9]));
                }
                return customer;

            case "SCHEDULER":
                Scheduler scheduler = new Scheduler(parts[0], parts[1], parts[2],
                        parts[3], parts[4], parts[5],
                        parts.length > 8 ? parts[8] : "");
                scheduler.setActive(Boolean.parseBoolean(parts[7]));
                return scheduler;

            case "ADMIN":
                Administrator admin = new Administrator(parts[0], parts[1], parts[2],
                        parts[3], parts[4], parts[5],
                        parts.length > 8 ? parts[8] : "");
                admin.setActive(Boolean.parseBoolean(parts[7]));
                return admin;

            case "MANAGER":
                Manager manager = new Manager(parts[0], parts[1], parts[2],
                        parts[3], parts[4], parts[5],
                        parts.length > 8 ? parts[8] : "");
                manager.setActive(Boolean.parseBoolean(parts[7]));
                return manager;

            default:
                return null;
        }
    }

    // Check if username exists
    public static boolean usernameExists(String username) {
        return getUserByUsername(username) != null;
    }
}