// File: src/dao/BookingDAO.java
package dao;

import models.Booking;
import utils.FileManager;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BookingDAO {

    // Create a new booking
    public static boolean createBooking(Booking booking) {
        try {
            FileManager.appendLine(FileManager.BOOKINGS_FILE, booking.toFileString());
            return true;
        } catch (Exception e) {
            System.err.println("Error creating booking: " + e.getMessage());
            return false;
        }
    }

    // Get all bookings
    public static List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        List<String> lines = FileManager.readAllLines(FileManager.BOOKINGS_FILE);
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                bookings.add(Booking.fromFileString(line));
            }
        }
        return bookings;
    }

    // Get booking by ID
    public static Booking getBookingById(String bookingId) {
        List<String> lines = FileManager.readAllLines(FileManager.BOOKINGS_FILE);
        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 10 && parts[0].equals(bookingId)) {
                return Booking.fromFileString(line);
            }
        }
        return null;
    }

    // Get bookings by customer
    public static List<Booking> getBookingsByCustomer(String customerId) {
        return getAllBookings().stream()
                .filter(b -> b.getCustomerId().equals(customerId))
                .sorted(Comparator.comparing(Booking::getStartDateTime).reversed())
                .collect(Collectors.toList());
    }

    // Get upcoming bookings for customer
    public static List<Booking> getUpcomingBookings(String customerId) {
        LocalDateTime now = LocalDateTime.now();
        return getBookingsByCustomer(customerId).stream()
                .filter(b -> b.getStartDateTime().isAfter(now) &&
                        b.getStatus().equals("CONFIRMED"))
                .collect(Collectors.toList());
    }

    // Get past bookings for customer
    public static List<Booking> getPastBookings(String customerId) {
        LocalDateTime now = LocalDateTime.now();
        return getBookingsByCustomer(customerId).stream()
                .filter(b -> b.getEndDateTime().isBefore(now) ||
                        b.getStatus().equals("COMPLETED") ||
                        b.getStatus().equals("CANCELLED"))
                .collect(Collectors.toList());
    }

    // Update booking
    public static boolean updateBooking(Booking booking) {
        List<String> lines = FileManager.readAllLines(FileManager.BOOKINGS_FILE);
        List<String> updatedLines = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 10 && parts[0].equals(booking.getBookingId())) {
                updatedLines.add(booking.toFileString());
            } else {
                updatedLines.add(line);
            }
        }

        FileManager.writeAllLines(FileManager.BOOKINGS_FILE, updatedLines);
        return true;
    }

    // Cancel booking
    public static boolean cancelBooking(String bookingId) {
        Booking booking = getBookingById(bookingId);
        if (booking != null) {
            booking.setStatus("CANCELLED");
            return updateBooking(booking);
        }
        return false;
    }

    // Get sales data (for manager dashboard)
    public static Map<String, Double> getSalesData(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Double> salesData = new HashMap<>();
        List<Booking> bookings = getAllBookings().stream()
                .filter(b -> b.getStatus().equals("CONFIRMED") ||
                        b.getStatus().equals("COMPLETED"))
                .filter(b -> b.getBookingDate().isAfter(startDate) &&
                        b.getBookingDate().isBefore(endDate))
                .collect(Collectors.toList());

        double totalSales = bookings.stream()
                .mapToDouble(Booking::getTotalAmount)
                .sum();

        salesData.put("total", totalSales);
        salesData.put("count", (double) bookings.size());

        return salesData;
    }
}
