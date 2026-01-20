// File: src/models/Administrator.java
package models;

public class Administrator extends User {
    private String employeeId;

    public Administrator(String userId, String username, String password, String fullName,
                         String email, String phone, String employeeId) {
        super(userId, username, password, fullName, email, phone, "ADMIN");
        this.employeeId = employeeId;
    }

    @Override
    public String getUserRole() {
        return "ADMIN";
    }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    @Override
    public String toFileString() {
        return super.toFileString() + "|" + employeeId;
    }
}