package com.ccms.model.dao;

import com.ccms.model.entities.Agent;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Agent entity
 * Defines CRUD operations and custom queries for agents
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public interface AgentDAO {
    
    /**
     * Create a new agent in the database
     * @param agent Agent object to create
     * @return Generated agent ID
     * @throws SQLException if database operation fails
     */
    int create(Agent agent) throws SQLException;
    
    /**
     * Find agent by ID
     * @param agentId Agent ID to search for
     * @return Optional containing agent if found, empty otherwise
     * @throws SQLException if database operation fails
     */
    Optional<Agent> findById(int agentId) throws SQLException;
    
    /**
     * Find agent by user ID
     * @param userId User ID to search for
     * @return Optional containing agent if found, empty otherwise
     * @throws SQLException if database operation fails
     */
    Optional<Agent> findByUserId(int userId) throws SQLException;
    
    /**
     * Find agent by employee ID
     * @param employeeId Employee ID to search for
     * @return Optional containing agent if found, empty otherwise
     * @throws SQLException if database operation fails
     */
    Optional<Agent> findByEmployeeId(String employeeId) throws SQLException;
    
    /**
     * Get all agents
     * @return List of all agents
     * @throws SQLException if database operation fails
     */
    List<Agent> findAll() throws SQLException;
    
    /**
     * Get agents by status
     * @param status Agent status to filter by
     * @return List of agents with specified status
     * @throws SQLException if database operation fails
     */
    List<Agent> findByStatus(Agent.Status status) throws SQLException;
    
    /**
     * Get agents by department
     * @param department Department to filter by
     * @return List of agents in specified department
     * @throws SQLException if database operation fails
     */
    List<Agent> findByDepartment(String department) throws SQLException;
    
    /**
     * Get available agents (AVAILABLE status)
     * @return List of available agents
     * @throws SQLException if database operation fails
     */
    List<Agent> findAvailableAgents() throws SQLException;
    
    /**
     * Get online agents (AVAILABLE, BUSY, ON_BREAK status)
     * @return List of online agents
     * @throws SQLException if database operation fails
     */
    List<Agent> findOnlineAgents() throws SQLException;
    
    /**
     * Update existing agent
     * @param agent Agent object with updated data
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean update(Agent agent) throws SQLException;
    
    /**
     * Update agent status
     * @param agentId Agent ID
     * @param status New status
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updateStatus(int agentId, Agent.Status status) throws SQLException;
    
    /**
     * Update agent's last activity timestamp
     * @param agentId Agent ID
     * @param lastActivity New last activity timestamp
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updateLastActivity(int agentId, LocalDateTime lastActivity) throws SQLException;
    
    /**
     * Update agent extension
     * @param agentId Agent ID
     * @param extension New extension number
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updateExtension(int agentId, String extension) throws SQLException;
    
    /**
     * Delete agent by ID
     * @param agentId Agent ID to delete
     * @return true if deletion was successful
     * @throws SQLException if database operation fails
     */
    boolean delete(int agentId) throws SQLException;
    
    /**
     * Check if employee ID exists
     * @param employeeId Employee ID to check
     * @return true if employee ID exists
     * @throws SQLException if database operation fails
     */
    boolean existsByEmployeeId(String employeeId) throws SQLException;
    
    /**
     * Check if extension exists
     * @param extension Extension to check
     * @return true if extension exists
     * @throws SQLException if database operation fails
     */
    boolean existsByExtension(String extension) throws SQLException;
    
    /**
     * Get total count of agents
     * @return Total number of agents
     * @throws SQLException if database operation fails
     */
    int getTotalCount() throws SQLException;
    
    /**
     * Get count of agents by status
     * @param status Agent status
     * @return Number of agents with specified status
     * @throws SQLException if database operation fails
     */
    int getCountByStatus(Agent.Status status) throws SQLException;
    
    /**
     * Get count of agents by department
     * @param department Department name
     * @return Number of agents in specified department
     * @throws SQLException if database operation fails
     */
    int getCountByDepartment(String department) throws SQLException;
    
    /**
     * Search agents by name, employee ID, or extension
     * @param searchTerm Search term to match
     * @return List of matching agents
     * @throws SQLException if database operation fails
     */
    List<Agent> searchAgents(String searchTerm) throws SQLException;
    
    /**
     * Get agents with pagination
     * @param offset Starting offset
     * @param limit Maximum number of records
     * @return List of agents within the specified range
     * @throws SQLException if database operation fails
     */
    List<Agent> findWithPagination(int offset, int limit) throws SQLException;
    
    /**
     * Get agents hired within a date range
     * @param startDate Start date
     * @param endDate End date
     * @return List of agents hired within the date range
     * @throws SQLException if database operation fails
     */
    List<Agent> findByHireDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException;
    
    /**
     * Get agents with recent activity (within specified hours)
     * @param hours Number of hours to look back
     * @return List of agents with recent activity
     * @throws SQLException if database operation fails
     */
    List<Agent> findWithRecentActivity(int hours) throws SQLException;
    
    /**
     * Get all unique departments
     * @return List of department names
     * @throws SQLException if database operation fails
     */
    List<String> getAllDepartments() throws SQLException;
    
    /**
     * Get agent statistics by department
     * @return List of department statistics
     * @throws SQLException if database operation fails
     */
    List<DepartmentStats> getDepartmentStatistics() throws SQLException;
    
    /**
     * Inner class for department statistics
     */
    class DepartmentStats {
        private String department;
        private int totalAgents;
        private int availableAgents;
        private int busyAgents;
        private int offlineAgents;
        
        public DepartmentStats(String department, int totalAgents, int availableAgents, 
                             int busyAgents, int offlineAgents) {
            this.department = department;
            this.totalAgents = totalAgents;
            this.availableAgents = availableAgents;
            this.busyAgents = busyAgents;
            this.offlineAgents = offlineAgents;
        }
        
        // Getters
        public String getDepartment() { return department; }
        public int getTotalAgents() { return totalAgents; }
        public int getAvailableAgents() { return availableAgents; }
        public int getBusyAgents() { return busyAgents; }
        public int getOfflineAgents() { return offlineAgents; }
        
        // Setters
        public void setDepartment(String department) { this.department = department; }
        public void setTotalAgents(int totalAgents) { this.totalAgents = totalAgents; }
        public void setAvailableAgents(int availableAgents) { this.availableAgents = availableAgents; }
        public void setBusyAgents(int busyAgents) { this.busyAgents = busyAgents; }
        public void setOfflineAgents(int offlineAgents) { this.offlineAgents = offlineAgents; }
        
        @Override
        public String toString() {
            return String.format("DepartmentStats{department='%s', total=%d, available=%d, busy=%d, offline=%d}",
                    department, totalAgents, availableAgents, busyAgents, offlineAgents);
        }
    }
}