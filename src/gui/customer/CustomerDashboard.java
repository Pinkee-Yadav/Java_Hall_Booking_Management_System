// File: src/ui/customer/CustomerDashboard.java
package gui.customer;

import models.Customer;
import gui.MainDashboard;

// IMPORTANT: Import the new panels (Day 3)
import gui.customer.BookingPanel;
import gui.customer.MyBookingsPanel;
import gui.customer.IssuePanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * CustomerDashboard - Main screen for customers after login
 * UPDATED for Day 3: All features now working!
 */
public class CustomerDashboard extends JFrame {

    private Customer customer;
    private JPanel contentPanel;

    // Colors - Blue theme for customers
    private Color primaryColor = new Color(33, 150, 243); // Blue
    private Color secondaryColor = new Color(144, 202, 249); // Light blue
    private Color backgroundColor = new Color(245, 245, 245);
    private Color cardColor = Color.WHITE;

    public CustomerDashboard(Customer customer) {
        this.customer = customer;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Customer Dashboard - " + customer.getFullName());
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(backgroundColor);

        // Create top panel
        add(createTopPanel(), BorderLayout.NORTH);

        // Create left sidebar
        add(createSidebarPanel(), BorderLayout.WEST);

        // Create center content panel
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Show welcome panel by default
        showWelcomePanel();

        add(contentPanel, BorderLayout.CENTER);
    }

    /**
     * Create top panel with title and user info
     */
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(primaryColor);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Title
        JLabel titleLabel = new JLabel("Customer Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        // User info panel
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(primaryColor);

        JLabel userLabel = new JLabel("Welcome, " + customer.getFullName() + " ");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = createStyledButton("Logout", new Color(244, 67, 54), Color.WHITE);
        logoutButton.setPreferredSize(new Dimension(100, 30));
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });

        userPanel.add(userLabel);
        userPanel.add(logoutButton);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(userPanel, BorderLayout.EAST);

        return topPanel;
    }

    /**
     * Create sidebar with navigation buttons
     */
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(66, 66, 66));
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // Navigation buttons
        JButton homeButton = createNavButton("🏠 Home", "home");
        JButton bookHallButton = createNavButton("📅 Book Hall", "book");
        JButton myBookingsButton = createNavButton("📋 My Bookings", "bookings");
        JButton profileButton = createNavButton("👤 Profile", "profile");
        JButton issuesButton = createNavButton("⚠️ Report Issue", "issues");

        // Add buttons
        sidebar.add(homeButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(bookHallButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(myBookingsButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(profileButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(issuesButton);
        sidebar.add(Box.createVerticalGlue()); // Push buttons to top

        return sidebar;
    }

    /**
     * Create navigation button
     */
    private JButton createNavButton(String text, String action) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 45));
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(66, 66, 66));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(primaryColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(66, 66, 66));
            }
        });

        // Click action
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleNavigation(action);
            }
        });

        return button;
    }

    /**
     * Handle navigation button clicks
     * FIXED: Now loads the actual panels!
     */
    private void handleNavigation(String action) {
        contentPanel.removeAll();

        switch (action) {
            case "home":
                showWelcomePanel();
                break;
            case "book":
                // Load BookingPanel
                contentPanel.add(new BookingPanel(customer), BorderLayout.CENTER);
                break;
            case "bookings":
                // Load MyBookingsPanel
                contentPanel.add(new MyBookingsPanel(customer), BorderLayout.CENTER);
                break;
            case "profile":
                showProfilePanel();
                break;
            case "issues":
                // Load IssuePanel
                contentPanel.add(new IssuePanel(customer), BorderLayout.CENTER);
                break;
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * Show welcome panel (home)
     */
    private void showWelcomePanel() {
        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setBackground(backgroundColor);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel welcomeLabel = new JLabel("Welcome to Hall Symphony Inc.");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 32));
        welcomeLabel.setForeground(primaryColor);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel("Hello, " + customer.getFullName() + "!");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        nameLabel.setForeground(new Color(117, 117, 117));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Info cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsPanel.setBackground(backgroundColor);
        cardsPanel.setMaximumSize(new Dimension(800, 150));

        cardsPanel.add(createInfoCard("Total Bookings", String.valueOf(customer.getTotalBookings()), primaryColor));
        cardsPanel.add(createInfoCard("Account Status", "Active", new Color(76, 175, 80)));
        cardsPanel.add(createInfoCard("Member Since", "2024", new Color(255, 152, 0)));

        welcomePanel.add(welcomeLabel);
        welcomePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        welcomePanel.add(nameLabel);
        welcomePanel.add(Box.createRigidArea(new Dimension(0, 40)));
        welcomePanel.add(cardsPanel);
        welcomePanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Quick actions
        JLabel quickActionsLabel = new JLabel("Quick Actions");
        quickActionsLabel.setFont(new Font("Arial", Font.BOLD, 18));
        quickActionsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actionsPanel.setBackground(backgroundColor);

        JButton bookButton = createStyledButton("Book a Hall", primaryColor, Color.WHITE);
        bookButton.addActionListener(e -> handleNavigation("book"));

        JButton viewButton = createStyledButton("View Bookings", secondaryColor, Color.BLACK);
        viewButton.addActionListener(e -> handleNavigation("bookings"));

        actionsPanel.add(bookButton);
        actionsPanel.add(viewButton);

        welcomePanel.add(quickActionsLabel);
        welcomePanel.add(Box.createRigidArea(new Dimension(0, 15)));
        welcomePanel.add(actionsPanel);

        contentPanel.add(welcomePanel, BorderLayout.CENTER);
    }

    /**
     * Show profile panel
     */
    private void showProfilePanel() {
        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
        profilePanel.setBackground(backgroundColor);
        profilePanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel titleLabel = new JLabel("My Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(primaryColor);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Profile info card
        JPanel infoCard = new JPanel();
        infoCard.setLayout(new GridLayout(7, 2, 10, 15));
        infoCard.setBackground(cardColor);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        infoCard.setMaximumSize(new Dimension(600, 400));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        addProfileRow(infoCard, "User ID:", customer.getUserId());
        addProfileRow(infoCard, "Username:", customer.getUsername());
        addProfileRow(infoCard, "Full Name:", customer.getFullName());
        addProfileRow(infoCard, "Email:", customer.getEmail());
        addProfileRow(infoCard, "Phone:", customer.getPhone());
        addProfileRow(infoCard, "Address:", customer.getAddress());
        addProfileRow(infoCard, "Total Bookings:", String.valueOf(customer.getTotalBookings()));

        JButton editButton = createStyledButton("Edit Profile", primaryColor, Color.WHITE);
        editButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(CustomerDashboard.this,
                        "Profile editing feature coming soon!",
                        "Coming Soon",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        profilePanel.add(titleLabel);
        profilePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        profilePanel.add(infoCard);
        profilePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        profilePanel.add(editButton);

        contentPanel.add(profilePanel, BorderLayout.NORTH);
    }

    /**
     * Add profile row
     */
    private void addProfileRow(JPanel panel, String label, String value) {
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(labelComponent);
        panel.add(valueComponent);
    }

    /**
     * Create info card
     */
    private JPanel createInfoCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(cardColor);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(117, 117, 117));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(valueLabel);

        return card;
    }

    /**
     * Handle logout
     */
    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            MainDashboard mainDashboard = new MainDashboard();
            mainDashboard.setVisible(true);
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
        button.setPreferredSize(new Dimension(150, 40));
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