// File: src/ui/customer/BookingPanel.java
package gui.customer;

import dao.*;
import models.*;
import utils.FileManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * BookingPanel - Customer can book halls
 * FIXED: Now checks hall availability before booking
 */
public class BookingPanel extends JPanel {

    private Customer customer;
    private JTable hallTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> hallTypeFilter;
    private JSpinner dateSpinner;
    private JSpinner startTimeSpinner;
    private JSpinner endTimeSpinner;
    private JTextField eventTypeField;
    private JLabel totalCostLabel;
    private JButton bookButton;
    private JButton calculateButton;
    private JButton checkAvailabilityButton;

    private Hall selectedHall;
    private double totalCost = 0;

    // Colors
    private Color primaryColor = new Color(33, 150, 243);
    private Color successColor = new Color(76, 175, 80);

    public BookingPanel(Customer customer) {
        this.customer = customer;
        initializeUI();
        loadAvailableHalls("ALL");
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 245));
        JLabel titleLabel = new JLabel("Book a Hall");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(primaryColor);
        titlePanel.add(titleLabel);

        add(titlePanel, BorderLayout.NORTH);

        // Main content (split: left = halls, right = booking form)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(550); // Wider left panel for hall details
        splitPane.setBackground(new Color(245, 245, 245));

        splitPane.setLeftComponent(createHallListPanel());
        splitPane.setRightComponent(createBookingFormPanel());

        add(splitPane, BorderLayout.CENTER);
    }

    /**
     * Create left panel - Hall list with better column widths
     */
    private JPanel createHallListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(Color.WHITE);

        JLabel filterLabel = new JLabel("Filter by Type:");
        String[] types = {"ALL", "AUDITORIUM", "BANQUET", "MEETING_ROOM"};
        hallTypeFilter = new JComboBox<>(types);
        hallTypeFilter.addActionListener(e -> loadAvailableHalls((String) hallTypeFilter.getSelectedItem()));

        filterPanel.add(filterLabel);
        filterPanel.add(hallTypeFilter);

        // Table with wider columns
        String[] columns = {"Hall Name", "Type", "Capacity", "Rate/Hour", "Location"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        hallTable = new JTable(tableModel);
        hallTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hallTable.setRowHeight(30);
        hallTable.getTableHeader().setBackground(new Color(220, 220, 220));
        hallTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Set column widths for better display
        hallTable.getColumnModel().getColumn(0).setPreferredWidth(150); // Hall Name
        hallTable.getColumnModel().getColumn(1).setPreferredWidth(100); // Type
        hallTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Capacity
        hallTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Rate
        hallTable.getColumnModel().getColumn(4).setPreferredWidth(120); // Location

        // Selection listener
        hallTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && hallTable.getSelectedRow() != -1) {
                int row = hallTable.getSelectedRow();
                String hallName = (String) tableModel.getValueAt(row, 0);
                // Find hall by name
                List<Hall> halls = HallDAO.getActiveHalls();
                for (Hall hall : halls) {
                    if (hall.getHallName().equals(hallName)) {
                        selectedHall = hall;
                        updateBookingFormWithSelectedHall();
                        break;
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(hallTable);

        // Info label at bottom
        JLabel infoLabel = new JLabel("Select a hall and check availability for your date/time");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        infoLabel.setForeground(new Color(117, 117, 117));

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(infoLabel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Create right panel - Booking form
     */
    private JPanel createBookingFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel formTitle = new JLabel("Booking Details");
        formTitle.setFont(new Font("Arial", Font.BOLD, 18));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Selected hall info - make it scrollable
        JTextArea selectedHallArea = new JTextArea("Selected Hall: None\nSelect a hall from the list");
        selectedHallArea.setFont(new Font("Arial", Font.PLAIN, 12));
        selectedHallArea.setForeground(new Color(117, 117, 117));
        selectedHallArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedHallArea.setEditable(false);
        selectedHallArea.setLineWrap(true);
        selectedHallArea.setWrapStyleWord(true);
        selectedHallArea.setBackground(new Color(255, 255, 220));
        selectedHallArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        selectedHallArea.setName("selectedHallArea");
        selectedHallArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        // Date selection
        JLabel dateLabel = new JLabel("Event Date:");
        dateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setValue(new java.util.Date(System.currentTimeMillis() + 3 * 24 * 60 * 60 * 1000));
        dateSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        dateSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Start time
        JLabel startTimeLabel = new JLabel("Start Time (8:00 AM - 6:00 PM):");
        startTimeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        startTimeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        SpinnerDateModel startTimeModel = new SpinnerDateModel();
        startTimeSpinner = new JSpinner(startTimeModel);
        JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startTimeSpinner, "HH:mm");
        startTimeSpinner.setEditor(startEditor);
        startTimeSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        startTimeSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        // End time
        JLabel endTimeLabel = new JLabel("End Time:");
        endTimeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        endTimeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        SpinnerDateModel endTimeModel = new SpinnerDateModel();
        endTimeSpinner = new JSpinner(endTimeModel);
        JSpinner.DateEditor endEditor = new JSpinner.DateEditor(endTimeSpinner, "HH:mm");
        endTimeSpinner.setEditor(endEditor);
        endTimeSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        endTimeSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Event type
        JLabel eventLabel = new JLabel("Event Type:");
        eventLabel.setFont(new Font("Arial", Font.BOLD, 14));
        eventLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        eventTypeField = new JTextField();
        eventTypeField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        eventTypeField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Cost display
        totalCostLabel = new JLabel("Total Cost: RM 0.00");
        totalCostLabel.setFont(new Font("Arial", Font.BOLD, 20));
        totalCostLabel.setForeground(primaryColor);
        totalCostLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Availability status label
        JLabel availabilityLabel = new JLabel("");
        availabilityLabel.setFont(new Font("Arial", Font.BOLD, 12));
        availabilityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        availabilityLabel.setName("availabilityLabel");

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        checkAvailabilityButton = createStyledButton("Check Availability", new Color(255, 152, 0), Color.WHITE);
        checkAvailabilityButton.addActionListener(e -> checkAvailability());

        calculateButton = createStyledButton("Calculate Cost", primaryColor, Color.WHITE);
        calculateButton.addActionListener(e -> calculateCost());
        calculateButton.setEnabled(false);

        bookButton = createStyledButton("Book Now", successColor, Color.WHITE);
        bookButton.addActionListener(e -> processBooking());
        bookButton.setEnabled(false);

        buttonPanel.add(checkAvailabilityButton);
        buttonPanel.add(calculateButton);
        buttonPanel.add(bookButton);

        // Add components
        panel.add(formTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(selectedHallArea);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(dateLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(dateSpinner);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(startTimeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(startTimeSpinner);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(endTimeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(endTimeSpinner);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(eventLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(eventTypeField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(availabilityLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(totalCostLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(buttonPanel);

        return panel;
    }

    /**
     * Load available halls - NO POPUP MESSAGE
     */
    private void loadAvailableHalls(String type) {
        tableModel.setRowCount(0);

        List<Hall> halls;
        if (type.equals("ALL")) {
            halls = HallDAO.getActiveHalls();
        } else {
            halls = HallDAO.getHallsByType(type);
        }

        // Just load halls, no popup if empty
        for (Hall hall : halls) {
            tableModel.addRow(new Object[]{
                    hall.getHallName(),
                    hall.getHallType(),
                    hall.getCapacity() + " people",
                    "RM " + String.format("%.2f", hall.getHourlyRate()),
                    hall.getLocation()
            });
        }
    }

    /**
     * Update form when hall selected - show all details
     */
    private void updateBookingFormWithSelectedHall() {
        if (selectedHall != null) {
            // Find the text area
            for (Component comp : ((JPanel) ((JSplitPane) getComponent(1)).getRightComponent()).getComponents()) {
                if (comp instanceof JTextArea && comp.getName() != null && comp.getName().equals("selectedHallArea")) {
                    String details = String.format(
                            "Selected Hall: %s\n" +
                                    "Type: %s | Capacity: %d | Rate: RM %.2f/hr\n" +
                                    "Location: %s\n" +
                                    "Facilities: %s",
                            selectedHall.getHallName(),
                            selectedHall.getHallType(),
                            selectedHall.getCapacity(),
                            selectedHall.getHourlyRate(),
                            selectedHall.getLocation(),
                            selectedHall.getFacilities()
                    );
                    ((JTextArea) comp).setText(details);
                    break;
                }
            }

            // Reset availability status
            updateAvailabilityLabel("", Color.BLACK);

            // Reset buttons and cost
            totalCost = 0;
            totalCostLabel.setText("Total Cost: RM 0.00");
            calculateButton.setEnabled(false);
            bookButton.setEnabled(false);
        }
    }

    /**
     * NEW: Check hall availability for selected date/time
     */
    private void checkAvailability() {
        if (selectedHall == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a hall first!",
                    "No Hall Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Get selected date and times
            java.util.Date eventDate = (java.util.Date) dateSpinner.getValue();
            java.util.Date startTime = (java.util.Date) startTimeSpinner.getValue();
            java.util.Date endTime = (java.util.Date) endTimeSpinner.getValue();

            // Convert to LocalDateTime
            LocalDateTime bookingStart = convertToLocalDateTime(eventDate, startTime);
            LocalDateTime bookingEnd = convertToLocalDateTime(eventDate, endTime);

            // Validate time range
            if (!bookingEnd.isAfter(bookingStart)) {
                JOptionPane.showMessageDialog(this,
                        "End time must be after start time!",
                        "Invalid Time Range",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validate business hours
            int startHour = bookingStart.getHour();
            int endHour = bookingEnd.getHour();

            if (startHour < 8 || endHour > 18 || (endHour == 18 && bookingEnd.getMinute() > 0)) {
                JOptionPane.showMessageDialog(this,
                        "Business hours are 8:00 AM to 6:00 PM only!",
                        "Invalid Time",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Check if hall is available using DAO
            boolean isAvailable = HallDAO.isHallAvailable(selectedHall.getHallId(), bookingStart, bookingEnd);

            if (isAvailable) {
                updateAvailabilityLabel("✓ Hall is AVAILABLE for this time slot!", new Color(76, 175, 80));
                calculateButton.setEnabled(true);
            } else {
                updateAvailabilityLabel("✗ Hall is NOT AVAILABLE - Already booked!", new Color(244, 67, 54));
                calculateButton.setEnabled(false);
                bookButton.setEnabled(false);
                totalCostLabel.setText("Total Cost: RM 0.00");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error checking availability: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Helper to update availability label
     */
    private void updateAvailabilityLabel(String text, Color color) {
        for (Component comp : ((JPanel) ((JSplitPane) getComponent(1)).getRightComponent()).getComponents()) {
            if (comp instanceof JLabel && comp.getName() != null && comp.getName().equals("availabilityLabel")) {
                ((JLabel) comp).setText(text);
                ((JLabel) comp).setForeground(color);
                break;
            }
        }
    }

    /**
     * Calculate total cost - only if availability checked
     */
    private void calculateCost() {
        if (selectedHall == null) {
            JOptionPane.showMessageDialog(this, "Please select a hall first!", "No Hall Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            java.util.Date startTime = (java.util.Date) startTimeSpinner.getValue();
            java.util.Date endTime = (java.util.Date) endTimeSpinner.getValue();

            java.util.Calendar startCal = java.util.Calendar.getInstance();
            startCal.setTime(startTime);
            int startHour = startCal.get(java.util.Calendar.HOUR_OF_DAY);
            int startMinute = startCal.get(java.util.Calendar.MINUTE);

            java.util.Calendar endCal = java.util.Calendar.getInstance();
            endCal.setTime(endTime);
            int endHour = endCal.get(java.util.Calendar.HOUR_OF_DAY);
            int endMinute = endCal.get(java.util.Calendar.MINUTE);

            double hours = (endHour - startHour) + (endMinute - startMinute) / 60.0;

            if (hours <= 0) {
                JOptionPane.showMessageDialog(this, "End time must be after start time!", "Invalid Time Range", JOptionPane.WARNING_MESSAGE);
                return;
            }

            totalCost = hours * selectedHall.getHourlyRate();
            totalCostLabel.setText(String.format("Total Cost: RM %.2f (%.1f hours)", totalCost, hours));
            bookButton.setEnabled(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error calculating cost: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Process booking - with availability check
     */
    private void processBooking() {
        if (selectedHall == null || totalCost == 0) {
            JOptionPane.showMessageDialog(this, "Please check availability and calculate cost first!", "Incomplete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String eventType = eventTypeField.getText().trim();
        if (eventType.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter event type!", "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            java.util.Date eventDate = (java.util.Date) dateSpinner.getValue();
            java.util.Date startTime = (java.util.Date) startTimeSpinner.getValue();
            java.util.Date endTime = (java.util.Date) endTimeSpinner.getValue();

            LocalDateTime bookingStart = convertToLocalDateTime(eventDate, startTime);
            LocalDateTime bookingEnd = convertToLocalDateTime(eventDate, endTime);

            // Double-check availability before booking
            if (!HallDAO.isHallAvailable(selectedHall.getHallId(), bookingStart, bookingEnd)) {
                JOptionPane.showMessageDialog(this,
                        "Sorry, this hall is no longer available for the selected time!",
                        "Not Available",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Show payment dialog
            String[] paymentMethods = {"Cash", "Credit Card", "Debit Card", "Online Transfer"};
            String payment = (String) JOptionPane.showInputDialog(this,
                    "Select Payment Method:\nTotal Amount: RM " + String.format("%.2f", totalCost),
                    "Payment",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    paymentMethods,
                    paymentMethods[0]);

            if (payment == null) return;

            // Create booking
            Booking booking = new Booking(
                    FileManager.generateId("BK"),
                    customer.getUserId(),
                    selectedHall.getHallId(),
                    bookingStart,
                    bookingEnd,
                    totalCost,
                    eventType
            );
            booking.setPaymentMethod(payment);

            // Save booking
            boolean success = BookingDAO.createBooking(booking);

            if (success) {
                // Update customer booking count
                customer.setTotalBookings(customer.getTotalBookings() + 1);
                UserDAO.updateUser(customer);

                // Show receipt
                showReceipt(booking);

                // Reset form
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to create booking!", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error processing booking: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Show receipt
     */
    private void showReceipt(Booking booking) {
        JDialog receiptDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Booking Receipt", true);
        receiptDialog.setSize(500, 600);
        receiptDialog.setLocationRelativeTo(this);

        JPanel receiptPanel = new JPanel();
        receiptPanel.setLayout(new BoxLayout(receiptPanel, BoxLayout.Y_AXIS));
        receiptPanel.setBackground(Color.WHITE);
        receiptPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel header = new JLabel("HALL SYMPHONY INC.");
        header.setFont(new Font("Arial", Font.BOLD, 24));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subheader = new JLabel("Booking Receipt");
        subheader.setFont(new Font("Arial", Font.PLAIN, 16));
        subheader.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        detailsArea.setBackground(Color.WHITE);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        detailsArea.setText(
                "================================================\n" +
                        "Booking ID: " + booking.getBookingId() + "\n" +
                        "Date: " + LocalDateTime.now().format(formatter) + "\n" +
                        "================================================\n\n" +
                        "CUSTOMER INFORMATION:\n" +
                        "Name: " + customer.getFullName() + "\n" +
                        "Email: " + customer.getEmail() + "\n" +
                        "Phone: " + customer.getPhone() + "\n\n" +
                        "BOOKING DETAILS:\n" +
                        "Hall: " + selectedHall.getHallName() + "\n" +
                        "Type: " + selectedHall.getHallType() + "\n" +
                        "Event: " + booking.getEventType() + "\n" +
                        "Start: " + booking.getStartDateTime().format(formatter) + "\n" +
                        "End: " + booking.getEndDateTime().format(formatter) + "\n\n" +
                        "PAYMENT INFORMATION:\n" +
                        "Hourly Rate: RM " + String.format("%.2f", selectedHall.getHourlyRate()) + "\n" +
                        "Total Amount: RM " + String.format("%.2f", booking.getTotalAmount()) + "\n" +
                        "Payment Method: " + booking.getPaymentMethod() + "\n" +
                        "Status: " + booking.getStatus() + "\n\n" +
                        "================================================\n" +
                        "Thank you for booking with Hall Symphony Inc.!\n" +
                        "================================================"
        );

        JScrollPane scrollPane = new JScrollPane(detailsArea);
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton closeButton = createStyledButton("Close", primaryColor, Color.WHITE);
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeButton.addActionListener(e -> receiptDialog.dispose());

        receiptPanel.add(header);
        receiptPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        receiptPanel.add(subheader);
        receiptPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        receiptPanel.add(scrollPane);
        receiptPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        receiptPanel.add(closeButton);

        receiptDialog.add(receiptPanel);
        receiptDialog.setVisible(true);
    }

    /**
     * Convert Date to LocalDateTime
     */
    private LocalDateTime convertToLocalDateTime(java.util.Date date, java.util.Date time) {
        java.util.Calendar dateCal = java.util.Calendar.getInstance();
        dateCal.setTime(date);

        java.util.Calendar timeCal = java.util.Calendar.getInstance();
        timeCal.setTime(time);

        return LocalDateTime.of(
                dateCal.get(java.util.Calendar.YEAR),
                dateCal.get(java.util.Calendar.MONTH) + 1,
                dateCal.get(java.util.Calendar.DAY_OF_MONTH),
                timeCal.get(java.util.Calendar.HOUR_OF_DAY),
                timeCal.get(java.util.Calendar.MINUTE)
        );
    }

    /**
     * Reset form
     */
    private void resetForm() {
        selectedHall = null;
        totalCost = 0;
        hallTable.clearSelection();
        eventTypeField.setText("");
        totalCostLabel.setText("Total Cost: RM 0.00");
        calculateButton.setEnabled(false);
        bookButton.setEnabled(false);
        updateAvailabilityLabel("", Color.BLACK);

        // Reset selected hall area
        for (Component comp : ((JPanel) ((JSplitPane) getComponent(1)).getRightComponent()).getComponents()) {
            if (comp instanceof JTextArea && comp.getName() != null && comp.getName().equals("selectedHallArea")) {
                ((JTextArea) comp).setText("Selected Hall: None\nSelect a hall from the list");
                break;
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
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}