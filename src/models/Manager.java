
// File: src/models/Manager.java
package models;

public class Manager extends User {
    private String employeeId;
    private String department;

    public Manager(String userId, String username, String password, String fullName,
                   String email, String phone, String employeeId) {
        super(userId, username, password, fullName, email, phone, "MANAGER");
        this.employeeId = employeeId;
        this.department = "Management";
    }

    @Override
    public String getUserRole() {
        return "MANAGER";
    }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toFileString() {
        return super.toFileString() + "|" + employeeId + "|" + department;
    }
}