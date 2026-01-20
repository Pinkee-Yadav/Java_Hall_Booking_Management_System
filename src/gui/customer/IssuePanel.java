// File: src/ui/customer/IssuePanel.java
package gui.customer;

import dao.*;
import models.*;
import utils.FileManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * IssuePanel - Report and track issues
 *
 * Features:
 * - Report new issue
 * - View reported issues
 * - Check issue status
 */
public class IssuePanel extends JPanel {

    private Customer customer;
    private JTable issueTable;
    private DefaultTableModel tableModel;
    private JButton reportButton;
    private JButton refreshButton;
    private JButton viewDetailsButton;

    // Colors
    private Color primaryColor = new Color(33, 150, 243);
    private Color successColor = new Color(76, 175, 80);

    public IssuePanel(Customer customer) {
        this.customer = customer;
        initializeUI();
        loadIssues();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));

        JLabel titleLabel = new JLabel("My Issues");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(primaryColor);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(245, 245, 245));

        reportButton = createStyledButton("Report New Issue", successColor, Color.WHITE);
        reportButton.addActionListener(e -> showReportIssueDialog());

        refreshButton = createStyledButton("Refresh", primaryColor, Color.WHITE);
        refreshButton.addActionListener(e -> {
            loadIssues();
            JOptionPane.showMessageDialog(this, "Issues refreshed!");
        });

        buttonPanel.add(reportButton);
        buttonPanel.add(refreshButton);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Issue ID", "Booking ID", "Hall", "Description", "Status", "Reported Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        issueTable = new JTable(tableModel);
        issueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        issueTable.setRowHeight(30);
        issueTable.setFont(new Font("Arial", Font.PLAIN, 13));
        issueTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        issueTable.getTableHeader().setBackground(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(issueTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        add(scrollPane, BorderLayout.CENTER);

        // Bottom button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(new Color(245, 245, 245));

        viewDetailsButton = createStyledButton("View Details", primaryColor, Color.WHITE);
        viewDetailsButton.addActionListener(e -> viewIssueDetails());

        bottomPanel.add(viewDetailsButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Load customer's issues
     */
    private void loadIssues() {
        tableModel.setRowCount(0);

        List<Issue> issues = IssueDAO.getIssuesByCustomer(customer.getUserId());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Issue issue : issues) {
            Hall hall = HallDAO.getHallById(issue.getHallId());
            String hallName = hall != null ? hall.getHallName() : "Unknown";

            // Truncate description for table display
            String shortDesc = issue.getDescription();
            if (shortDesc.length() > 50) {
                shortDesc = shortDesc.substring(0, 47) + "...";
            }

            tableModel.addRow(new Object[]{
                    issue.getIssueId(),
                    issue.getBookingId(),
                    hallName,
                    shortDesc,
                    issue.getStatus(),
                    issue.getReportedDate().format(formatter)
            });
        }

        if (issues.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "You have not reported any issues yet.",
                    "No Issues",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Show dialog to report new issue
     */
    private void showReportIssueDialog() {
        // Get customer's bookings
        List<Booking> bookings = BookingDAO.getBookingsByCustomer(customer.getUserId());

        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "You need to have a booking before reporting an issue.",
                    "No Bookings",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Report New Issue", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("Report an Issue");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Booking selection
        JLabel bookingLabel = new JLabel("Select Booking:");
        bookingLabel.setFont(new Font("Arial", Font.BOLD, 14));
        bookingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] bookingOptions = new String[bookings.size()];
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            Hall h = HallDAO.getHallById(b.getHallId());
            bookingOptions[i] = b.getBookingId() + " - " + (h != null ? h.getHallName() : "Unknown") +
                    " (" + b.getEventType() + ")";
        }

        JComboBox<String> bookingCombo = new JComboBox<>(bookingOptions);
        bookingCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        bookingCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Description
        JLabel descLabel = new JLabel("Describe the Issue:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 14));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descArea = new JTextArea(8, 30);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(new Font("Arial", Font.PLAIN, 13));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton submitButton = createStyledButton("Submit", successColor, Color.WHITE);
        submitButton.addActionListener(e -> {
            String description = descArea.getText().trim();

            if (description.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Please describe the issue!",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Get selected booking
            int selectedIndex = bookingCombo.getSelectedIndex();
            Booking selectedBooking = bookings.get(selectedIndex);

            // Create issue
            Issue issue = new Issue(
                    FileManager.generateId("ISS"),
                    customer.getUserId(),
                    selectedBooking.getBookingId(),
                    selectedBooking.getHallId(),
                    description
            );

            boolean success = IssueDAO.createIssue(issue);

            if (success) {
                JOptionPane.showMessageDialog(dialog,
                        "Issue reported successfully!\nOur team will review it soon.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadIssues();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Failed to report issue!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelButton = createStyledButton("Cancel", new Color(200, 200, 200), Color.BLACK);
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        // Add components
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(bookingLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(bookingCombo);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(descLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(descScroll);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(buttonPanel);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    /**
     * View issue details
     */
    private void viewIssueDetails() {
        int selectedRow = issueTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an issue to view details.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String issueId = (String) tableModel.getValueAt(selectedRow, 0);
        Issue issue = IssueDAO.getIssueById(issueId);

        if (issue == null) {
            JOptionPane.showMessageDialog(this,
                    "Issue not found!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Hall hall = HallDAO.getHallById(issue.getHallId());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        String details = String.format(
                "ISSUE DETAILS\n\n" +
                        "Issue ID: %s\n" +
                        "Booking ID: %s\n" +
                        "Hall: %s\n" +
                        "Status: %s\n" +
                        "Reported: %s\n\n" +
                        "DESCRIPTION:\n%s\n\n" +
                        "MANAGER RESPONSE:\n%s\n\n" +
                        "ASSIGNED TO:\n%s",
                issue.getIssueId(),
                issue.getBookingId(),
                hall != null ? hall.getHallName() : "Unknown",
                issue.getStatus(),
                issue.getReportedDate().format(formatter),
                issue.getDescription(),
                issue.getManagerResponse() != null && !issue.getManagerResponse().isEmpty()
                        ? issue.getManagerResponse() : "No response yet",
                issue.getAssignedSchedulerId() != null && !issue.getAssignedSchedulerId().isEmpty()
                        ? issue.getAssignedSchedulerId() : "Not assigned yet"
        );

        JTextArea textArea = new JTextArea(details);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this,
                scrollPane,
                "Issue Details",
                JOptionPane.INFORMATION_MESSAGE);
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
        button.setPreferredSize(new Dimension(160, 35));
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