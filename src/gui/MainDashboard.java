// File: src/ui/MainDashboard.java
package gui;

import dao.HallDAO;
import models.Hall;
import gui.LoginFrame;
import gui.RegistrationFrame;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * MainDashboard - First screen visitors see
 * Shows all available halls and Login/Register buttons
 *
 * Features:
 * - View all halls without login
 * - Filter halls by type
 * - Login button (opens LoginFrame)
 * - Register button (opens RegistrationFrame)
 */
public class MainDashboard extends JFrame {

    // GUI Components
    private JTable hallTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterComboBox;
    private JButton loginButton;
    private JButton registerButton;
    private JButton refreshButton;

    // Colors (hardcoded - no ColorScheme file needed)
    private Color primaryColor = new Color(33, 150, 243); // Blue
    private Color backgroundColor = new Color(245, 245, 245); // Light gray
    private Color cardColor = Color.WHITE;

    public MainDashboard() {
        initializeUI();
        loadHallData("ALL");
    }

    private void initializeUI() {
        // Frame settings
        setTitle("Hall Symphony Inc. - Hall Booking System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(backgroundColor);

        // Create top panel with title and buttons
        add(createTopPanel(), BorderLayout.NORTH);

        // Create center panel with hall table
        add(createCenterPanel(), BorderLayout.CENTER);

        // Create bottom panel with information
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    /**
     * Create top panel with title and action buttons
     */
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(primaryColor);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Title label
        JLabel titleLabel = new JLabel("Hall Symphony Inc. - Available Halls");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        // Button panel (right side)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(primaryColor);

        // Login button
        loginButton = createStyledButton("Login", Color.WHITE, primaryColor);
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openLoginFrame();
            }
        });

        // Register button
        registerButton = createStyledButton("Register", new Color(76, 175, 80), Color.WHITE);
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openRegistrationFrame();
            }
        });

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        return topPanel;
    }

    /**
     * Create center panel with filter and table
     */
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(backgroundColor);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(cardColor);
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Halls"));

        JLabel filterLabel = new JLabel("Hall Type:");
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        String[] filterOptions = {"ALL", "AUDITORIUM", "BANQUET", "MEETING_ROOM"};
        filterComboBox = new JComboBox<>(filterOptions);
        filterComboBox.setPreferredSize(new Dimension(200, 30));
        filterComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedFilter = (String) filterComboBox.getSelectedItem();
                loadHallData(selectedFilter);
            }
        });

        refreshButton = createStyledButton("Refresh", primaryColor, Color.WHITE);
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadHallData((String) filterComboBox.getSelectedItem());
                JOptionPane.showMessageDialog(MainDashboard.this, "Data refreshed!");
            }
        });

        filterPanel.add(filterLabel);
        filterPanel.add(filterComboBox);
        filterPanel.add(refreshButton);

        // Table
        String[] columnNames = {"Hall ID", "Hall Name", "Type", "Capacity", "Rate (RM/hr)", "Location", "Facilities"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        hallTable = new JTable(tableModel);
        hallTable.setFont(new Font("Arial", Font.PLAIN, 13));
        hallTable.setRowHeight(30);
        hallTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        hallTable.getTableHeader().setBackground(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(hallTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // Add components to center panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(backgroundColor);
        tablePanel.add(filterPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(tablePanel, BorderLayout.CENTER);

        return centerPanel;
    }

    /**
     * Create bottom panel with info
     */
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(66, 66, 66));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel infoLabel = new JLabel("To book a hall, please Login or Register first | Operating Hours: 8:00 AM - 6:00 PM Daily");
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        bottomPanel.add(infoLabel);

        return bottomPanel;
    }

    /**
     * Load hall data into table
     */
    private void loadHallData(String filter) {
        // Clear existing rows
        tableModel.setRowCount(0);

        // Get halls from database
        List<Hall> halls;
        if (filter.equals("ALL")) {
            halls = HallDAO.getActiveHalls();
        } else {
            halls = HallDAO.getHallsByType(filter);
        }

        // Add halls to table
        for (Hall hall : halls) {
            Object[] rowData = {
                    hall.getHallId(),
                    hall.getHallName(),
                    hall.getHallType(),
                    hall.getCapacity() + " people",
                    String.format("%.2f", hall.getHourlyRate()),
                    hall.getLocation(),
                    hall.getFacilities()
            };
            tableModel.addRow(rowData);
        }

        // Show message if no halls found
        if (halls.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No halls found for the selected filter.",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Open login window
     */
    private void openLoginFrame() {
        LoginFrame loginFrame = new LoginFrame(this);
        loginFrame.setVisible(true);
    }

    /**
     * Open registration window
     */
    private void openRegistrationFrame() {
        RegistrationFrame registrationFrame = new RegistrationFrame(this);
        registrationFrame.setVisible(true);
    }

    /**
     * Helper method to create styled buttons
     */
    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(120, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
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