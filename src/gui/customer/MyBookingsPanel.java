// File: src/ui/customer/MyBookingsPanel.java
package gui.customer;

import dao.BookingDAO;
import dao.HallDAO;
import models.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * MyBookingsPanel - View and manage bookings
 *
 * Features:
 * - View all bookings (upcoming and past)
 * - Filter by status
 * - Cancel upcoming bookings (3+ days before)
 * - View booking details
 */
public class MyBookingsPanel extends JPanel {

    private Customer customer;
    private JTable bookingTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterComboBox;
    private JButton cancelButton;
    private JButton refreshButton;
    private JButton viewDetailsButton;

    // Colors
    private Color primaryColor = new Color(33, 150, 243);
    private Color errorColor = new Color(244, 67, 54);

    public MyBookingsPanel(Customer customer) {
        this.customer = customer;
        initializeUI();
        loadBookings("ALL");
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));

        JLabel titleLabel = new JLabel("My Bookings");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(primaryColor);

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setBackground(new Color(245, 245, 245));

        JLabel filterLabel = new JLabel("Filter:");
        String[] filters = {"ALL", "UPCOMING", "PAST", "CONFIRMED", "CANCELLED"};
        filterComboBox = new JComboBox<>(filters);
        filterComboBox.addActionListener(e -> loadBookings((String) filterComboBox.getSelectedItem()));

        refreshButton = createStyledButton("Refresh", primaryColor, Color.WHITE);
        refreshButton.addActionListener(e -> {
            loadBookings((String) filterComboBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Bookings refreshed!");
        });

        filterPanel.add(filterLabel);
        filterPanel.add(filterComboBox);
        filterPanel.add(refreshButton);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(filterPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Booking ID", "Hall", "Event", "Start Date/Time", "End Date/Time", "Amount (RM)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookingTable = new JTable(tableModel);
        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingTable.setRowHeight(30);
        bookingTable.setFont(new Font("Arial", Font.PLAIN, 13));
        bookingTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        bookingTable.getTableHeader().setBackground(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(bookingTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        add(scrollPane, BorderLayout.CENTER);

        // Bottom button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(new Color(245, 245, 245));

        viewDetailsButton = createStyledButton("View Details", primaryColor, Color.WHITE);
        viewDetailsButton.addActionListener(e -> viewBookingDetails());

        cancelButton = createStyledButton("Cancel Booking", errorColor, Color.WHITE);
        cancelButton.addActionListener(e -> cancelBooking());

        buttonPanel.add(viewDetailsButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Load bookings based on filter
     */
    private void loadBookings(String filter) {
        tableModel.setRowCount(0);

        List<Booking> bookings;

        switch (filter) {
            case "UPCOMING":
                bookings = BookingDAO.getUpcomingBookings(customer.getUserId());
                break;
            case "PAST":
                bookings = BookingDAO.getPastBookings(customer.getUserId());
                break;
            case "CONFIRMED":
                bookings = BookingDAO.getBookingsByCustomer(customer.getUserId());
                bookings.removeIf(b -> !b.getStatus().equals("CONFIRMED"));
                break;
            case "CANCELLED":
                bookings = BookingDAO.getBookingsByCustomer(customer.getUserId());
                bookings.removeIf(b -> !b.getStatus().equals("CANCELLED"));
                break;
            default: // ALL
                bookings = BookingDAO.getBookingsByCustomer(customer.getUserId());
                break;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Booking booking : bookings) {
            Hall hall = HallDAO.getHallById(booking.getHallId());
            String hallName = hall != null ? hall.getHallName() : "Unknown";

            tableModel.addRow(new Object[]{
                    booking.getBookingId(),
                    hallName,
                    booking.getEventType(),
                    booking.getStartDateTime().format(formatter),
                    booking.getEndDateTime().format(formatter),
                    String.format("%.2f", booking.getTotalAmount()),
                    booking.getStatus()
            });
        }

        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No bookings found for the selected filter.",
                    "No Bookings",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * View booking details
     */
    private void viewBookingDetails() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a booking to view details.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = (String) tableModel.getValueAt(selectedRow, 0);
        Booking booking = BookingDAO.getBookingById(bookingId);

        if (booking == null) {
            JOptionPane.showMessageDialog(this,
                    "Booking not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Hall hall = HallDAO.getHallById(booking.getHallId());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        String details = String.format(
                "BOOKING DETAILS\n\n" +
                        "Booking ID: %s\n" +
                        "Status: %s\n\n" +
                        "HALL INFORMATION\n" +
                        "Hall: %s\n" +
                        "Type: %s\n" +
                        "Location: %s\n\n" +
                        "EVENT INFORMATION\n" +
                        "Event Type: %s\n" +
                        "Start: %s\n" +
                        "End: %s\n\n" +
                        "PAYMENT INFORMATION\n" +
                        "Amount: RM %.2f\n" +
                        "Payment Method: %s\n" +
                        "Booking Date: %s",
                booking.getBookingId(),
                booking.getStatus(),
                hall != null ? hall.getHallName() : "Unknown",
                hall != null ? hall.getHallType() : "Unknown",
                hall != null ? hall.getLocation() : "Unknown",
                booking.getEventType(),
                booking.getStartDateTime().format(formatter),
                booking.getEndDateTime().format(formatter),
                booking.getTotalAmount(),
                booking.getPaymentMethod(),
                booking.getBookingDate().format(formatter)
        );

        JTextArea textArea = new JTextArea(details);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this,
                scrollPane,
                "Booking Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Cancel booking
     */
    private void cancelBooking() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a booking to cancel.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String bookingId = (String) tableModel.getValueAt(selectedRow, 0);
        Booking booking = BookingDAO.getBookingById(bookingId);

        if (booking == null) {
            JOptionPane.showMessageDialog(this,
                    "Booking not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if already cancelled
        if (booking.getStatus().equals("CANCELLED")) {
            JOptionPane.showMessageDialog(this,
                    "This booking is already cancelled!",
                    "Already Cancelled",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check if it's at least 3 days before the booking date
        LocalDateTime now = LocalDateTime.now();
        long daysUntilBooking = ChronoUnit.DAYS.between(now, booking.getStartDateTime());

        if (daysUntilBooking < 3) {
            JOptionPane.showMessageDialog(this,
                    "Cancellation must be made at least 3 days before the booking date!\n" +
                            "Days until booking: " + daysUntilBooking,
                    "Cannot Cancel",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Confirm cancellation
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to cancel this booking?\n" +
                        "Booking ID: " + booking.getBookingId() + "\n" +
                        "Event: " + booking.getEventType() + "\n" +
                        "Date: " + booking.getStartDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = BookingDAO.cancelBooking(bookingId);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Booking cancelled successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadBookings((String) filterComboBox.getSelectedItem());
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to cancel booking!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Create styled button
     */
    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }
}