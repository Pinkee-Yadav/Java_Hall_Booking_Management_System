// File: src/ui/LoginFrame.java
package gui;

import dao.UserDAO;
import models.*;
import gui.customer.CustomerDashboard;
// Import other dashboards when created in Day 3

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginFrame - Login screen for all user types
 *
 * Features:
 * - Username and password input
 * - Login button with authentication
 * - Role-based dashboard routing
 * - Simple validation (no ValidationUtils)
 */
public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton cancelButton;
    private JFrame parentFrame;

    // Colors
    private Color primaryColor = new Color(33, 150, 243);
    private Color successColor = new Color(76, 175, 80);
    private Color backgroundColor = new Color(245, 245, 245);

    public LoginFrame(JFrame parent) {
        this.parentFrame = parent;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Login - Hall Booking System");
        setSize(450, 400);
        setLocationRelativeTo(parentFrame);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(backgroundColor);

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(backgroundColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        // Title
        JLabel titleLabel = new JLabel("Login to Your Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(primaryColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Enter your credentials to continue");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(117, 117, 117));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Username panel
        JPanel usernamePanel = createInputPanel("Username:", usernameField = new JTextField(20));
        mainPanel.add(usernamePanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Password panel
        passwordField = new JPasswordField(20);
        JPanel passwordPanel = createInputPanel("Password:", passwordField);
        mainPanel.add(passwordPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(backgroundColor);

        loginButton = createStyledButton("Login", successColor, Color.WHITE);
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        cancelButton = createStyledButton("Cancel", new Color(200, 200, 200), Color.BLACK);
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        buttonPanel.add(loginButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel);

        add(mainPanel, BorderLayout.CENTER);

        // Enter key to login
        getRootPane().setDefaultButton(loginButton);
    }

    /**
     * Create input panel with label and field
     */
    private JPanel createInputPanel(String labelText, JTextField field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(backgroundColor);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 15));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(field);

        return panel;
    }

    /**
     * Handle login button click
     * No ValidationUtils - simple checks only
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Simple validation (no ValidationUtils file)
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password.",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Authenticate using DAO
        User user = UserDAO.authenticate(username, password);

        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid username or password!",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
            passwordField.setText(""); // Clear password field
            return;
        }

        // Check if account is active
        if (!user.isActive()) {
            JOptionPane.showMessageDialog(this,
                    "Your account has been deactivated. Please contact admin.",
                    "Account Inactive",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Login successful - go directly to dashboard
        openDashboard(user);
    }

    /**
     * Open appropriate dashboard based on user role
     */
    private void openDashboard(User user) {
        String role = user.getUserRole();

        switch (role) {
            case "CUSTOMER":
                // Open Customer Dashboard
                Customer customer = (Customer) user;
                CustomerDashboard customerDashboard = new CustomerDashboard(customer);
                customerDashboard.setVisible(true);
                break;

            case "SCHEDULER":
                // Open Scheduler Dashboard (will create in Day 3)
                JOptionPane.showMessageDialog(this,
                        "Scheduler Dashboard coming in Day 3!",
                        "Info",
                        JOptionPane.INFORMATION_MESSAGE);
                return; // Don't close frames yet

            case "ADMIN":
                // Open Admin Dashboard (will create in Day 3)
                JOptionPane.showMessageDialog(this,
                        "Admin Dashboard coming in Day 3!",
                        "Info",
                        JOptionPane.INFORMATION_MESSAGE);
                return; // Don't close frames yet

            case "MANAGER":
                // Open Manager Dashboard (will create in Day 4)
                JOptionPane.showMessageDialog(this,
                        "Manager Dashboard coming in Day 4!",
                        "Info",
                        JOptionPane.INFORMATION_MESSAGE);
                return; // Don't close frames yet

            default:
                JOptionPane.showMessageDialog(this,
                        "Unknown user role!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
        }

        // Close login and main dashboard
        this.dispose();
        parentFrame.dispose();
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
        button.setPreferredSize(new Dimension(120, 40));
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