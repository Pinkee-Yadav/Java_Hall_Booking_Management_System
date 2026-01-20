// File: src/models/User.java
package models;

import java.io.Serializable;

/**
 * Base User class - Parent class for all user types
 * Demonstrates Inheritance (OOP Concept)
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String userId;
    protected String username;
    protected String password;
    protected String fullName;
    protected String email;
    protected String phone;
    protected String role; // "CUSTOMER", "SCHEDULER", "ADMIN", "MANAGER"
    protected boolean isActive;

    // Constructor
    public User(String userId, String username, String password, String fullName,
                String email, String phone, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.isActive = true;
    }

    // Abstract method - Polymorphism (OOP Concept)
    public abstract String getUserRole();

    // Getters and Setters - Encapsulation (OOP Concept)
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    // Convert to text file format (pipe-delimited)
    public String toFileString() {
        return userId + "|" + username + "|" + password + "|" + fullName + "|"
                + email + "|" + phone + "|" + role + "|" + isActive;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
