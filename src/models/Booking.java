// File: src/models/Booking.java
package models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bookingId;
    private String customerId;
    private String hallId;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private double totalAmount;
    private String status; // "CONFIRMED", "CANCELLED", "COMPLETED"
    private LocalDateTime bookingDate;
    private String paymentMethod;
    private String eventType; // Conference, Wedding, Meeting, etc.

    public Booking(String bookingId, String customerId, String hallId,
                   LocalDateTime startDateTime, LocalDateTime endDateTime,
                   double totalAmount, String eventType) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.hallId = hallId;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.totalAmount = totalAmount;
        this.status = "CONFIRMED";
        this.bookingDate = LocalDateTime.now();
        this.eventType = eventType;
    }

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public String getCustomerId() { return customerId; }
    public String getHallId() { return hallId; }
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public LocalDateTime getEndDateTime() { return endDateTime; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getEventType() { return eventType; }

    public String toFileString() {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        return bookingId + "|" + customerId + "|" + hallId + "|"
                + startDateTime.format(formatter) + "|" + endDateTime.format(formatter) + "|"
                + totalAmount + "|" + status + "|" + bookingDate.format(formatter) + "|"
                + (paymentMethod != null ? paymentMethod : "CASH") + "|" + eventType;
    }

    public static Booking fromFileString(String line) {
        String[] parts = line.split("\\|");
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        Booking booking = new Booking(parts[0], parts[1], parts[2],
                LocalDateTime.parse(parts[3], formatter),
                LocalDateTime.parse(parts[4], formatter),
                Double.parseDouble(parts[5]), parts[9]);
        booking.setStatus(parts[6]);
        booking.bookingDate = LocalDateTime.parse(parts[7], formatter);
        booking.setPaymentMethod(parts[8]);
        return booking;
    }
}

