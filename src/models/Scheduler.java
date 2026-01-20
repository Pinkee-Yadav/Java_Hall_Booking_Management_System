// File: src/models/Scheduler.java
package models;

public class Scheduler extends User {
    private String employeeId;
    private String department;

    public Scheduler(String userId, String username, String password, String fullName,
                     String email, String phone, String employeeId) {
        super(userId, username, password, fullName, email, phone, "SCHEDULER");
        this.employeeId = employeeId;
        this.department = "Scheduling";
    }

    @Override
    public String getUserRole() {
        return "SCHEDULER";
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


