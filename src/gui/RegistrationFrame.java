// File: src/ui/RegistrationFrame.java
package gui;

import dao.UserDAO;
import models.Customer;
import utils.FileManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * RegistrationFrame - Customer registration screen
 *
 * Features:
 * - Customer can create new account
 * - All required fields
 * - Simple validation (no ValidationUtils)
 * - Duplicate username check
 */
public class RegistrationFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField fullNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextArea addressArea;
    private JButton registerButton;
    private JButton cancelButton;
    private JFrame parentFrame;

    // Colors
    private Color primaryColor = new Color(33, 150, 243);
    private Color successColor = new Color(76, 175, 80);
    private Color backgroundColor = new Color(245, 245, 245);

    public RegistrationFrame(JFrame parent) {
        this.parentFrame = parent;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Register - New Customer Account");
        setSize(500, 650);
        setLocationRelativeTo(parentFrame);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(backgroundColor);

        // Main panel with scroll
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(backgroundColor);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Title
        JLabel titleLabel = new JLabel("Create New Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(primaryColor);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Fill in the details below to register");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(117, 117, 117));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Form fields
        usernameField = new JTextField(20);
        mainPanel.add(createInputPanel("Username:", usernameField));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        passwordField = new JPasswordField(20);
        mainPanel.add(createInputPanel("Password:", passwordField));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        confirmPasswordField = new JPasswordField(20);
        mainPanel.add(createInputPanel("Confirm Password:", confirmPasswordField));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        fullNameField = new JTextField(20);
        mainPanel.add(createInputPanel("Full Name:", fullNameField));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        emailField = new JTextField(20);
        mainPanel.add(createInputPanel("Email:", emailField));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        phoneField = new JTextField(20);
        mainPanel.add(createInputPanel("Phone Number:", phoneField));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Address field (text area)
        JPanel addressPanel = new JPanel();
        addressPanel.setLayout(new BoxLayout(addressPanel, BoxLayout.Y_AXIS));
        addressPanel.setBackground(backgroundColor);

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(new Font("Arial", Font.BOLD, 14));
        addressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        addressArea = new JTextArea(3, 20);
        addressArea.setFont(new Font("Arial", Font.PLAIN, 14));
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        addressPanel.add(addressLabel);
        addressPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        addressPanel.add(addressScroll);

        mainPanel.add(addressPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(backgroundColor);

        registerButton = createStyledButton("Register", successColor, Color.WHITE);
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRegistration();
            }
        });

        cancelButton = createStyledButton("Cancel", new Color(200, 200, 200), Color.BLACK);
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel);

        // Add to scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Create input panel with label and field
     */
    private JPanel createInputPanel(String labelText, JTextField field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(backgroundColor);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(field);

        return panel;
    }

    /**
     * Handle registration
     * Simple validation without ValidationUtils
     */
    private void handleRegistration() {
        // Get values
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressArea.getText().trim();

        // Simple validation (no ValidationUtils)
        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() ||
                email.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields!",
                    "Incomplete Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check password length
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "Password must be at least 6 characters long!",
                    "Weak Password",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check password match
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "Passwords do not match!",
                    "Password Mismatch",
                    JOptionPane.ERROR_MESSAGE);
            confirmPasswordField.setText("");
            return;
        }

        // Check if username already exists
        if (UserDAO.usernameExists(username)) {
            JOptionPane.showMessageDialog(this,
                    "Username already exists! Please choose another.",
                    "Username Taken",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create new customer
        Customer newCustomer = new Customer(
                FileManager.generateId("CUS"),
                username,
                password,
                fullName,
                email,
                phone,
                address
        );

        // Save to database
        boolean success = UserDAO.createUser(newCustomer);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Registration successful! You can now login.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose(); // Close registration window
        } else {
            JOptionPane.showMessageDialog(this,
                    "Registration failed! Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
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