package com.ccms.model.dao.impl;

import com.ccms.config.database.DatabaseConfig;
import com.ccms.model.dao.CallDAO;
import com.ccms.model.entities.Call;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of CallDAO interface
 * Handles all database operations for Call entity
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class CallDAOImpl implements CallDAO {
    
    private static final Logger LOGGER = Logger.getLogger(CallDAOImpl.class.getName());
    
    // SQL Queries
    private static final String INSERT_CALL = 
        "INSERT INTO calls (agent_id, customer_phone, customer_name, call_type, start_time, notes) " +
        "VALUES (?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT * FROM calls WHERE call_id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT * FROM calls ORDER BY start_time DESC";
    
    private static final String SELECT_BY_AGENT_ID = 
        "SELECT * FROM calls WHERE agent_id = ? ORDER BY start_time DESC";
    
    private static final String SELECT_BY_CUSTOMER_PHONE = 
        "SELECT * FROM calls WHERE customer_phone = ? ORDER BY start_time DESC";
    
    private static final String SELECT_BY_TYPE = 
        "SELECT * FROM calls WHERE call_type = ? ORDER BY start_time DESC";
    
    private static final String SELECT_BY_RESULT = 
        "SELECT * FROM calls WHERE call_result = ? ORDER BY start_time DESC";
    
    private static final String SELECT_ACTIVE_CALLS = 
        "SELECT * FROM calls WHERE end_time IS NULL ORDER BY start_time DESC";
    
    private static final String SELECT_ACTIVE_CALLS_BY_AGENT = 
        "SELECT * FROM calls WHERE agent_id = ? AND end_time IS NULL ORDER BY start_time DESC";
    
    private static final String SELECT_COMPLETED_CALLS = 
        "SELECT * FROM calls WHERE end_time IS NOT NULL ORDER BY start_time DESC";
    
    private static final String SELECT_BY_DATE_RANGE = 
        "SELECT * FROM calls WHERE start_time BETWEEN ? AND ? ORDER BY start_time DESC";
    
    private static final String SELECT_BY_AGENT_AND_DATE_RANGE = 
        "SELECT * FROM calls WHERE agent_id = ? AND start_time BETWEEN ? AND ? ORDER BY start_time DESC";
    
    private static final String UPDATE_CALL = 
        "UPDATE calls SET agent_id = ?, customer_phone = ?, customer_name = ?, call_type = ?, " +
        "start_time = ?, end_time = ?, call_result = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE call_id = ?";
    
    private static final String END_CALL = 
        "UPDATE calls SET end_time = ?, call_result = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE call_id = ?";
    
    private static final String UPDATE_NOTES = 
        "UPDATE calls SET notes = ?, updated_at = CURRENT_TIMESTAMP WHERE call_id = ?";
    
    private static final String DELETE_CALL = 
        "DELETE FROM calls WHERE call_id = ?";
    
    private static final String COUNT_ALL = 
        "SELECT COUNT(*) FROM calls";
    
    private static final String COUNT_BY_AGENT = 
        "SELECT COUNT(*) FROM calls WHERE agent_id = ?";
    
    private static final String COUNT_BY_TYPE = 
        "SELECT COUNT(*) FROM calls WHERE call_type = ?";
    
    private static final String COUNT_BY_RESULT = 
        "SELECT COUNT(*) FROM calls WHERE call_result = ?";
    
    private static final String COUNT_ACTIVE = 
        "SELECT COUNT(*) FROM calls WHERE end_time IS NULL";
    
    private static final String COUNT_ACTIVE_BY_AGENT = 
        "SELECT COUNT(*) FROM calls WHERE agent_id = ? AND end_time IS NULL";
    
    private static final String SEARCH_CALLS = 
        "SELECT * FROM calls WHERE (customer_phone LIKE ? OR customer_name LIKE ? OR notes LIKE ?) " +
        "ORDER BY start_time DESC";
    
    private static final String SELECT_WITH_PAGINATION = 
        "SELECT * FROM calls ORDER BY start_time DESC LIMIT ? OFFSET ?";
    
    private static final String SELECT_RECENT_CALLS = 
        "SELECT * FROM calls WHERE start_time >= DATE_SUB(NOW(), INTERVAL ? HOUR) ORDER BY start_time DESC";
    
    private static final String SELECT_BY_DURATION_RANGE = 
        "SELECT * FROM calls WHERE end_time IS NOT NULL " +
        "AND TIMESTAMPDIFF(SECOND, start_time, end_time) BETWEEN ? AND ? ORDER BY start_time DESC";
    
    private static final String AVG_DURATION_BY_AGENT = 
        "SELECT AVG(TIMESTAMPDIFF(SECOND, start_time, end_time)) FROM calls " +
        "WHERE agent_id = ? AND end_time IS NOT NULL";
    
    private static final String AVG_DURATION_ALL = 
        "SELECT AVG(TIMESTAMPDIFF(SECOND, start_time, end_time)) FROM calls WHERE end_time IS NOT NULL";
    
    private static final String CALL_STATISTICS = 
        "SELECT " +
        "COUNT(*) as total_calls, " +
        "SUM(CASE WHEN end_time IS NOT NULL THEN 1 ELSE 0 END) as completed_calls, " +
        "SUM(CASE WHEN end_time IS NULL THEN 1 ELSE 0 END) as active_calls, " +
        "AVG(CASE WHEN end_time IS NOT NULL THEN TIMESTAMPDIFF(SECOND, start_time, end_time) ELSE NULL END) as avg_duration, " +
        "SUM(CASE WHEN call_result = 'SUCCESSFUL' THEN 1 ELSE 0 END) as successful_calls, " +
        "SUM(CASE WHEN call_result = 'FAILED' THEN 1 ELSE 0 END) as failed_calls, " +
        "SUM(CASE WHEN call_result = 'ABANDONED' THEN 1 ELSE 0 END) as abandoned_calls " +
        "FROM calls WHERE start_time BETWEEN ? AND ?";
    
    private static final String AGENT_CALL_STATISTICS = 
        "SELECT " +
        "COUNT(*) as total_calls, " +
        "SUM(CASE WHEN end_time IS NOT NULL THEN 1 ELSE 0 END) as completed_calls, " +
        "SUM(CASE WHEN end_time IS NULL THEN 1 ELSE 0 END) as active_calls, " +
        "AVG(CASE WHEN end_time IS NOT NULL THEN TIMESTAMPDIFF(SECOND, start_time, end_time) ELSE NULL END) as avg_duration, " +
        "SUM(CASE WHEN call_result = 'SUCCESSFUL' THEN 1 ELSE 0 END) as successful_calls, " +
        "SUM(CASE WHEN call_result = 'FAILED' THEN 1 ELSE 0 END) as failed_calls, " +
        "SUM(CASE WHEN call_result = 'ABANDONED' THEN 1 ELSE 0 END) as abandoned_calls " +
        "FROM calls WHERE agent_id = ? AND start_time BETWEEN ? AND ?";
    
    private static final String HOURLY_CALL_DISTRIBUTION = 
        "SELECT HOUR(start_time) as hour, COUNT(*) as call_count " +
        "FROM calls WHERE DATE(start_time) = DATE(?) " +
        "GROUP BY HOUR(start_time) ORDER BY hour";
    
    @Override
    public int create(Call call) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_CALL, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, call.getAgentId());
            stmt.setString(2, call.getCustomerPhone());
            stmt.setString(3, call.getCustomerName());
            stmt.setString(4, call.getCallType().name());
            stmt.setTimestamp(5, Timestamp.valueOf(call.getStartTime()));
            stmt.setString(6, call.getNotes());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating call failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int callId = generatedKeys.getInt(1);
                    call.setCallId(callId);
                    LOGGER.info("Call created successfully with ID: " + callId);
                    return callId;
                } else {
                    throw new SQLException("Creating call failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating call for customer: " + call.getCustomerPhone(), e);
            throw e;
        }
    }
    
    @Override
    public Optional<Call> findById(int callId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {
            
            stmt.setInt(1, callId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToCall(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding call by ID: " + callId, e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findAll() throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                calls.add(mapResultSetToCall(rs));
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all calls", e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findByAgentId(int agentId) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_AGENT_ID)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding calls by agent ID: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findByCustomerPhone(String customerPhone) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_CUSTOMER_PHONE)) {
            
            stmt.setString(1, customerPhone);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding calls by customer phone: " + customerPhone, e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findByType(Call.CallType callType) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_TYPE)) {
            
            stmt.setString(1, callType.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding calls by type: " + callType, e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findByResult(Call.CallResult callResult) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_RESULT)) {
            
            stmt.setString(1, callResult.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding calls by result: " + callResult, e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findActiveCalls() throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ACTIVE_CALLS);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                calls.add(mapResultSetToCall(rs));
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding active calls", e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findActiveCallsByAgent(int agentId) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ACTIVE_CALLS_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding active calls by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findCompletedCalls() throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_COMPLETED_CALLS);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                calls.add(mapResultSetToCall(rs));
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding completed calls", e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_DATE_RANGE)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding calls by date range", e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findByAgentAndDateRange(int agentId, LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_AGENT_AND_DATE_RANGE)) {
            
            stmt.setInt(1, agentId);
            stmt.setTimestamp(2, Timestamp.valueOf(startDate));
            stmt.setTimestamp(3, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding calls by agent and date range", e);
            throw e;
        }
    }
    
    @Override
    public boolean update(Call call) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_CALL)) {
            
            stmt.setInt(1, call.getAgentId());
            stmt.setString(2, call.getCustomerPhone());
            stmt.setString(3, call.getCustomerName());
            stmt.setString(4, call.getCallType().name());
            stmt.setTimestamp(5, Timestamp.valueOf(call.getStartTime()));
            
            if (call.getEndTime() != null) {
                stmt.setTimestamp(6, Timestamp.valueOf(call.getEndTime()));
            } else {
                stmt.setNull(6, Types.TIMESTAMP);
            }
            
            if (call.getCallResult() != null) {
                stmt.setString(7, call.getCallResult().name());
            } else {
                stmt.setNull(7, Types.VARCHAR);
            }
            
            stmt.setString(8, call.getNotes());
            stmt.setInt(9, call.getCallId());
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Call updated successfully: " + call.getCallId());
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating call: " + call.getCallId(), e);
            throw e;
        }
    }
    
    @Override
    public boolean endCall(int callId, LocalDateTime endTime, Call.CallResult result, String notes) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(END_CALL)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(endTime));
            stmt.setString(2, result.name());
            stmt.setString(3, notes);
            stmt.setInt(4, callId);
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Call ended successfully: " + callId + " with result: " + result);
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error ending call: " + callId, e);
            throw e;
        }
    }
    
    @Override
    public boolean updateNotes(int callId, String notes) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_NOTES)) {
            
            stmt.setString(1, notes);
            stmt.setInt(2, callId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating notes for call: " + callId, e);
            throw e;
        }
    }
    
    @Override
    public boolean delete(int callId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_CALL)) {
            
            stmt.setInt(1, callId);
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Call deleted successfully with ID: " + callId);
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting call ID: " + callId, e);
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
            LOGGER.log(Level.SEVERE, "Error getting total call count", e);
            throw e;
        }
    }
    
    @Override
    public int getCountByAgent(int agentId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting call count by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public int getCountByType(Call.CallType callType) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_TYPE)) {
            
            stmt.setString(1, callType.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting call count by type: " + callType, e);
            throw e;
        }
    }
    
    @Override
    public int getCountByResult(Call.CallResult callResult) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_RESULT)) {
            
            stmt.setString(1, callResult.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting call count by result: " + callResult, e);
            throw e;
        }
    }
    
    @Override
    public int getActiveCallCount() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_ACTIVE);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting active call count", e);
            throw e;
        }
    }
    
    @Override
    public int getActiveCallCountByAgent(int agentId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_ACTIVE_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting active call count by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public List<Call> searchCalls(String searchTerm) throws SQLException {
        List<Call> calls = new ArrayList<>();
        String searchPattern = "%" + searchTerm + "%";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SEARCH_CALLS)) {
            
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching calls with term: " + searchTerm, e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findWithPagination(int offset, int limit) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_WITH_PAGINATION)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding calls with pagination", e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findRecentCalls(int hours) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_RECENT_CALLS)) {
            
            stmt.setInt(1, hours);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding recent calls", e);
            throw e;
        }
    }
    
    @Override
    public List<Call> findByDurationRange(int minDurationSeconds, int maxDurationSeconds) throws SQLException {
        List<Call> calls = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_DURATION_RANGE)) {
            
            stmt.setInt(1, minDurationSeconds);
            stmt.setInt(2, maxDurationSeconds);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    calls.add(mapResultSetToCall(rs));
                }
            }
            
            return calls;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding calls by duration range", e);
            throw e;
        }
    }
    
    @Override
    public double getAverageCallDurationByAgent(int agentId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(AVG_DURATION_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
                return 0.0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting average call duration by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public double getAverageCallDuration() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(AVG_DURATION_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting average call duration", e);
            throw e;
        }
    }
    
    @Override
    public CallStatistics getCallStatistics(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CALL_STATISTICS)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new CallStatistics(
                        rs.getInt("total_calls"),
                        rs.getInt("completed_calls"),
                        rs.getInt("active_calls"),
                        rs.getDouble("avg_duration"),
                        rs.getInt("successful_calls"),
                        rs.getInt("failed_calls"),
                        rs.getInt("abandoned_calls")
                    );
                }
                return new CallStatistics(0, 0, 0, 0.0, 0, 0, 0);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting call statistics", e);
            throw e;
        }
    }
    
    @Override
    public AgentCallStatistics getAgentCallStatistics(int agentId, LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(AGENT_CALL_STATISTICS)) {
            
            stmt.setInt(1, agentId);
            stmt.setTimestamp(2, Timestamp.valueOf(startDate));
            stmt.setTimestamp(3, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new AgentCallStatistics(
                        agentId,
                        "Agent " + agentId, // This could be enhanced to get actual agent name
                        rs.getInt("total_calls"),
                        rs.getInt("completed_calls"),
                        rs.getInt("active_calls"),
                        rs.getDouble("avg_duration"),
                        rs.getInt("successful_calls"),
                        rs.getInt("failed_calls"),
                        rs.getInt("abandoned_calls")
                    );
                }
                return new AgentCallStatistics(agentId, "Agent " + agentId, 0, 0, 0, 0.0, 0, 0, 0);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting agent call statistics", e);
            throw e;
        }
    }
    
    @Override
    public List<HourlyCallCount> getHourlyCallDistribution(LocalDateTime date) throws SQLException {
        List<HourlyCallCount> distribution = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(HOURLY_CALL_DISTRIBUTION)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    distribution.add(new HourlyCallCount(
                        rs.getInt("hour"),
                        rs.getInt("call_count")
                    ));
                }
            }
            
            return distribution;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting hourly call distribution", e);
            throw e;
        }
    }
    
    /**
     * Maps ResultSet to Call object
     * @param rs ResultSet containing call data
     * @return Call object
     * @throws SQLException if mapping fails
     */
    private Call mapResultSetToCall(ResultSet rs) throws SQLException {
        Call call = new Call();
        
        call.setCallId(rs.getInt("call_id"));
        call.setAgentId(rs.getInt("agent_id"));
        call.setCustomerPhone(rs.getString("customer_phone"));
        call.setCustomerName(rs.getString("customer_name"));
        call.setCallType(Call.CallType.valueOf(rs.getString("call_type")));
        
        Timestamp startTime = rs.getTimestamp("start_time");
        if (startTime != null) {
            call.setStartTime(startTime.toLocalDateTime());
        }
        
        Timestamp endTime = rs.getTimestamp("end_time");
        if (endTime != null) {
            call.setEndTime(endTime.toLocalDateTime());
        }
        
        String callResult = rs.getString("call_result");
        if (callResult != null) {
            call.setCallResult(Call.CallResult.valueOf(callResult));
        }
        
        call.setNotes(rs.getString("notes"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            call.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            call.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return call;
    }
}