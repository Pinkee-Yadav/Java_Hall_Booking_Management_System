// File: src/utils/DataInitializer.java
package utils;

import dao.*;
import models.*;

/**
 * DataInitializer - Creates default data for testing
 * Run this once to populate the system with sample data
 */
public class DataInitializer {

    public static void initializeDefaultData() {
        System.out.println("Initializing default data...");

        // Initialize file structure
        FileManager.initialize();

        // Create default users
        createDefaultUsers();

        // Create default halls
        createDefaultHalls();

        System.out.println("Default data initialization complete!");
    }

    private static void createDefaultUsers() {
        // Create Admin
        Administrator admin = new Administrator(
                FileManager.generateId("ADM"),
                "admin",
                "admin123",
                "Admin User",
                "admin@hallsymphony.com",
                "1234567890",
                "EMP001"
        );
        UserDAO.createUser(admin);

        // Create Scheduler
        Scheduler scheduler = new Scheduler(
                FileManager.generateId("SCH"),
                "scheduler",
                "scheduler123",
                "John Scheduler",
                "scheduler@hallsymphony.com",
                "1234567891",
                "EMP002"
        );
        UserDAO.createUser(scheduler);

        // Create Manager
        Manager manager = new Manager(
                FileManager.generateId("MGR"),
                "manager",
                "manager123",
                "Mary Manager",
                "manager@hallsymphony.com",
                "1234567892",
                "EMP003"
        );
        UserDAO.createUser(manager);

        // Create Sample Customer
        Customer customer = new Customer(
                FileManager.generateId("CUS"),
                "customer",
                "customer123",
                "Alice Customer",
                "alice@example.com",
                "9876543210",
                "123 Main Street"
        );
        UserDAO.createUser(customer);

        System.out.println("✓ Default users created");
        System.out.println("  Admin - username: admin, password: admin123");
        System.out.println("  Scheduler - username: scheduler, password: scheduler123");
        System.out.println("  Manager - username: manager, password: manager123");
        System.out.println("  Customer - username: customer, password: customer123");
    }

    private static void createDefaultHalls() {
        // Create Auditorium
        Hall auditorium = new Hall(
                FileManager.generateId("AUD"),
                "Grand Auditorium",
                Hall.TYPE_AUDITORIUM,
                Hall.CAPACITY_AUDITORIUM,
                Hall.RATE_AUDITORIUM,
                "Building A, Floor 1",
                "Stage, Sound System, Projector, AC, WiFi"
        );
        HallDAO.createHall(auditorium);

        // Create Banquet Hall
        Hall banquet = new Hall(
                FileManager.generateId("BAN"),
                "Royal Banquet Hall",
                Hall.TYPE_BANQUET,
                Hall.CAPACITY_BANQUET,
                Hall.RATE_BANQUET,
                "Building B, Floor 2",
                "Kitchen Access, Dining Tables, AC, Decorations"
        );
        HallDAO.createHall(banquet);

        // Create Meeting Room
        Hall meeting = new Hall(
                FileManager.generateId("MTG"),
                "Executive Meeting Room",
                Hall.TYPE_MEETING,
                Hall.CAPACITY_MEETING,
                Hall.RATE_MEETING,
                "Building C, Floor 3",
                "Whiteboard, Projector, Conference Table, WiFi"
        );
        HallDAO.createHall(meeting);

        System.out.println("✓ Default halls created");
    }

    // Test method
    public static void main(String[] args) {
        initializeDefaultData();

        // Verify data
        System.out.println("\n=== Verification ===");
        System.out.println("Total Users: " + UserDAO.getAllUsers().size());
        System.out.println("Total Halls: " + HallDAO.getAllHalls().size());
    }
}