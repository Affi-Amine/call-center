package com.ccms.model.dao;

import com.ccms.model.entities.Schedule;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Schedule entity
 * Provides methods for managing agent schedules and shifts
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public interface ScheduleDAO {
    
    // Basic CRUD operations
    
    /**
     * Creates a new schedule entry
     * @param schedule Schedule object to create
     * @return Generated schedule ID
     * @throws SQLException if database operation fails
     */
    int create(Schedule schedule) throws SQLException;
    
    /**
     * Finds schedule by ID
     * @param scheduleId Schedule ID to search for
     * @return Optional containing schedule if found
     * @throws SQLException if database operation fails
     */
    Optional<Schedule> findById(int scheduleId) throws SQLException;
    
    /**
     * Retrieves all schedules
     * @return List of all schedules
     * @throws SQLException if database operation fails
     */
    List<Schedule> findAll() throws SQLException;
    
    /**
     * Updates an existing schedule
     * @param schedule Schedule object with updated data
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean update(Schedule schedule) throws SQLException;
    
    /**
     * Deletes a schedule by ID
     * @param scheduleId Schedule ID to delete
     * @return true if deletion was successful
     * @throws SQLException if database operation fails
     */
    boolean delete(int scheduleId) throws SQLException;
    
    // Custom query methods
    
    /**
     * Finds schedules by agent ID
     * @param agentId Agent ID to search for
     * @return List of schedules for the agent
     * @throws SQLException if database operation fails
     */
    List<Schedule> findByAgentId(int agentId) throws SQLException;
    
    /**
     * Finds schedules by status
     * @param status Schedule status to search for
     * @return List of schedules with the specified status
     * @throws SQLException if database operation fails
     */
    List<Schedule> findByStatus(Schedule.Status status) throws SQLException;
    
    /**
     * Finds schedules for a specific date
     * @param date Date to search for
     * @return List of schedules for the date
     * @throws SQLException if database operation fails
     */
    List<Schedule> findByDate(LocalDate date) throws SQLException;
    
    /**
     * Finds schedules within a date range
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return List of schedules within the date range
     * @throws SQLException if database operation fails
     */
    List<Schedule> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Finds schedules for an agent within a date range
     * @param agentId Agent ID to search for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return List of schedules for the agent within the date range
     * @throws SQLException if database operation fails
     */
    List<Schedule> findByAgentAndDateRange(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Finds active schedules (scheduled or in progress)
     * @return List of active schedules
     * @throws SQLException if database operation fails
     */
    List<Schedule> findActiveSchedules() throws SQLException;
    
    /**
     * Finds active schedules for a specific agent
     * @param agentId Agent ID to search for
     * @return List of active schedules for the agent
     * @throws SQLException if database operation fails
     */
    List<Schedule> findActiveSchedulesByAgent(int agentId) throws SQLException;
    
    /**
     * Finds current schedule for an agent (active at current time)
     * @param agentId Agent ID to search for
     * @return Optional containing current schedule if found
     * @throws SQLException if database operation fails
     */
    Optional<Schedule> findCurrentScheduleByAgent(int agentId) throws SQLException;
    
    /**
     * Finds upcoming schedules for an agent
     * @param agentId Agent ID to search for
     * @param hours Number of hours to look ahead
     * @return List of upcoming schedules
     * @throws SQLException if database operation fails
     */
    List<Schedule> findUpcomingSchedulesByAgent(int agentId, int hours) throws SQLException;
    
    /**
     * Finds conflicting schedules for an agent
     * @param agentId Agent ID to check
     * @param startTime Start time of the potential schedule
     * @param endTime End time of the potential schedule
     * @param excludeScheduleId Schedule ID to exclude from conflict check (for updates)
     * @return List of conflicting schedules
     * @throws SQLException if database operation fails
     */
    List<Schedule> findConflictingSchedules(int agentId, LocalDateTime startTime, LocalDateTime endTime, Integer excludeScheduleId) throws SQLException;
    
    /**
     * Updates schedule status
     * @param scheduleId Schedule ID to update
     * @param status New status
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updateStatus(int scheduleId, Schedule.Status status) throws SQLException;
    
    /**
     * Updates schedule notes
     * @param scheduleId Schedule ID to update
     * @param notes New notes
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updateNotes(int scheduleId, String notes) throws SQLException;
    
    // Statistics and counts
    
    /**
     * Gets total count of schedules
     * @return Total number of schedules
     * @throws SQLException if database operation fails
     */
    int getTotalCount() throws SQLException;
    
    /**
     * Gets count of schedules by agent
     * @param agentId Agent ID to count for
     * @return Number of schedules for the agent
     * @throws SQLException if database operation fails
     */
    int getCountByAgent(int agentId) throws SQLException;
    
    /**
     * Gets count of schedules by status
     * @param status Schedule status to count
     * @return Number of schedules with the status
     * @throws SQLException if database operation fails
     */
    int getCountByStatus(Schedule.Status status) throws SQLException;
    
    /**
     * Gets count of active schedules
     * @return Number of active schedules
     * @throws SQLException if database operation fails
     */
    int getActiveScheduleCount() throws SQLException;
    
    /**
     * Gets count of active schedules by agent
     * @param agentId Agent ID to count for
     * @return Number of active schedules for the agent
     * @throws SQLException if database operation fails
     */
    int getActiveScheduleCountByAgent(int agentId) throws SQLException;
    
    // Utility methods
    
    /**
     * Searches schedules by various criteria
     * @param searchTerm Search term to match against notes or other fields
     * @return List of matching schedules
     * @throws SQLException if database operation fails
     */
    List<Schedule> searchSchedules(String searchTerm) throws SQLException;
    
    /**
     * Finds schedules with pagination
     * @param offset Number of records to skip
     * @param limit Maximum number of records to return
     * @return List of schedules with pagination
     * @throws SQLException if database operation fails
     */
    List<Schedule> findWithPagination(int offset, int limit) throws SQLException;
    
    /**
     * Checks if an agent is available at a specific time
     * @param agentId Agent ID to check
     * @param dateTime Date and time to check
     * @return true if agent is available
     * @throws SQLException if database operation fails
     */
    boolean isAgentAvailable(int agentId, LocalDateTime dateTime) throws SQLException;
    
    /**
     * Gets total scheduled hours for an agent in a date range
     * @param agentId Agent ID to calculate for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Total scheduled hours
     * @throws SQLException if database operation fails
     */
    double getTotalScheduledHours(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Gets schedule statistics for a date range
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Schedule statistics
     * @throws SQLException if database operation fails
     */
    ScheduleStatistics getScheduleStatistics(LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Inner class for schedule statistics
     */
    class ScheduleStatistics {
        private final int totalSchedules;
        private final int scheduledCount;
        private final int inProgressCount;
        private final int completedCount;
        private final int cancelledCount;
        private final double totalHours;
        private final double averageHoursPerSchedule;
        
        public ScheduleStatistics(int totalSchedules, int scheduledCount, int inProgressCount, 
                                int completedCount, int cancelledCount, double totalHours, 
                                double averageHoursPerSchedule) {
            this.totalSchedules = totalSchedules;
            this.scheduledCount = scheduledCount;
            this.inProgressCount = inProgressCount;
            this.completedCount = completedCount;
            this.cancelledCount = cancelledCount;
            this.totalHours = totalHours;
            this.averageHoursPerSchedule = averageHoursPerSchedule;
        }
        
        // Getters
        public int getTotalSchedules() { return totalSchedules; }
        public int getScheduledCount() { return scheduledCount; }
        public int getInProgressCount() { return inProgressCount; }
        public int getCompletedCount() { return completedCount; }
        public int getCancelledCount() { return cancelledCount; }
        public double getTotalHours() { return totalHours; }
        public double getAverageHoursPerSchedule() { return averageHoursPerSchedule; }
    }
}