// File: src/models/Issue.java
package models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Issue implements Serializable {
    private static final long serialVersionUID = 1L;

    private String issueId;
    private String customerId;
    private String bookingId;
    private String hallId;
    private String description;
    private String status; // "OPEN", "IN_PROGRESS", "DONE", "CLOSED", "CANCELLED"
    private LocalDateTime reportedDate;
    private String assignedSchedulerId;
    private String managerResponse;

    public Issue(String issueId, String customerId, String bookingId,
                 String hallId, String description) {
        this.issueId = issueId;
        this.customerId = customerId;
        this.bookingId = bookingId;
        this.hallId = hallId;
        this.description = description;
        this.status = "OPEN";
        this.reportedDate = LocalDateTime.now();
    }

    // Getters and Setters
    public String getIssueId() { return issueId; }
    public String getCustomerId() { return customerId; }
    public String getBookingId() { return bookingId; }
    public String getHallId() { return hallId; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getReportedDate() { return reportedDate; }
    public String getAssignedSchedulerId() { return assignedSchedulerId; }
    public void setAssignedSchedulerId(String id) { this.assignedSchedulerId = id; }
    public String getManagerResponse() { return managerResponse; }
    public void setManagerResponse(String response) { this.managerResponse = response; }

    public String toFileString() {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        return issueId + "|" + customerId + "|" + bookingId + "|" + hallId + "|"
                + description + "|" + status + "|" + reportedDate.format(formatter) + "|"
                + (assignedSchedulerId != null ? assignedSchedulerId : "") + "|"
                + (managerResponse != null ? managerResponse : "");
    }

    public static Issue fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        Issue issue = new Issue(parts[0], parts[1], parts[2], parts[3], parts[4]);
        issue.setStatus(parts[5]);
        issue.reportedDate = LocalDateTime.parse(parts[6], formatter);
        if (!parts[7].isEmpty()) issue.setAssignedSchedulerId(parts[7]);
        if (!parts[8].isEmpty()) issue.setManagerResponse(parts[8]);
        return issue;
    }
}