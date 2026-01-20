// File: src/models/Customer.java
package models;

/**
 * Customer class - Inherits from User
 * Demonstrates Inheritance
 */
public class Customer extends User {
    private String address;
    private int totalBookings;

    public Customer(String userId, String username, String password, String fullName,
                    String email, String phone, String address) {
        super(userId, username, password, fullName, email, phone, "CUSTOMER");
        this.address = address;
        this.totalBookings = 0;
    }

    @Override
    public String getUserRole() {
        return "CUSTOMER";
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getTotalBookings() { return totalBookings; }
    public void setTotalBookings(int totalBookings) { this.totalBookings = totalBookings; }

    @Override
    public String toFileString() {
        return super.toFileString() + "|" + address + "|" + totalBookings;
    }
}