package com.ccms.model.entities;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * PerformanceMetric entity representing agent performance data
 * Maps to the 'performance_metrics' table in the database
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class PerformanceMetric {
    
    private int metricId;
    private int agentId;
    private LocalDate date;
    private int totalCalls;
    private int completedCalls;
    private int totalTalkTime; // in seconds
    private BigDecimal averageCallDuration;
    private BigDecimal successRate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Associated objects (for joins)
    private Agent agent;
    
    // Default constructor
    public PerformanceMetric() {
        this.totalCalls = 0;
        this.completedCalls = 0;
        this.totalTalkTime = 0;
        this.averageCallDuration = BigDecimal.ZERO;
        this.successRate = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public PerformanceMetric(int agentId, LocalDate date) {
        this();
        this.agentId = agentId;
        this.date = date;
    }
    
    // Full constructor
    public PerformanceMetric(int metricId, int agentId, LocalDate date, int totalCalls,
                           int completedCalls, int totalTalkTime, BigDecimal averageCallDuration,
                           BigDecimal successRate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.metricId = metricId;
        this.agentId = agentId;
        this.date = date;
        this.totalCalls = totalCalls;
        this.completedCalls = completedCalls;
        this.totalTalkTime = totalTalkTime;
        this.averageCallDuration = averageCallDuration;
        this.successRate = successRate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters
    public int getMetricId() {
        return metricId;
    }
    
    public void setMetricId(int metricId) {
        this.metricId = metricId;
    }
    
    public int getAgentId() {
        return agentId;
    }
    
    public void setAgentId(int agentId) {
        this.agentId = agentId;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public int getTotalCalls() {
        return totalCalls;
    }
    
    public void setTotalCalls(int totalCalls) {
        this.totalCalls = totalCalls;
    }
    
    public int getCompletedCalls() {
        return completedCalls;
    }
    
    public void setCompletedCalls(int completedCalls) {
        this.completedCalls = completedCalls;
    }
    
    public int getTotalTalkTime() {
        return totalTalkTime;
    }
    
    public void setTotalTalkTime(int totalTalkTime) {
        this.totalTalkTime = totalTalkTime;
    }
    
    public BigDecimal getAverageCallDuration() {
        return averageCallDuration;
    }
    
    public void setAverageCallDuration(BigDecimal averageCallDuration) {
        this.averageCallDuration = averageCallDuration;
    }
    
    public BigDecimal getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(BigDecimal successRate) {
        this.successRate = successRate;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Agent getAgent() {
        return agent;
    }
    
    public void setAgent(Agent agent) {
        this.agent = agent;
    }
    
    // Utility methods
    
    /**
     * Calculate and update metrics based on call data
     * @param totalCalls Total number of calls
     * @param completedCalls Number of completed calls
     * @param totalTalkTime Total talk time in seconds
     */
    public void updateMetrics(int totalCalls, int completedCalls, int totalTalkTime) {
        this.totalCalls = totalCalls;
        this.completedCalls = completedCalls;
        this.totalTalkTime = totalTalkTime;
        
        // Calculate average call duration
        if (totalCalls > 0) {
            this.averageCallDuration = BigDecimal.valueOf(totalTalkTime)
                    .divide(BigDecimal.valueOf(totalCalls), 2, RoundingMode.HALF_UP);
        } else {
            this.averageCallDuration = BigDecimal.ZERO;
        }
        
        // Calculate success rate
        if (totalCalls > 0) {
            this.successRate = BigDecimal.valueOf(completedCalls)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalCalls), 2, RoundingMode.HALF_UP);
        } else {
            this.successRate = BigDecimal.ZERO;
        }
        
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Get number of failed calls
     * @return Total calls minus completed calls
     */
    public int getFailedCalls() {
        return totalCalls - completedCalls;
    }
    
    /**
     * Get failure rate as percentage
     * @return Failure rate (100 - success rate)
     */
    public BigDecimal getFailureRate() {
        return BigDecimal.valueOf(100).subtract(successRate);
    }
    
    /**
     * Get formatted total talk time as HH:MM:SS
     * @return Total talk time formatted
     */
    public String getFormattedTotalTalkTime() {
        int hours = totalTalkTime / 3600;
        int minutes = (totalTalkTime % 3600) / 60;
        int seconds = totalTalkTime % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
    
    /**
     * Get formatted average call duration as MM:SS
     * @return Average call duration formatted
     */
    public String getFormattedAverageCallDuration() {
        if (averageCallDuration == null || averageCallDuration.equals(BigDecimal.ZERO)) {
            return "00:00";
        }
        int totalSeconds = averageCallDuration.intValue();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
    
    /**
     * Get formatted success rate as percentage
     * @return Success rate formatted as XX.XX%
     */
    public String getFormattedSuccessRate() {
        if (successRate == null) {
            return "0.00%";
        }
        return successRate.setScale(2, RoundingMode.HALF_UP) + "%";
    }
    
    /**
     * Get formatted failure rate as percentage
     * @return Failure rate formatted as XX.XX%
     */
    public String getFormattedFailureRate() {
        return getFailureRate().setScale(2, RoundingMode.HALF_UP) + "%";
    }
    
    /**
     * Get formatted date
     * @return Date formatted as yyyy-MM-dd
     */
    public String getFormattedDate() {
        if (date != null) {
            return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return "";
    }
    
    /**
     * Check if metrics are for today
     * @return true if date is today
     */
    public boolean isToday() {
        return date != null && date.equals(LocalDate.now());
    }
    
    /**
     * Check if metrics are for yesterday
     * @return true if date is yesterday
     */
    public boolean isYesterday() {
        return date != null && date.equals(LocalDate.now().minusDays(1));
    }
    
    /**
     * Check if metrics are for this week
     * @return true if date is within current week
     */
    public boolean isThisWeek() {
        if (date == null) return false;
        LocalDate now = LocalDate.now();
        LocalDate startOfWeek = now.minusDays(now.getDayOfWeek().getValue() - 1);
        LocalDate endOfWeek = startOfWeek.plusDays(6);
        return !date.isBefore(startOfWeek) && !date.isAfter(endOfWeek);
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
     * Get performance grade based on success rate
     * @return Performance grade (A, B, C, D, F)
     */
    public String getPerformanceGrade() {
        if (successRate == null) return "N/A";
        
        double rate = successRate.doubleValue();
        if (rate >= 90) return "A";
        if (rate >= 80) return "B";
        if (rate >= 70) return "C";
        if (rate >= 60) return "D";
        return "F";
    }
    
    /**
     * Get performance color based on success rate
     * @return Color code for performance level
     */
    public String getPerformanceColor() {
        if (successRate == null) return "#6c757d"; // Gray
        
        double rate = successRate.doubleValue();
        if (rate >= 90) return "#28a745"; // Green
        if (rate >= 80) return "#20c997"; // Teal
        if (rate >= 70) return "#ffc107"; // Yellow
        if (rate >= 60) return "#fd7e14"; // Orange
        return "#dc3545"; // Red
    }
    
    /**
     * Check if performance is above average (>= 75% success rate)
     * @return true if performance is above average
     */
    public boolean isAboveAverage() {
        return successRate != null && successRate.compareTo(BigDecimal.valueOf(75)) >= 0;
    }
    
    /**
     * Update the updatedAt timestamp
     */
    public void touch() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Validate performance metric data
     * @return true if all required fields are valid
     */
    public boolean isValid() {
        return agentId > 0 &&
               date != null &&
               totalCalls >= 0 &&
               completedCalls >= 0 &&
               completedCalls <= totalCalls &&
               totalTalkTime >= 0;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PerformanceMetric that = (PerformanceMetric) obj;
        return metricId == that.metricId &&
               agentId == that.agentId &&
               Objects.equals(date, that.date);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(metricId, agentId, date);
    }
    
    @Override
    public String toString() {
        return "PerformanceMetric{" +
                "metricId=" + metricId +
                ", agentId=" + agentId +
                ", date=" + date +
                ", totalCalls=" + totalCalls +
                ", completedCalls=" + completedCalls +
                ", successRate=" + successRate +
                '}';
    }
    
    /**
     * Create a summary string for display
     * @return Performance metric summary
     */
    public String getSummary() {
        return String.format("%s - %s: %d calls, %s success rate, Grade: %s",
                getFormattedDate(),
                getAgentName(),
                totalCalls,
                getFormattedSuccessRate(),
                getPerformanceGrade());
    }
}