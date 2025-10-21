package com.ccms.model.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Agent entity representing call center agents
 * Maps to the 'agents' table in the database
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class Agent {
    
    // Agent status enumeration
    public enum Status {
        AVAILABLE, BUSY, BREAK, OFFLINE
    }
    
    private int agentId;
    private int userId;
    private String employeeId;
    private String department;
    private LocalDate hireDate;
    private Status status;
    private String extension;
    private LocalDateTime lastActivity;
    
    // Associated User object (for joins)
    private User user;
    
    // Default constructor
    public Agent() {
        this.status = Status.OFFLINE;
        this.lastActivity = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public Agent(int userId, String employeeId, String department, LocalDate hireDate) {
        this();
        this.userId = userId;
        this.employeeId = employeeId;
        this.department = department;
        this.hireDate = hireDate;
    }
    
    // Full constructor
    public Agent(int agentId, int userId, String employeeId, String department, 
                 LocalDate hireDate, Status status, String extension, LocalDateTime lastActivity) {
        this.agentId = agentId;
        this.userId = userId;
        this.employeeId = employeeId;
        this.department = department;
        this.hireDate = hireDate;
        this.status = status;
        this.extension = extension;
        this.lastActivity = lastActivity;
    }
    
    // Getters and Setters
    public int getAgentId() {
        return agentId;
    }
    
    public void setAgentId(int agentId) {
        this.agentId = agentId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public LocalDate getHireDate() {
        return hireDate;
    }
    
    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
        this.lastActivity = LocalDateTime.now();
    }
    
    public String getExtension() {
        return extension;
    }
    
    public void setExtension(String extension) {
        this.extension = extension;
    }
    
    public LocalDateTime getLastActivity() {
        return lastActivity;
    }
    
    public void setLastActivity(LocalDateTime lastActivity) {
        this.lastActivity = lastActivity;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    // Utility methods
    
    /**
     * Check if agent is currently available for calls
     * @return true if status is AVAILABLE
     */
    public boolean isAvailable() {
        return status == Status.AVAILABLE;
    }
    
    /**
     * Check if agent is currently busy
     * @return true if status is BUSY
     */
    public boolean isBusy() {
        return status == Status.BUSY;
    }
    
    /**
     * Check if agent is on break
     * @return true if status is BREAK
     */
    public boolean isOnBreak() {
        return status == Status.BREAK;
    }
    
    /**
     * Check if agent is offline
     * @return true if status is OFFLINE
     */
    public boolean isOffline() {
        return status == Status.OFFLINE;
    }
    
    /**
     * Get agent's full name from associated user
     * @return Full name or employee ID if user not loaded
     */
    public String getFullName() {
        if (user != null) {
            return user.getFullName();
        }
        return employeeId; // Fallback to employee ID
    }
    
    /**
     * Get agent's username from associated user
     * @return Username or employee ID if user not loaded
     */
    public String getUsername() {
        if (user != null) {
            return user.getUsername();
        }
        return employeeId; // Fallback to employee ID
    }
    
    /**
     * Get status display color for UI
     * @return Color code for status
     */
    public String getStatusColor() {
        switch (status) {
            case AVAILABLE:
                return "#28a745"; // Green
            case BUSY:
                return "#dc3545"; // Red
            case BREAK:
                return "#ffc107"; // Yellow
            case OFFLINE:
            default:
                return "#6c757d"; // Gray
        }
    }
    
    /**
     * Get status display text
     * @return Human-readable status
     */
    public String getStatusText() {
        switch (status) {
            case AVAILABLE:
                return "Available";
            case BUSY:
                return "Busy";
            case BREAK:
                return "On Break";
            case OFFLINE:
            default:
                return "Offline";
        }
    }
    
    /**
     * Calculate years of service
     * @return Years since hire date
     */
    public int getYearsOfService() {
        if (hireDate != null) {
            return LocalDate.now().getYear() - hireDate.getYear();
        }
        return 0;
    }
    
    /**
     * Update last activity timestamp
     */
    public void updateActivity() {
        this.lastActivity = LocalDateTime.now();
    }
    
    /**
     * Validate agent data
     * @return true if all required fields are valid
     */
    public boolean isValid() {
        return userId > 0 &&
               employeeId != null && !employeeId.trim().isEmpty() &&
               hireDate != null &&
               status != null;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Agent agent = (Agent) obj;
        return agentId == agent.agentId &&
               userId == agent.userId &&
               Objects.equals(employeeId, agent.employeeId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(agentId, userId, employeeId);
    }
    
    @Override
    public String toString() {
        return "Agent{" +
                "agentId=" + agentId +
                ", userId=" + userId +
                ", employeeId='" + employeeId + '\'' +
                ", department='" + department + '\'' +
                ", hireDate=" + hireDate +
                ", status=" + status +
                ", extension='" + extension + '\'' +
                ", lastActivity=" + lastActivity +
                '}';
    }
    
    /**
     * Create a summary string for display
     * @return Agent summary
     */
    public String getSummary() {
        return String.format("%s (%s) - %s - %s", 
                getFullName(), employeeId, department, getStatusText());
    }
}