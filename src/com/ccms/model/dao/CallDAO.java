package com.ccms.model.dao;

import com.ccms.model.entities.Call;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Call entity
 * Defines CRUD operations and custom queries for calls
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public interface CallDAO {
    
    /**
     * Create a new call in the database
     * @param call Call object to create
     * @return Generated call ID
     * @throws SQLException if database operation fails
     */
    int create(Call call) throws SQLException;
    
    /**
     * Find call by ID
     * @param callId Call ID to search for
     * @return Optional containing call if found, empty otherwise
     * @throws SQLException if database operation fails
     */
    Optional<Call> findById(int callId) throws SQLException;
    
    /**
     * Get all calls
     * @return List of all calls
     * @throws SQLException if database operation fails
     */
    List<Call> findAll() throws SQLException;
    
    /**
     * Get calls by agent ID
     * @param agentId Agent ID to filter by
     * @return List of calls handled by specified agent
     * @throws SQLException if database operation fails
     */
    List<Call> findByAgentId(int agentId) throws SQLException;
    
    /**
     * Get calls by customer phone number
     * @param customerPhone Customer phone number
     * @return List of calls from specified customer
     * @throws SQLException if database operation fails
     */
    List<Call> findByCustomerPhone(String customerPhone) throws SQLException;
    
    /**
     * Get calls by type
     * @param callType Call type to filter by
     * @return List of calls of specified type
     * @throws SQLException if database operation fails
     */
    List<Call> findByType(Call.CallType callType) throws SQLException;
    
    /**
     * Get calls by result
     * @param callResult Call result to filter by
     * @return List of calls with specified result
     * @throws SQLException if database operation fails
     */
    List<Call> findByResult(Call.CallResult callResult) throws SQLException;
    
    /**
     * Get active calls (calls without end time)
     * @return List of active calls
     * @throws SQLException if database operation fails
     */
    List<Call> findActiveCalls() throws SQLException;
    
    /**
     * Get active calls by agent ID
     * @param agentId Agent ID
     * @return List of active calls for specified agent
     * @throws SQLException if database operation fails
     */
    List<Call> findActiveCallsByAgent(int agentId) throws SQLException;
    
    /**
     * Get completed calls
     * @return List of completed calls
     * @throws SQLException if database operation fails
     */
    List<Call> findCompletedCalls() throws SQLException;
    
    /**
     * Get calls within a date range
     * @param startDate Start date
     * @param endDate End date
     * @return List of calls within the date range
     * @throws SQLException if database operation fails
     */
    List<Call> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException;
    
    /**
     * Get calls by agent within a date range
     * @param agentId Agent ID
     * @param startDate Start date
     * @param endDate End date
     * @return List of calls by agent within the date range
     * @throws SQLException if database operation fails
     */
    List<Call> findByAgentAndDateRange(int agentId, LocalDateTime startDate, LocalDateTime endDate) throws SQLException;
    
    /**
     * Update existing call
     * @param call Call object with updated data
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean update(Call call) throws SQLException;
    
    /**
     * End a call by setting end time and result
     * @param callId Call ID
     * @param endTime End time
     * @param result Call result
     * @param notes Additional notes
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean endCall(int callId, LocalDateTime endTime, Call.CallResult result, String notes) throws SQLException;
    
    /**
     * Update call notes
     * @param callId Call ID
     * @param notes New notes
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updateNotes(int callId, String notes) throws SQLException;
    
    /**
     * Delete call by ID
     * @param callId Call ID to delete
     * @return true if deletion was successful
     * @throws SQLException if database operation fails
     */
    boolean delete(int callId) throws SQLException;
    
    /**
     * Get total count of calls
     * @return Total number of calls
     * @throws SQLException if database operation fails
     */
    int getTotalCount() throws SQLException;
    
    /**
     * Get count of calls by agent
     * @param agentId Agent ID
     * @return Number of calls handled by agent
     * @throws SQLException if database operation fails
     */
    int getCountByAgent(int agentId) throws SQLException;
    
    /**
     * Get count of calls by type
     * @param callType Call type
     * @return Number of calls of specified type
     * @throws SQLException if database operation fails
     */
    int getCountByType(Call.CallType callType) throws SQLException;
    
    /**
     * Get count of calls by result
     * @param callResult Call result
     * @return Number of calls with specified result
     * @throws SQLException if database operation fails
     */
    int getCountByResult(Call.CallResult callResult) throws SQLException;
    
    /**
     * Get count of active calls
     * @return Number of active calls
     * @throws SQLException if database operation fails
     */
    int getActiveCallCount() throws SQLException;
    
    /**
     * Get count of active calls by agent
     * @param agentId Agent ID
     * @return Number of active calls for agent
     * @throws SQLException if database operation fails
     */
    int getActiveCallCountByAgent(int agentId) throws SQLException;
    
    /**
     * Search calls by customer phone or notes
     * @param searchTerm Search term
     * @return List of matching calls
     * @throws SQLException if database operation fails
     */
    List<Call> searchCalls(String searchTerm) throws SQLException;
    
    /**
     * Get calls with pagination
     * @param offset Starting offset
     * @param limit Maximum number of records
     * @return List of calls within the specified range
     * @throws SQLException if database operation fails
     */
    List<Call> findWithPagination(int offset, int limit) throws SQLException;
    
    /**
     * Get recent calls (within specified hours)
     * @param hours Number of hours to look back
     * @return List of recent calls
     * @throws SQLException if database operation fails
     */
    List<Call> findRecentCalls(int hours) throws SQLException;
    
    /**
     * Get calls by duration range
     * @param minDurationSeconds Minimum duration in seconds
     * @param maxDurationSeconds Maximum duration in seconds
     * @return List of calls within duration range
     * @throws SQLException if database operation fails
     */
    List<Call> findByDurationRange(int minDurationSeconds, int maxDurationSeconds) throws SQLException;
    
    /**
     * Get average call duration by agent
     * @param agentId Agent ID
     * @return Average call duration in seconds
     * @throws SQLException if database operation fails
     */
    double getAverageCallDurationByAgent(int agentId) throws SQLException;
    
    /**
     * Get average call duration overall
     * @return Average call duration in seconds
     * @throws SQLException if database operation fails
     */
    double getAverageCallDuration() throws SQLException;
    
    /**
     * Get call statistics for a date range
     * @param startDate Start date
     * @param endDate End date
     * @return Call statistics
     * @throws SQLException if database operation fails
     */
    CallStatistics getCallStatistics(LocalDateTime startDate, LocalDateTime endDate) throws SQLException;
    
    /**
     * Get call statistics by agent for a date range
     * @param agentId Agent ID
     * @param startDate Start date
     * @param endDate End date
     * @return Agent call statistics
     * @throws SQLException if database operation fails
     */
    AgentCallStatistics getAgentCallStatistics(int agentId, LocalDateTime startDate, LocalDateTime endDate) throws SQLException;
    
    /**
     * Get hourly call distribution for a date
     * @param date Date to analyze
     * @return List of hourly call counts
     * @throws SQLException if database operation fails
     */
    List<HourlyCallCount> getHourlyCallDistribution(LocalDateTime date) throws SQLException;
    
    /**
     * Inner class for call statistics
     */
    class CallStatistics {
        private int totalCalls;
        private int completedCalls;
        private int activeCalls;
        private double averageDuration;
        private int successfulCalls;
        private int failedCalls;
        private int abandonedCalls;
        
        public CallStatistics(int totalCalls, int completedCalls, int activeCalls, 
                            double averageDuration, int successfulCalls, int failedCalls, int abandonedCalls) {
            this.totalCalls = totalCalls;
            this.completedCalls = completedCalls;
            this.activeCalls = activeCalls;
            this.averageDuration = averageDuration;
            this.successfulCalls = successfulCalls;
            this.failedCalls = failedCalls;
            this.abandonedCalls = abandonedCalls;
        }
        
        // Getters
        public int getTotalCalls() { return totalCalls; }
        public int getCompletedCalls() { return completedCalls; }
        public int getActiveCalls() { return activeCalls; }
        public double getAverageDuration() { return averageDuration; }
        public int getSuccessfulCalls() { return successfulCalls; }
        public int getFailedCalls() { return failedCalls; }
        public int getAbandonedCalls() { return abandonedCalls; }
        
        // Setters
        public void setTotalCalls(int totalCalls) { this.totalCalls = totalCalls; }
        public void setCompletedCalls(int completedCalls) { this.completedCalls = completedCalls; }
        public void setActiveCalls(int activeCalls) { this.activeCalls = activeCalls; }
        public void setAverageDuration(double averageDuration) { this.averageDuration = averageDuration; }
        public void setSuccessfulCalls(int successfulCalls) { this.successfulCalls = successfulCalls; }
        public void setFailedCalls(int failedCalls) { this.failedCalls = failedCalls; }
        public void setAbandonedCalls(int abandonedCalls) { this.abandonedCalls = abandonedCalls; }
    }
    
    /**
     * Inner class for agent call statistics
     */
    class AgentCallStatistics extends CallStatistics {
        private int agentId;
        private String agentName;
        
        public AgentCallStatistics(int agentId, String agentName, int totalCalls, int completedCalls, 
                                 int activeCalls, double averageDuration, int successfulCalls, 
                                 int failedCalls, int abandonedCalls) {
            super(totalCalls, completedCalls, activeCalls, averageDuration, successfulCalls, failedCalls, abandonedCalls);
            this.agentId = agentId;
            this.agentName = agentName;
        }
        
        // Getters
        public int getAgentId() { return agentId; }
        public String getAgentName() { return agentName; }
        
        // Setters
        public void setAgentId(int agentId) { this.agentId = agentId; }
        public void setAgentName(String agentName) { this.agentName = agentName; }
    }
    
    /**
     * Inner class for hourly call count
     */
    class HourlyCallCount {
        private int hour;
        private int callCount;
        
        public HourlyCallCount(int hour, int callCount) {
            this.hour = hour;
            this.callCount = callCount;
        }
        
        // Getters
        public int getHour() { return hour; }
        public int getCallCount() { return callCount; }
        
        // Setters
        public void setHour(int hour) { this.hour = hour; }
        public void setCallCount(int callCount) { this.callCount = callCount; }
        
        @Override
        public String toString() {
            return String.format("HourlyCallCount{hour=%d, callCount=%d}", hour, callCount);
        }
    }
}