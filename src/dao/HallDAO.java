// File: src/dao/HallDAO.java
package dao;

import models.Hall;
import models.HallSchedule;
import utils.FileManager;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class HallDAO {

    // Create a new hall
    public static boolean createHall(Hall hall) {
        try {
            FileManager.appendLine(FileManager.HALLS_FILE, hall.toFileString());
            return true;
        } catch (Exception e) {
            System.err.println("Error creating hall: " + e.getMessage());
            return false;
        }
    }

    // Get all halls
    public static List<Hall> getAllHalls() {
        List<Hall> halls = new ArrayList<>();
        List<String> lines = FileManager.readAllLines(FileManager.HALLS_FILE);
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                halls.add(Hall.fromFileString(line));
            }
        }
        return halls;
    }

    // Get active halls only
    public static List<Hall> getActiveHalls() {
        return getAllHalls().stream()
                .filter(Hall::isActive)
                .collect(Collectors.toList());
    }

    // Get hall by ID
    public static Hall getHallById(String hallId) {
        List<String> lines = FileManager.readAllLines(FileManager.HALLS_FILE);
        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 8 && parts[0].equals(hallId)) {
                return Hall.fromFileString(line);
            }
        }
        return null;
    }

    // Get halls by type
    public static List<Hall> getHallsByType(String type) {
        return getAllHalls().stream()
                .filter(h -> h.getHallType().equals(type) && h.isActive())
                .collect(Collectors.toList());
    }

    // Update hall
    public static boolean updateHall(Hall hall) {
        List<String> lines = FileManager.readAllLines(FileManager.HALLS_FILE);
        List<String> updatedLines = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 8 && parts[0].equals(hall.getHallId())) {
                updatedLines.add(hall.toFileString());
            } else {
                updatedLines.add(line);
            }
        }

        FileManager.writeAllLines(FileManager.HALLS_FILE, updatedLines);
        return true;
    }

    // Delete hall (soft delete)
    public static boolean deleteHall(String hallId) {
        Hall hall = getHallById(hallId);
        if (hall != null) {
            hall.setActive(false);
            return updateHall(hall);
        }
        return false;
    }

    // Create hall schedule
    public static boolean createSchedule(HallSchedule schedule) {
        try {
            FileManager.appendLine(FileManager.SCHEDULES_FILE, schedule.toFileString());
            return true;
        } catch (Exception e) {
            System.err.println("Error creating schedule: " + e.getMessage());
            return false;
        }
    }

    // Get all schedules for a hall
    public static List<HallSchedule> getSchedulesByHall(String hallId) {
        List<HallSchedule> schedules = new ArrayList<>();
        List<String> lines = FileManager.readAllLines(FileManager.SCHEDULES_FILE);
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                HallSchedule schedule = HallSchedule.fromFileString(line);
                if (schedule.getHallId().equals(hallId)) {
                    schedules.add(schedule);
                }
            }
        }
        return schedules;
    }

    // Get available halls for a time period
    public static List<Hall> getAvailableHalls(LocalDateTime start, LocalDateTime end) {
        List<Hall> activeHalls = getActiveHalls();
        List<Hall> availableHalls = new ArrayList<>();

        for (Hall hall : activeHalls) {
            if (isHallAvailable(hall.getHallId(), start, end)) {
                availableHalls.add(hall);
            }
        }

        return availableHalls;
    }

    // Check if hall is available for a specific time period
    public static boolean isHallAvailable(String hallId, LocalDateTime start, LocalDateTime end) {
        List<HallSchedule> schedules = getSchedulesByHall(hallId);

        for (HallSchedule schedule : schedules) {
            if (schedule.conflictsWith(start, end)) {
                return false;
            }
        }

        return true;
    }

    // Delete schedule
    public static boolean deleteSchedule(String scheduleId) {
        List<String> lines = FileManager.readAllLines(FileManager.SCHEDULES_FILE);
        List<String> updatedLines = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (!parts[0].equals(scheduleId)) {
                updatedLines.add(line);
            }
        }

        FileManager.writeAllLines(FileManager.SCHEDULES_FILE, updatedLines);
        return true;
    }
}