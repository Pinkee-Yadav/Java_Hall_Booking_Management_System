// File: src/models/HallSchedule.java
package models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * HallSchedule - Manages availability and maintenance schedules
 */
public class HallSchedule implements Serializable {
    private static final long serialVersionUID = 1L;

    private String scheduleId;
    private String hallId;
    private String scheduleType; // "AVAILABILITY" or "MAINTENANCE"
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String remarks;
    private String createdBy; // Scheduler ID

    public HallSchedule(String scheduleId, String hallId, String scheduleType,
                        LocalDateTime startDateTime, LocalDateTime endDateTime,
                        String remarks, String createdBy) {
        this.scheduleId = scheduleId;
        this.hallId = hallId;
        this.scheduleType = scheduleType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.remarks = remarks;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public String getScheduleId() { return scheduleId; }
    public String getHallId() { return hallId; }
    public String getScheduleType() { return scheduleType; }
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public LocalDateTime getEndDateTime() { return endDateTime; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getCreatedBy() { return createdBy; }

    public String toFileString() {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        return scheduleId + "|" + hallId + "|" + scheduleType + "|"
                + startDateTime.format(formatter) + "|" + endDateTime.format(formatter) + "|"
                + (remarks != null ? remarks : "") + "|" + createdBy;
    }

    public static HallSchedule fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        return new HallSchedule(parts[0], parts[1], parts[2],
                LocalDateTime.parse(parts[3], formatter),
                LocalDateTime.parse(parts[4], formatter),
                parts[5], parts[6]);
    }

    // Check if this schedule conflicts with another time period
    public boolean conflictsWith(LocalDateTime start, LocalDateTime end) {
        return !(end.isBefore(this.startDateTime) || start.isAfter(this.endDateTime));
    }
}