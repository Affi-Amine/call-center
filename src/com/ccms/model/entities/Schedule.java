package com.ccms.model.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Schedule entity representing agent schedules and shifts
 * Maps to the 'schedules' table in the database
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class Schedule {
    
    // Schedule status enumeration
    public enum Status {
        SCHEDULED, COMPLETED, ABSENT, MODIFIED
    }
    
    private int scheduleId;
    private int agentId;
    private LocalDate shiftDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalTime breakStart;
    private LocalTime breakEnd;
    private Status status;
    private int createdBy;
    private LocalDateTime createdAt;
    
    // Associated objects (for joins)
    private Agent agent;
    private User creator;
    
    // Default constructor
    public Schedule() {
        this.status = Status.SCHEDULED;
        this.createdAt = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public Schedule(int agentId, LocalDate shiftDate, LocalTime startTime, 
                   LocalTime endTime, int createdBy) {
        this();
        this.agentId = agentId;
        this.shiftDate = shiftDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.createdBy = createdBy;
    }
    
    // Full constructor
    public Schedule(int scheduleId, int agentId, LocalDate shiftDate, 
                   LocalTime startTime, LocalTime endTime, LocalTime breakStart,
                   LocalTime breakEnd, Status status, int createdBy, LocalDateTime createdAt) {
        this.scheduleId = scheduleId;
        this.agentId = agentId;
        this.shiftDate = shiftDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.breakStart = breakStart;
        this.breakEnd = breakEnd;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public int getScheduleId() {
        return scheduleId;
    }
    
    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }
    
    public int getAgentId() {
        return agentId;
    }
    
    public void setAgentId(int agentId) {
        this.agentId = agentId;
    }
    
    public LocalDate getShiftDate() {
        return shiftDate;
    }
    
    public void setShiftDate(LocalDate shiftDate) {
        this.shiftDate = shiftDate;
    }
    
    public LocalTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
    
    public LocalTime getBreakStart() {
        return breakStart;
    }
    
    public void setBreakStart(LocalTime breakStart) {
        this.breakStart = breakStart;
    }
    
    public LocalTime getBreakEnd() {
        return breakEnd;
    }
    
    public void setBreakEnd(LocalTime breakEnd) {
        this.breakEnd = breakEnd;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public int getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public Agent getAgent() {
        return agent;
    }
    
    public void setAgent(Agent agent) {
        this.agent = agent;
    }
    
    public User getCreator() {
        return creator;
    }
    
    public void setCreator(User creator) {
        this.creator = creator;
    }
    
    // Utility methods
    
    /**
     * Calculate total shift duration in minutes
     * @return Shift duration in minutes
     */
    public int getShiftDurationMinutes() {
        if (startTime != null && endTime != null) {
            return (int) java.time.Duration.between(startTime, endTime).toMinutes();
        }
        return 0;
    }
    
    /**
     * Calculate break duration in minutes
     * @return Break duration in minutes, 0 if no break scheduled
     */
    public int getBreakDurationMinutes() {
        if (breakStart != null && breakEnd != null) {
            return (int) java.time.Duration.between(breakStart, breakEnd).toMinutes();
        }
        return 0;
    }
    
    /**
     * Calculate effective work time (shift duration minus break)
     * @return Work time in minutes
     */
    public int getWorkTimeMinutes() {
        return getShiftDurationMinutes() - getBreakDurationMinutes();
    }
    
    /**
     * Check if schedule is for today
     * @return true if shift date is today
     */
    public boolean isToday() {
        return shiftDate != null && shiftDate.equals(LocalDate.now());
    }
    
    /**
     * Check if schedule is in the past
     * @return true if shift date is before today
     */
    public boolean isPast() {
        return shiftDate != null && shiftDate.isBefore(LocalDate.now());
    }
    
    /**
     * Check if schedule is in the future
     * @return true if shift date is after today
     */
    public boolean isFuture() {
        return shiftDate != null && shiftDate.isAfter(LocalDate.now());
    }
    
    /**
     * Check if currently within shift time
     * @return true if current time is within shift hours
     */
    public boolean isCurrentlyActive() {
        if (!isToday() || startTime == null || endTime == null) {
            return false;
        }
        LocalTime now = LocalTime.now();
        return !now.isBefore(startTime) && !now.isAfter(endTime);
    }
    
    /**
     * Check if currently within break time
     * @return true if current time is within break hours
     */
    public boolean isCurrentlyOnBreak() {
        if (!isToday() || breakStart == null || breakEnd == null) {
            return false;
        }
        LocalTime now = LocalTime.now();
        return !now.isBefore(breakStart) && !now.isAfter(breakEnd);
    }
    
    /**
     * Get formatted shift date
     * @return Date formatted as yyyy-MM-dd
     */
    public String getFormattedDate() {
        if (shiftDate != null) {
            return shiftDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return "";
    }
    
    /**
     * Get formatted start time
     * @return Start time formatted as HH:mm
     */
    public String getFormattedStartTime() {
        if (startTime != null) {
            return startTime.format(DateTimeFormatter.ofPattern("HH:mm"));
        }
        return "";
    }
    
    /**
     * Get formatted end time
     * @return End time formatted as HH:mm
     */
    public String getFormattedEndTime() {
        if (endTime != null) {
            return endTime.format(DateTimeFormatter.ofPattern("HH:mm"));
        }
        return "";
    }
    
    /**
     * Get formatted break time range
     * @return Break time formatted as HH:mm - HH:mm or "No break" if not set
     */
    public String getFormattedBreakTime() {
        if (breakStart != null && breakEnd != null) {
            return String.format("%s - %s", 
                    breakStart.format(DateTimeFormatter.ofPattern("HH:mm")),
                    breakEnd.format(DateTimeFormatter.ofPattern("HH:mm")));
        }
        return "No break";
    }
    
    /**
     * Get shift time range
     * @return Shift time formatted as HH:mm - HH:mm
     */
    public String getShiftTimeRange() {
        return String.format("%s - %s", getFormattedStartTime(), getFormattedEndTime());
    }
    
    /**
     * Get status display text
     * @return Human-readable status
     */
    public String getStatusText() {
        switch (status) {
            case SCHEDULED:
                return "Scheduled";
            case COMPLETED:
                return "Completed";
            case ABSENT:
                return "Absent";
            case MODIFIED:
                return "Modified";
            default:
                return "Unknown";
        }
    }
    
    /**
     * Get status color for UI display
     * @return Color code based on status
     */
    public String getStatusColor() {
        switch (status) {
            case SCHEDULED:
                return "#17a2b8"; // Blue
            case COMPLETED:
                return "#28a745"; // Green
            case ABSENT:
                return "#dc3545"; // Red
            case MODIFIED:
                return "#ffc107"; // Yellow
            default:
                return "#6c757d"; // Gray
        }
    }
    
    /**
     * Get agent name from associated agent object
     * @return Agent name or agent ID if agent not loaded
     */
    public String getAgentName() {
        if (agent != null) {
            return agent.getFullName();
        }
        return "Agent " + agentId;
    }
    
    /**
     * Get creator name from associated user object
     * @return Creator name or user ID if creator not loaded
     */
    public String getCreatorName() {
        if (creator != null) {
            return creator.getFullName();
        }
        return "User " + createdBy;
    }
    
    /**
     * Validate schedule data
     * @return true if all required fields are valid
     */
    public boolean isValid() {
        return agentId > 0 &&
               shiftDate != null &&
               startTime != null &&
               endTime != null &&
               startTime.isBefore(endTime) &&
               createdBy > 0 &&
               status != null;
    }
    
    /**
     * Validate break times if set
     * @return true if break times are valid or not set
     */
    public boolean isBreakTimeValid() {
        if (breakStart == null || breakEnd == null) {
            return true; // No break is valid
        }
        return breakStart.isBefore(breakEnd) &&
               !breakStart.isBefore(startTime) &&
               !breakEnd.isAfter(endTime);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Schedule schedule = (Schedule) obj;
        return scheduleId == schedule.scheduleId &&
               agentId == schedule.agentId &&
               Objects.equals(shiftDate, schedule.shiftDate);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(scheduleId, agentId, shiftDate);
    }
    
    @Override
    public String toString() {
        return "Schedule{" +
                "scheduleId=" + scheduleId +
                ", agentId=" + agentId +
                ", shiftDate=" + shiftDate +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", status=" + status +
                '}';
    }
    
    /**
     * Create a summary string for display
     * @return Schedule summary
     */
    public String getSummary() {
        return String.format("%s - %s (%s) - %s",
                getFormattedDate(),
                getAgentName(),
                getShiftTimeRange(),
                getStatusText());
    }
}