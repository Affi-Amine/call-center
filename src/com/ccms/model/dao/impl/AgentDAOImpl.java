package com.ccms.model.dao.impl;

import com.ccms.config.database.DatabaseConfig;
import com.ccms.model.dao.AgentDAO;
import com.ccms.model.entities.Agent;
import com.ccms.model.entities.User;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of AgentDAO interface
 * Handles all database operations for Agent entity
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class AgentDAOImpl implements AgentDAO {
    
    private static final Logger LOGGER = Logger.getLogger(AgentDAOImpl.class.getName());
    
    // SQL Queries
    private static final String INSERT_AGENT = 
        "INSERT INTO agents (user_id, employee_id, department, hire_date, status, extension, last_activity) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id WHERE a.agent_id = ?";
    
    private static final String SELECT_BY_USER_ID = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id WHERE a.user_id = ?";
    
    private static final String SELECT_BY_EMPLOYEE_ID = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id WHERE a.employee_id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id ORDER BY a.created_at DESC";
    
    private static final String SELECT_BY_STATUS = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id WHERE a.status = ? ORDER BY a.last_activity DESC";
    
    private static final String SELECT_BY_DEPARTMENT = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id WHERE a.department = ? ORDER BY a.created_at DESC";
    
    private static final String SELECT_AVAILABLE = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id WHERE a.status = 'AVAILABLE' ORDER BY a.last_activity DESC";
    
    private static final String SELECT_ONLINE = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id " +
        "WHERE a.status IN ('AVAILABLE', 'BUSY', 'ON_BREAK') ORDER BY a.last_activity DESC";
    
    private static final String UPDATE_AGENT = 
        "UPDATE agents SET employee_id = ?, department = ?, hire_date = ?, status = ?, " +
        "extension = ?, last_activity = ?, updated_at = CURRENT_TIMESTAMP WHERE agent_id = ?";
    
    private static final String UPDATE_STATUS = 
        "UPDATE agents SET status = ?, last_activity = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP WHERE agent_id = ?";
    
    private static final String UPDATE_LAST_ACTIVITY = 
        "UPDATE agents SET last_activity = ?, updated_at = CURRENT_TIMESTAMP WHERE agent_id = ?";
    
    private static final String UPDATE_EXTENSION = 
        "UPDATE agents SET extension = ?, updated_at = CURRENT_TIMESTAMP WHERE agent_id = ?";
    
    private static final String DELETE_AGENT = 
        "DELETE FROM agents WHERE agent_id = ?";
    
    private static final String EXISTS_BY_EMPLOYEE_ID = 
        "SELECT COUNT(*) FROM agents WHERE employee_id = ?";
    
    private static final String EXISTS_BY_EXTENSION = 
        "SELECT COUNT(*) FROM agents WHERE extension = ?";
    
    private static final String COUNT_ALL = 
        "SELECT COUNT(*) FROM agents";
    
    private static final String COUNT_BY_STATUS = 
        "SELECT COUNT(*) FROM agents WHERE status = ?";
    
    private static final String COUNT_BY_DEPARTMENT = 
        "SELECT COUNT(*) FROM agents WHERE department = ?";
    
    private static final String SEARCH_AGENTS = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id " +
        "WHERE (u.first_name LIKE ? OR u.last_name LIKE ? OR a.employee_id LIKE ? OR a.extension LIKE ?) " +
        "ORDER BY a.created_at DESC";
    
    private static final String SELECT_WITH_PAGINATION = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id ORDER BY a.created_at DESC LIMIT ? OFFSET ?";
    
    private static final String SELECT_BY_HIRE_DATE_RANGE = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id " +
        "WHERE a.hire_date BETWEEN ? AND ? ORDER BY a.hire_date DESC";
    
    private static final String SELECT_WITH_RECENT_ACTIVITY = 
        "SELECT a.*, u.username, u.first_name, u.last_name, u.email, u.role, u.is_active " +
        "FROM agents a JOIN users u ON a.user_id = u.user_id " +
        "WHERE a.last_activity >= DATE_SUB(NOW(), INTERVAL ? HOUR) ORDER BY a.last_activity DESC";
    
    private static final String SELECT_ALL_DEPARTMENTS = 
        "SELECT DISTINCT department FROM agents WHERE department IS NOT NULL ORDER BY department";
    
    private static final String SELECT_DEPARTMENT_STATS = 
        "SELECT department, " +
        "COUNT(*) as total_agents, " +
        "SUM(CASE WHEN status = 'AVAILABLE' THEN 1 ELSE 0 END) as available_agents, " +
        "SUM(CASE WHEN status = 'BUSY' THEN 1 ELSE 0 END) as busy_agents, " +
        "SUM(CASE WHEN status = 'OFFLINE' THEN 1 ELSE 0 END) as offline_agents " +
        "FROM agents GROUP BY department ORDER BY department";
    
    @Override
    public int create(Agent agent) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_AGENT, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, agent.getUserId());
            stmt.setString(2, agent.getEmployeeId());
            stmt.setString(3, agent.getDepartment());
            stmt.setTimestamp(4, Timestamp.valueOf(agent.getHireDate()));
            stmt.setString(5, agent.getStatus().name());
            stmt.setString(6, agent.getExtension());
            stmt.setTimestamp(7, agent.getLastActivity() != null ? 
                Timestamp.valueOf(agent.getLastActivity()) : Timestamp.valueOf(LocalDateTime.now()));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating agent failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int agentId = generatedKeys.getInt(1);
                    agent.setAgentId(agentId);
                    LOGGER.info("Agent created successfully with ID: " + agentId);
                    return agentId;
                } else {
                    throw new SQLException("Creating agent failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating agent: " + agent.getEmployeeId(), e);
            throw e;
        }
    }
    
    @Override
    public Optional<Agent> findById(int agentId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAgent(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding agent by ID: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public Optional<Agent> findByUserId(int userId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_USER_ID)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAgent(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding agent by user ID: " + userId, e);
            throw e;
        }
    }
    
    @Override
    public Optional<Agent> findByEmployeeId(String employeeId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_EMPLOYEE_ID)) {
            
            stmt.setString(1, employeeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToAgent(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding agent by employee ID: " + employeeId, e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> findAll() throws SQLException {
        List<Agent> agents = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                agents.add(mapResultSetToAgent(rs));
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all agents", e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> findByStatus(Agent.Status status) throws SQLException {
        List<Agent> agents = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_STATUS)) {
            
            stmt.setString(1, status.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    agents.add(mapResultSetToAgent(rs));
                }
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding agents by status: " + status, e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> findByDepartment(String department) throws SQLException {
        List<Agent> agents = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_DEPARTMENT)) {
            
            stmt.setString(1, department);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    agents.add(mapResultSetToAgent(rs));
                }
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding agents by department: " + department, e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> findAvailableAgents() throws SQLException {
        List<Agent> agents = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_AVAILABLE);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                agents.add(mapResultSetToAgent(rs));
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding available agents", e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> findOnlineAgents() throws SQLException {
        List<Agent> agents = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ONLINE);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                agents.add(mapResultSetToAgent(rs));
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding online agents", e);
            throw e;
        }
    }
    
    @Override
    public boolean update(Agent agent) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_AGENT)) {
            
            stmt.setString(1, agent.getEmployeeId());
            stmt.setString(2, agent.getDepartment());
            stmt.setTimestamp(3, Timestamp.valueOf(agent.getHireDate()));
            stmt.setString(4, agent.getStatus().name());
            stmt.setString(5, agent.getExtension());
            stmt.setTimestamp(6, agent.getLastActivity() != null ? 
                Timestamp.valueOf(agent.getLastActivity()) : Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(7, agent.getAgentId());
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Agent updated successfully: " + agent.getEmployeeId());
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating agent: " + agent.getEmployeeId(), e);
            throw e;
        }
    }
    
    @Override
    public boolean updateStatus(int agentId, Agent.Status status) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_STATUS)) {
            
            stmt.setString(1, status.name());
            stmt.setInt(2, agentId);
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Agent status updated for ID: " + agentId + " to " + status);
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating agent status for ID: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public boolean updateLastActivity(int agentId, LocalDateTime lastActivity) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_LAST_ACTIVITY)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(lastActivity));
            stmt.setInt(2, agentId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating last activity for agent ID: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public boolean updateExtension(int agentId, String extension) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_EXTENSION)) {
            
            stmt.setString(1, extension);
            stmt.setInt(2, agentId);
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Extension updated for agent ID: " + agentId + " to " + extension);
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating extension for agent ID: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public boolean delete(int agentId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Agent deleted successfully with ID: " + agentId);
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting agent ID: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public boolean existsByEmployeeId(String employeeId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(EXISTS_BY_EMPLOYEE_ID)) {
            
            stmt.setString(1, employeeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking employee ID existence: " + employeeId, e);
            throw e;
        }
    }
    
    @Override
    public boolean existsByExtension(String extension) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(EXISTS_BY_EXTENSION)) {
            
            stmt.setString(1, extension);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking extension existence: " + extension, e);
            throw e;
        }
    }
    
    @Override
    public int getTotalCount() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting total agent count", e);
            throw e;
        }
    }
    
    @Override
    public int getCountByStatus(Agent.Status status) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_STATUS)) {
            
            stmt.setString(1, status.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting agent count by status: " + status, e);
            throw e;
        }
    }
    
    @Override
    public int getCountByDepartment(String department) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_DEPARTMENT)) {
            
            stmt.setString(1, department);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting agent count by department: " + department, e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> searchAgents(String searchTerm) throws SQLException {
        List<Agent> agents = new ArrayList<>();
        String searchPattern = "%" + searchTerm + "%";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SEARCH_AGENTS)) {
            
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    agents.add(mapResultSetToAgent(rs));
                }
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching agents with term: " + searchTerm, e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> findWithPagination(int offset, int limit) throws SQLException {
        List<Agent> agents = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_WITH_PAGINATION)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    agents.add(mapResultSetToAgent(rs));
                }
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding agents with pagination", e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> findByHireDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        List<Agent> agents = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_HIRE_DATE_RANGE)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    agents.add(mapResultSetToAgent(rs));
                }
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding agents by hire date range", e);
            throw e;
        }
    }
    
    @Override
    public List<Agent> findWithRecentActivity(int hours) throws SQLException {
        List<Agent> agents = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_WITH_RECENT_ACTIVITY)) {
            
            stmt.setInt(1, hours);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    agents.add(mapResultSetToAgent(rs));
                }
            }
            
            return agents;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding agents with recent activity", e);
            throw e;
        }
    }
    
    @Override
    public List<String> getAllDepartments() throws SQLException {
        List<String> departments = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_DEPARTMENTS);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                departments.add(rs.getString("department"));
            }
            
            return departments;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting all departments", e);
            throw e;
        }
    }
    
    @Override
    public List<DepartmentStats> getDepartmentStatistics() throws SQLException {
        List<DepartmentStats> stats = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_DEPARTMENT_STATS);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                DepartmentStats departmentStats = new DepartmentStats(
                    rs.getString("department"),
                    rs.getInt("total_agents"),
                    rs.getInt("available_agents"),
                    rs.getInt("busy_agents"),
                    rs.getInt("offline_agents")
                );
                stats.add(departmentStats);
            }
            
            return stats;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting department statistics", e);
            throw e;
        }
    }
    
    /**
     * Maps ResultSet to Agent object with associated User
     * @param rs ResultSet containing agent and user data
     * @return Agent object with User association
     * @throws SQLException if mapping fails
     */
    private Agent mapResultSetToAgent(ResultSet rs) throws SQLException {
        // Create User object
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(User.Role.valueOf(rs.getString("role")));
        user.setActive(rs.getBoolean("is_active"));
        
        // Create Agent object
        Agent agent = new Agent();
        agent.setAgentId(rs.getInt("agent_id"));
        agent.setUserId(rs.getInt("user_id"));
        agent.setUser(user);
        agent.setEmployeeId(rs.getString("employee_id"));
        agent.setDepartment(rs.getString("department"));
        
        Timestamp hireDate = rs.getTimestamp("hire_date");
        if (hireDate != null) {
            agent.setHireDate(hireDate.toLocalDateTime());
        }
        
        agent.setStatus(Agent.Status.valueOf(rs.getString("status")));
        agent.setExtension(rs.getString("extension"));
        
        Timestamp lastActivity = rs.getTimestamp("last_activity");
        if (lastActivity != null) {
            agent.setLastActivity(lastActivity.toLocalDateTime());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            agent.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            agent.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return agent;
    }
}