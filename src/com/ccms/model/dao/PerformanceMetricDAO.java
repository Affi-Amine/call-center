package com.ccms.model.dao;

import com.ccms.model.entities.PerformanceMetric;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for PerformanceMetric entity
 * Provides methods for managing agent performance metrics and analytics
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public interface PerformanceMetricDAO {
    
    // Basic CRUD operations
    
    /**
     * Creates a new performance metric entry
     * @param metric PerformanceMetric object to create
     * @return Generated metric ID
     * @throws SQLException if database operation fails
     */
    int create(PerformanceMetric metric) throws SQLException;
    
    /**
     * Finds performance metric by ID
     * @param metricId Metric ID to search for
     * @return Optional containing metric if found
     * @throws SQLException if database operation fails
     */
    Optional<PerformanceMetric> findById(int metricId) throws SQLException;
    
    /**
     * Retrieves all performance metrics
     * @return List of all performance metrics
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findAll() throws SQLException;
    
    /**
     * Updates an existing performance metric
     * @param metric PerformanceMetric object with updated data
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean update(PerformanceMetric metric) throws SQLException;
    
    /**
     * Deletes a performance metric by ID
     * @param metricId Metric ID to delete
     * @return true if deletion was successful
     * @throws SQLException if database operation fails
     */
    boolean delete(int metricId) throws SQLException;
    
    // Custom query methods
    
    /**
     * Finds performance metrics by agent ID
     * @param agentId Agent ID to search for
     * @return List of performance metrics for the agent
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findByAgentId(int agentId) throws SQLException;
    
    /**
     * Finds performance metrics for a specific date
     * @param date Date to search for
     * @return List of performance metrics for the date
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findByDate(LocalDate date) throws SQLException;
    
    /**
     * Finds performance metrics within a date range
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return List of performance metrics within the date range
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Finds performance metrics for an agent within a date range
     * @param agentId Agent ID to search for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return List of performance metrics for the agent within the date range
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findByAgentAndDateRange(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Finds the latest performance metric for an agent
     * @param agentId Agent ID to search for
     * @return Optional containing the latest metric if found
     * @throws SQLException if database operation fails
     */
    Optional<PerformanceMetric> findLatestByAgent(int agentId) throws SQLException;
    
    /**
     * Finds performance metrics above a certain score threshold
     * @param minScore Minimum performance score
     * @return List of performance metrics above the threshold
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findByMinScore(double minScore) throws SQLException;
    
    /**
     * Finds performance metrics below a certain score threshold
     * @param maxScore Maximum performance score
     * @return List of performance metrics below the threshold
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findByMaxScore(double maxScore) throws SQLException;
    
    /**
     * Finds performance metrics within a score range
     * @param minScore Minimum performance score
     * @param maxScore Maximum performance score
     * @return List of performance metrics within the score range
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findByScoreRange(double minScore, double maxScore) throws SQLException;
    
    /**
     * Finds top performing agents for a date range
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @param limit Number of top performers to return
     * @return List of top performing agents' metrics
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findTopPerformers(LocalDate startDate, LocalDate endDate, int limit) throws SQLException;
    
    /**
     * Finds bottom performing agents for a date range
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @param limit Number of bottom performers to return
     * @return List of bottom performing agents' metrics
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findBottomPerformers(LocalDate startDate, LocalDate endDate, int limit) throws SQLException;
    
    // Aggregation and statistics methods
    
    /**
     * Calculates average performance score for an agent
     * @param agentId Agent ID to calculate for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Average performance score
     * @throws SQLException if database operation fails
     */
    double getAverageScoreByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Calculates average performance score for all agents
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Average performance score
     * @throws SQLException if database operation fails
     */
    double getAverageScore(LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Calculates customer satisfaction average for all agents
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Average customer satisfaction score
     * @throws SQLException if database operation fails
     */
    double getAverageCustomerSatisfaction(LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Gets the highest performance score for an agent
     * @param agentId Agent ID to search for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Highest performance score
     * @throws SQLException if database operation fails
     */
    double getMaxScoreByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Gets the lowest performance score for an agent
     * @param agentId Agent ID to search for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Lowest performance score
     * @throws SQLException if database operation fails
     */
    double getMinScoreByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Calculates total calls handled by an agent
     * @param agentId Agent ID to calculate for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Total calls handled
     * @throws SQLException if database operation fails
     */
    int getTotalCallsByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Calculates average call duration for an agent
     * @param agentId Agent ID to calculate for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Average call duration in seconds
     * @throws SQLException if database operation fails
     */
    double getAverageCallDurationByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Calculates customer satisfaction average for an agent
     * @param agentId Agent ID to calculate for
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Average customer satisfaction score
     * @throws SQLException if database operation fails
     */
    double getAverageCustomerSatisfactionByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException;
    
    // Count methods
    
    /**
     * Gets total count of performance metrics
     * @return Total number of performance metrics
     * @throws SQLException if database operation fails
     */
    int getTotalCount() throws SQLException;
    
    /**
     * Gets count of performance metrics by agent
     * @param agentId Agent ID to count for
     * @return Number of performance metrics for the agent
     * @throws SQLException if database operation fails
     */
    int getCountByAgent(int agentId) throws SQLException;
    
    /**
     * Gets count of performance metrics for a date range
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return Number of performance metrics in the date range
     * @throws SQLException if database operation fails
     */
    int getCountByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException;
    
    // Utility methods
    
    /**
     * Searches performance metrics by notes or other criteria
     * @param searchTerm Search term to match
     * @return List of matching performance metrics
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> searchMetrics(String searchTerm) throws SQLException;
    
    /**
     * Finds performance metrics with pagination
     * @param offset Number of records to skip
     * @param limit Maximum number of records to return
     * @return List of performance metrics with pagination
     * @throws SQLException if database operation fails
     */
    List<PerformanceMetric> findWithPagination(int offset, int limit) throws SQLException;
    
    /**
     * Checks if a performance metric exists for an agent on a specific date
     * @param agentId Agent ID to check
     * @param date Date to check
     * @return true if metric exists
     * @throws SQLException if database operation fails
     */
    boolean existsByAgentAndDate(int agentId, LocalDate date) throws SQLException;
    
    /**
     * Updates performance score for a specific metric
     * @param metricId Metric ID to update
     * @param performanceScore New performance score
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updatePerformanceScore(int metricId, double performanceScore) throws SQLException;
    
    /**
     * Updates customer satisfaction for a specific metric
     * @param metricId Metric ID to update
     * @param customerSatisfaction New customer satisfaction score
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updateCustomerSatisfaction(int metricId, double customerSatisfaction) throws SQLException;
    
    /**
     * Gets performance trend for an agent (comparing current period with previous)
     * @param agentId Agent ID to analyze
     * @param currentStartDate Start date of current period
     * @param currentEndDate End date of current period
     * @param previousStartDate Start date of previous period
     * @param previousEndDate End date of previous period
     * @return Performance trend analysis
     * @throws SQLException if database operation fails
     */
    PerformanceTrend getPerformanceTrend(int agentId, LocalDate currentStartDate, LocalDate currentEndDate,
                                       LocalDate previousStartDate, LocalDate previousEndDate) throws SQLException;
    
    /**
     * Gets department performance summary
     * @param startDate Start date of the range
     * @param endDate End date of the range
     * @return List of department performance summaries
     * @throws SQLException if database operation fails
     */
    List<DepartmentPerformance> getDepartmentPerformance(LocalDate startDate, LocalDate endDate) throws SQLException;
    
    /**
     * Inner class for performance trend analysis
     */
    class PerformanceTrend {
        private final int agentId;
        private final double currentAvgScore;
        private final double previousAvgScore;
        private final double scoreChange;
        private final double percentageChange;
        private final int currentTotalCalls;
        private final int previousTotalCalls;
        private final int callsChange;
        private final String trend; // "IMPROVING", "DECLINING", "STABLE"
        
        public PerformanceTrend(int agentId, double currentAvgScore, double previousAvgScore,
                              double scoreChange, double percentageChange, int currentTotalCalls,
                              int previousTotalCalls, int callsChange, String trend) {
            this.agentId = agentId;
            this.currentAvgScore = currentAvgScore;
            this.previousAvgScore = previousAvgScore;
            this.scoreChange = scoreChange;
            this.percentageChange = percentageChange;
            this.currentTotalCalls = currentTotalCalls;
            this.previousTotalCalls = previousTotalCalls;
            this.callsChange = callsChange;
            this.trend = trend;
        }
        
        // Getters
        public int getAgentId() { return agentId; }
        public double getCurrentAvgScore() { return currentAvgScore; }
        public double getPreviousAvgScore() { return previousAvgScore; }
        public double getScoreChange() { return scoreChange; }
        public double getPercentageChange() { return percentageChange; }
        public int getCurrentTotalCalls() { return currentTotalCalls; }
        public int getPreviousTotalCalls() { return previousTotalCalls; }
        public int getCallsChange() { return callsChange; }
        public String getTrend() { return trend; }
    }
    
    /**
     * Inner class for department performance summary
     */
    class DepartmentPerformance {
        private final String department;
        private final int agentCount;
        private final double avgPerformanceScore;
        private final int totalCalls;
        private final double avgCallDuration;
        private final double avgCustomerSatisfaction;
        private final int topPerformers;
        private final int bottomPerformers;
        
        public DepartmentPerformance(String department, int agentCount, double avgPerformanceScore,
                                   int totalCalls, double avgCallDuration, double avgCustomerSatisfaction,
                                   int topPerformers, int bottomPerformers) {
            this.department = department;
            this.agentCount = agentCount;
            this.avgPerformanceScore = avgPerformanceScore;
            this.totalCalls = totalCalls;
            this.avgCallDuration = avgCallDuration;
            this.avgCustomerSatisfaction = avgCustomerSatisfaction;
            this.topPerformers = topPerformers;
            this.bottomPerformers = bottomPerformers;
        }
        
        // Getters
        public String getDepartment() { return department; }
        public int getAgentCount() { return agentCount; }
        public double getAvgPerformanceScore() { return avgPerformanceScore; }
        public int getTotalCalls() { return totalCalls; }
        public double getAvgCallDuration() { return avgCallDuration; }
        public double getAvgCustomerSatisfaction() { return avgCustomerSatisfaction; }
        public int getTopPerformers() { return topPerformers; }
        public int getBottomPerformers() { return bottomPerformers; }
    }
}