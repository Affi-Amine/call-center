package com.ccms.model.entities;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Call entity representing call records
 * Maps to the 'calls' table in the database
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class Call {
    
    // Call type enumeration
    public enum CallType {
        INBOUND, OUTBOUND
    }
    
    // Call result enumeration
    public enum CallResult {
        COMPLETED, NO_ANSWER, BUSY, DROPPED, TRANSFERRED
    }
    
    private int callId;
    private int agentId;
    private String customerPhone;
    private String customerName;
    private CallType callType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int duration; // in seconds
    private CallResult callResult;
    private String notes;
    private LocalDateTime createdAt;
    
    // Associated objects (for joins)
    private Agent agent;
    
    // Default constructor
    public Call() {
        this.createdAt = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public Call(int agentId, String customerPhone, CallType callType, 
                LocalDateTime startTime, CallResult callResult) {
        this();
        this.agentId = agentId;
        this.customerPhone = customerPhone;
        this.callType = callType;
        this.startTime = startTime;
        this.callResult = callResult;
    }
    
    // Full constructor
    public Call(int callId, int agentId, String customerPhone, String customerName,
                CallType callType, LocalDateTime startTime, LocalDateTime endTime,
                int duration, CallResult callResult, String notes, LocalDateTime createdAt) {
        this.callId = callId;
        this.agentId = agentId;
        this.customerPhone = customerPhone;
        this.customerName = customerName;
        this.callType = callType;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.callResult = callResult;
        this.notes = notes;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public int getCallId() {
        return callId;
    }
    
    public void setCallId(int callId) {
        this.callId = callId;
    }
    
    public int getAgentId() {
        return agentId;
    }
    
    public void setAgentId(int agentId) {
        this.agentId = agentId;
    }
    
    public String getCustomerPhone() {
        return customerPhone;
    }
    
    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public CallType getCallType() {
        return callType;
    }
    
    public void setCallType(CallType callType) {
        this.callType = callType;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
        // Automatically calculate duration when end time is set
        if (this.startTime != null && endTime != null) {
            this.duration = calculateDuration();
        }
    }
    
    public int getDuration() {
        return duration;
    }
    
    public void setDuration(int duration) {
        this.duration = duration;
    }
    
    public CallResult getCallResult() {
        return callResult;
    }
    
    public void setCallResult(CallResult callResult) {
        this.callResult = callResult;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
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
    
    // Utility methods
    
    /**
     * Calculate call duration in seconds
     * @return Duration in seconds, 0 if start or end time is null
     */
    private int calculateDuration() {
        if (startTime != null && endTime != null) {
            return (int) java.time.Duration.between(startTime, endTime).getSeconds();
        }
        return 0;
    }
    
    /**
     * End the call and calculate duration
     */
    public void endCall() {
        this.endTime = LocalDateTime.now();
        this.duration = calculateDuration();
    }
    
    /**
     * Check if call is currently active (no end time)
     * @return true if call is active
     */
    public boolean isActive() {
        return endTime == null;
    }
    
    /**
     * Check if call was completed successfully
     * @return true if call result is COMPLETED
     */
    public boolean isCompleted() {
        return callResult == CallResult.COMPLETED;
    }
    
    /**
     * Get formatted duration as MM:SS
     * @return Duration formatted as minutes:seconds
     */
    public String getFormattedDuration() {
        if (duration <= 0) {
            return "00:00";
        }
        int minutes = duration / 60;
        int seconds = duration % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
    
    /**
     * Get formatted start time
     * @return Start time formatted as yyyy-MM-dd HH:mm:ss
     */
    public String getFormattedStartTime() {
        if (startTime != null) {
            return startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        return "";
    }
    
    /**
     * Get formatted end time
     * @return End time formatted as yyyy-MM-dd HH:mm:ss
     */
    public String getFormattedEndTime() {
        if (endTime != null) {
            return endTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        return "Active";
    }
    
    /**
     * Get call type display text
     * @return Human-readable call type
     */
    public String getCallTypeText() {
        switch (callType) {
            case INBOUND:
                return "Inbound";
            case OUTBOUND:
                return "Outbound";
            default:
                return "Unknown";
        }
    }
    
    /**
     * Get call result display text
     * @return Human-readable call result
     */
    public String getCallResultText() {
        switch (callResult) {
            case COMPLETED:
                return "Completed";
            case NO_ANSWER:
                return "No Answer";
            case BUSY:
                return "Busy";
            case DROPPED:
                return "Dropped";
            case TRANSFERRED:
                return "Transferred";
            default:
                return "Unknown";
        }
    }
    
    /**
     * Get customer display name (name or phone if name is empty)
     * @return Customer name or phone number
     */
    public String getCustomerDisplay() {
        if (customerName != null && !customerName.trim().isEmpty()) {
            return customerName;
        }
        return customerPhone;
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
     * Get call result color for UI display
     * @return Color code based on call result
     */
    public String getResultColor() {
        switch (callResult) {
            case COMPLETED:
                return "#28a745"; // Green
            case TRANSFERRED:
                return "#17a2b8"; // Blue
            case NO_ANSWER:
            case BUSY:
                return "#ffc107"; // Yellow
            case DROPPED:
                return "#dc3545"; // Red
            default:
                return "#6c757d"; // Gray
        }
    }
    
    /**
     * Validate call data
     * @return true if all required fields are valid
     */
    public boolean isValid() {
        return agentId > 0 &&
               customerPhone != null && !customerPhone.trim().isEmpty() &&
               callType != null &&
               startTime != null &&
               callResult != null;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Call call = (Call) obj;
        return callId == call.callId &&
               agentId == call.agentId &&
               Objects.equals(customerPhone, call.customerPhone) &&
               Objects.equals(startTime, call.startTime);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(callId, agentId, customerPhone, startTime);
    }
    
    @Override
    public String toString() {
        return "Call{" +
                "callId=" + callId +
                ", agentId=" + agentId +
                ", customerPhone='" + customerPhone + '\'' +
                ", customerName='" + customerName + '\'' +
                ", callType=" + callType +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", duration=" + duration +
                ", callResult=" + callResult +
                '}';
    }
    
    /**
     * Create a summary string for display
     * @return Call summary
     */
    public String getSummary() {
        return String.format("%s - %s (%s) - %s - %s",
                getFormattedStartTime(),
                getCustomerDisplay(),
                customerPhone,
                getCallTypeText(),
                getCallResultText());
    }
}