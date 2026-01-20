// File: src/models/Hall.java
package models;

import java.io.Serializable;

/**
 * Hall class - Represents different types of halls
 * Demonstrates Encapsulation
 */
public class Hall implements Serializable {
    private static final long serialVersionUID = 1L;

    private String hallId;
    private String hallName;
    private String hallType; // "AUDITORIUM", "BANQUET", "MEETING_ROOM"
    private int capacity;
    private double hourlyRate;
    private String location;
    private String facilities; // Comma-separated facilities
    private boolean isActive;

    // Constants for hall types and rates
    public static final String TYPE_AUDITORIUM = "AUDITORIUM";
    public static final String TYPE_BANQUET = "BANQUET";
    public static final String TYPE_MEETING = "MEETING_ROOM";

    public static final double RATE_AUDITORIUM = 300.00;
    public static final double RATE_BANQUET = 100.00;
    public static final double RATE_MEETING = 50.00;

    public static final int CAPACITY_AUDITORIUM = 1000;
    public static final int CAPACITY_BANQUET = 300;
    public static final int CAPACITY_MEETING = 30;

    public Hall(String hallId, String hallName, String hallType, int capacity,
                double hourlyRate, String location, String facilities) {
        this.hallId = hallId;
        this.hallName = hallName;
        this.hallType = hallType;
        this.capacity = capacity;
        this.hourlyRate = hourlyRate;
        this.location = location;
        this.facilities = facilities;
        this.isActive = true;
    }

    // Getters and Setters
    public String getHallId() { return hallId; }
    public void setHallId(String hallId) { this.hallId = hallId; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public String getHallType() { return hallType; }
    public void setHallType(String hallType) { this.hallType = hallType; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getFacilities() { return facilities; }
    public void setFacilities(String facilities) { this.facilities = facilities; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    // Convert to text file format
    public String toFileString() {
        return hallId + "|" + hallName + "|" + hallType + "|" + capacity + "|"
                + hourlyRate + "|" + location + "|" + facilities + "|" + isActive;
    }

    // Create Hall from file string
    public static Hall fromFileString(String line) {
        String[] parts = line.split("\\|");
        Hall hall = new Hall(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]),
                Double.parseDouble(parts[4]), parts[5], parts[6]);
        hall.setActive(Boolean.parseBoolean(parts[7]));
        return hall;
    }

    @Override
    public String toString() {
        return hallName + " (" + hallType + ") - " + capacity + " seats - RM" + hourlyRate + "/hr";
    }
}