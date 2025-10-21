package com.ccms.model.dao.impl;

import com.ccms.config.database.DatabaseConfig;
import com.ccms.model.dao.ScheduleDAO;
import com.ccms.model.entities.Schedule;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of ScheduleDAO interface
 * Handles all database operations for Schedule entity
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class ScheduleDAOImpl implements ScheduleDAO {
    
    private static final Logger LOGGER = Logger.getLogger(ScheduleDAOImpl.class.getName());
    
    // SQL Queries
    private static final String INSERT_SCHEDULE = 
        "INSERT INTO schedules (agent_id, shift_date, shift_type, start_time, end_time, status, notes) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT * FROM schedules WHERE schedule_id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT * FROM schedules ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_BY_AGENT_ID = 
        "SELECT * FROM schedules WHERE agent_id = ? ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_BY_SHIFT_TYPE = 
        "SELECT * FROM schedules WHERE shift_type = ? ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_BY_STATUS = 
        "SELECT * FROM schedules WHERE status = ? ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_BY_DATE = 
        "SELECT * FROM schedules WHERE shift_date = ? ORDER BY start_time ASC";
    
    private static final String SELECT_BY_DATE_RANGE = 
        "SELECT * FROM schedules WHERE shift_date BETWEEN ? AND ? ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_BY_AGENT_AND_DATE_RANGE = 
        "SELECT * FROM schedules WHERE agent_id = ? AND shift_date BETWEEN ? AND ? " +
        "ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_ACTIVE_SCHEDULES = 
        "SELECT * FROM schedules WHERE status IN ('SCHEDULED', 'IN_PROGRESS') " +
        "ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_ACTIVE_SCHEDULES_BY_AGENT = 
        "SELECT * FROM schedules WHERE agent_id = ? AND status IN ('SCHEDULED', 'IN_PROGRESS') " +
        "ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_CURRENT_SCHEDULE_BY_AGENT = 
        "SELECT * FROM schedules WHERE agent_id = ? AND status = 'IN_PROGRESS' " +
        "AND shift_date = CURDATE() AND start_time <= CURTIME() AND end_time >= CURTIME() " +
        "ORDER BY start_time ASC LIMIT 1";
    
    private static final String SELECT_UPCOMING_SCHEDULES_BY_AGENT = 
        "SELECT * FROM schedules WHERE agent_id = ? AND status = 'SCHEDULED' " +
        "AND TIMESTAMP(shift_date, start_time) BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL ? HOUR) " +
        "ORDER BY shift_date ASC, start_time ASC";
    
    private static final String SELECT_CONFLICTING_SCHEDULES = 
        "SELECT * FROM schedules WHERE agent_id = ? AND status IN ('SCHEDULED', 'IN_PROGRESS') " +
        "AND ((TIMESTAMP(shift_date, start_time) <= ? AND TIMESTAMP(shift_date, end_time) > ?) " +
        "OR (TIMESTAMP(shift_date, start_time) < ? AND TIMESTAMP(shift_date, end_time) >= ?)) " +
        "AND (? IS NULL OR schedule_id != ?)";
    
    private static final String UPDATE_SCHEDULE = 
        "UPDATE schedules SET agent_id = ?, shift_date = ?, shift_type = ?, start_time = ?, " +
        "end_time = ?, status = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE schedule_id = ?";
    
    private static final String UPDATE_STATUS = 
        "UPDATE schedules SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE schedule_id = ?";
    
    private static final String UPDATE_NOTES = 
        "UPDATE schedules SET notes = ?, updated_at = CURRENT_TIMESTAMP WHERE schedule_id = ?";
    
    private static final String DELETE_SCHEDULE = 
        "DELETE FROM schedules WHERE schedule_id = ?";
    
    private static final String COUNT_ALL = 
        "SELECT COUNT(*) FROM schedules";
    
    private static final String COUNT_BY_AGENT = 
        "SELECT COUNT(*) FROM schedules WHERE agent_id = ?";
    
    private static final String COUNT_BY_STATUS = 
        "SELECT COUNT(*) FROM schedules WHERE status = ?";
    
    private static final String COUNT_BY_SHIFT_TYPE = 
        "SELECT COUNT(*) FROM schedules WHERE shift_type = ?";
    
    private static final String COUNT_ACTIVE = 
        "SELECT COUNT(*) FROM schedules WHERE status IN ('SCHEDULED', 'IN_PROGRESS')";
    
    private static final String COUNT_ACTIVE_BY_AGENT = 
        "SELECT COUNT(*) FROM schedules WHERE agent_id = ? AND status IN ('SCHEDULED', 'IN_PROGRESS')";
    
    private static final String SEARCH_SCHEDULES = 
        "SELECT * FROM schedules WHERE notes LIKE ? ORDER BY shift_date DESC, start_time ASC";
    
    private static final String SELECT_WITH_PAGINATION = 
        "SELECT * FROM schedules ORDER BY shift_date DESC, start_time ASC LIMIT ? OFFSET ?";
    
    private static final String CHECK_AGENT_AVAILABILITY = 
        "SELECT COUNT(*) FROM schedules WHERE agent_id = ? AND status IN ('SCHEDULED', 'IN_PROGRESS') " +
        "AND TIMESTAMP(shift_date, start_time) <= ? AND TIMESTAMP(shift_date, end_time) > ?";
    
    private static final String TOTAL_SCHEDULED_HOURS = 
        "SELECT SUM(TIMESTAMPDIFF(HOUR, start_time, end_time)) FROM schedules " +
        "WHERE agent_id = ? AND shift_date BETWEEN ? AND ? AND status != 'CANCELLED'";
    
    private static final String SCHEDULE_STATISTICS = 
        "SELECT " +
        "COUNT(*) as total_schedules, " +
        "SUM(CASE WHEN status = 'SCHEDULED' THEN 1 ELSE 0 END) as scheduled_count, " +
        "SUM(CASE WHEN status = 'IN_PROGRESS' THEN 1 ELSE 0 END) as in_progress_count, " +
        "SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) as completed_count, " +
        "SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) as cancelled_count, " +
        "SUM(CASE WHEN status != 'CANCELLED' THEN TIMESTAMPDIFF(HOUR, start_time, end_time) ELSE 0 END) as total_hours, " +
        "AVG(CASE WHEN status != 'CANCELLED' THEN TIMESTAMPDIFF(HOUR, start_time, end_time) ELSE NULL END) as avg_hours " +
        "FROM schedules WHERE shift_date BETWEEN ? AND ?";
    
    @Override
    public int create(Schedule schedule) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SCHEDULE, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, schedule.getAgentId());
            stmt.setDate(2, Date.valueOf(schedule.getShiftDate()));
            stmt.setString(3, schedule.getShiftType().name());
            stmt.setTime(4, Time.valueOf(schedule.getStartTime()));
            stmt.setTime(5, Time.valueOf(schedule.getEndTime()));
            stmt.setString(6, schedule.getStatus().name());
            stmt.setString(7, schedule.getNotes());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating schedule failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int scheduleId = generatedKeys.getInt(1);
                    schedule.setScheduleId(scheduleId);
                    LOGGER.info("Schedule created successfully with ID: " + scheduleId);
                    return scheduleId;
                } else {
                    throw new SQLException("Creating schedule failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating schedule for agent: " + schedule.getAgentId(), e);
            throw e;
        }
    }
    
    @Override
    public Optional<Schedule> findById(int scheduleId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {
            
            stmt.setInt(1, scheduleId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSchedule(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding schedule by ID: " + scheduleId, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findAll() throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                schedules.add(mapResultSetToSchedule(rs));
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all schedules", e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findByAgentId(int agentId) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_AGENT_ID)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding schedules by agent ID: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findByShiftType(Schedule.ShiftType shiftType) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SHIFT_TYPE)) {
            
            stmt.setString(1, shiftType.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding schedules by shift type: " + shiftType, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findByStatus(Schedule.ScheduleStatus status) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_STATUS)) {
            
            stmt.setString(1, status.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding schedules by status: " + status, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findByDate(LocalDate date) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_DATE)) {
            
            stmt.setDate(1, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding schedules by date: " + date, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_DATE_RANGE)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding schedules by date range", e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findByAgentAndDateRange(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_AGENT_AND_DATE_RANGE)) {
            
            stmt.setInt(1, agentId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding schedules by agent and date range", e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findActiveSchedules() throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ACTIVE_SCHEDULES);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                schedules.add(mapResultSetToSchedule(rs));
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding active schedules", e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findActiveSchedulesByAgent(int agentId) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ACTIVE_SCHEDULES_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding active schedules by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public Optional<Schedule> findCurrentScheduleByAgent(int agentId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_CURRENT_SCHEDULE_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSchedule(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding current schedule by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findUpcomingSchedulesByAgent(int agentId, int hours) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_UPCOMING_SCHEDULES_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            stmt.setInt(2, hours);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding upcoming schedules by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findConflictingSchedules(int agentId, LocalDateTime startTime, LocalDateTime endTime, Integer excludeScheduleId) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_CONFLICTING_SCHEDULES)) {
            
            stmt.setInt(1, agentId);
            stmt.setTimestamp(2, Timestamp.valueOf(startTime));
            stmt.setTimestamp(3, Timestamp.valueOf(startTime));
            stmt.setTimestamp(4, Timestamp.valueOf(endTime));
            stmt.setTimestamp(5, Timestamp.valueOf(endTime));
            
            if (excludeScheduleId != null) {
                stmt.setInt(6, excludeScheduleId);
                stmt.setInt(7, excludeScheduleId);
            } else {
                stmt.setNull(6, Types.INTEGER);
                stmt.setNull(7, Types.INTEGER);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding conflicting schedules", e);
            throw e;
        }
    }
    
    @Override
    public boolean update(Schedule schedule) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SCHEDULE)) {
            
            stmt.setInt(1, schedule.getAgentId());
            stmt.setDate(2, Date.valueOf(schedule.getShiftDate()));
            stmt.setString(3, schedule.getShiftType().name());
            stmt.setTime(4, Time.valueOf(schedule.getStartTime()));
            stmt.setTime(5, Time.valueOf(schedule.getEndTime()));
            stmt.setString(6, schedule.getStatus().name());
            stmt.setString(7, schedule.getNotes());
            stmt.setInt(8, schedule.getScheduleId());
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Schedule updated successfully: " + schedule.getScheduleId());
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating schedule: " + schedule.getScheduleId(), e);
            throw e;
        }
    }
    
    @Override
    public boolean updateStatus(int scheduleId, Schedule.ScheduleStatus status) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_STATUS)) {
            
            stmt.setString(1, status.name());
            stmt.setInt(2, scheduleId);
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Schedule status updated: " + scheduleId + " to " + status);
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating schedule status: " + scheduleId, e);
            throw e;
        }
    }
    
    @Override
    public boolean updateNotes(int scheduleId, String notes) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_NOTES)) {
            
            stmt.setString(1, notes);
            stmt.setInt(2, scheduleId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating notes for schedule: " + scheduleId, e);
            throw e;
        }
    }
    
    @Override
    public boolean delete(int scheduleId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SCHEDULE)) {
            
            stmt.setInt(1, scheduleId);
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Schedule deleted successfully with ID: " + scheduleId);
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting schedule ID: " + scheduleId, e);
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
            LOGGER.log(Level.SEVERE, "Error getting total schedule count", e);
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
            LOGGER.log(Level.SEVERE, "Error getting schedule count by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public int getCountByStatus(Schedule.ScheduleStatus status) throws SQLException {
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
            LOGGER.log(Level.SEVERE, "Error getting schedule count by status: " + status, e);
            throw e;
        }
    }
    
    @Override
    public int getCountByShiftType(Schedule.ShiftType shiftType) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_SHIFT_TYPE)) {
            
            stmt.setString(1, shiftType.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting schedule count by shift type: " + shiftType, e);
            throw e;
        }
    }
    
    @Override
    public int getActiveScheduleCount() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_ACTIVE);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting active schedule count", e);
            throw e;
        }
    }
    
    @Override
    public int getActiveScheduleCountByAgent(int agentId) throws SQLException {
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
            LOGGER.log(Level.SEVERE, "Error getting active schedule count by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> searchSchedules(String searchTerm) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        String searchPattern = "%" + searchTerm + "%";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SEARCH_SCHEDULES)) {
            
            stmt.setString(1, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching schedules with term: " + searchTerm, e);
            throw e;
        }
    }
    
    @Override
    public List<Schedule> findWithPagination(int offset, int limit) throws SQLException {
        List<Schedule> schedules = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_WITH_PAGINATION)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    schedules.add(mapResultSetToSchedule(rs));
                }
            }
            
            return schedules;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding schedules with pagination", e);
            throw e;
        }
    }
    
    @Override
    public boolean isAgentAvailable(int agentId, LocalDateTime dateTime) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CHECK_AGENT_AVAILABILITY)) {
            
            stmt.setInt(1, agentId);
            stmt.setTimestamp(2, Timestamp.valueOf(dateTime));
            stmt.setTimestamp(3, Timestamp.valueOf(dateTime));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0; // Available if no conflicting schedules
                }
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking agent availability: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public double getTotalScheduledHours(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(TOTAL_SCHEDULED_HOURS)) {
            
            stmt.setInt(1, agentId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
                return 0.0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting total scheduled hours for agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public ScheduleStatistics getScheduleStatistics(LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SCHEDULE_STATISTICS)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new ScheduleStatistics(
                        rs.getInt("total_schedules"),
                        rs.getInt("scheduled_count"),
                        rs.getInt("in_progress_count"),
                        rs.getInt("completed_count"),
                        rs.getInt("cancelled_count"),
                        rs.getDouble("total_hours"),
                        rs.getDouble("avg_hours")
                    );
                }
                return new ScheduleStatistics(0, 0, 0, 0, 0, 0.0, 0.0);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting schedule statistics", e);
            throw e;
        }
    }
    
    /**
     * Maps ResultSet to Schedule object
     * @param rs ResultSet containing schedule data
     * @return Schedule object
     * @throws SQLException if mapping fails
     */
    private Schedule mapResultSetToSchedule(ResultSet rs) throws SQLException {
        Schedule schedule = new Schedule();
        
        schedule.setScheduleId(rs.getInt("schedule_id"));
        schedule.setAgentId(rs.getInt("agent_id"));
        
        Date shiftDate = rs.getDate("shift_date");
        if (shiftDate != null) {
            schedule.setShiftDate(shiftDate.toLocalDate());
        }
        
        schedule.setShiftType(Schedule.ShiftType.valueOf(rs.getString("shift_type")));
        
        Time startTime = rs.getTime("start_time");
        if (startTime != null) {
            schedule.setStartTime(startTime.toLocalTime());
        }
        
        Time endTime = rs.getTime("end_time");
        if (endTime != null) {
            schedule.setEndTime(endTime.toLocalTime());
        }
        
        schedule.setStatus(Schedule.ScheduleStatus.valueOf(rs.getString("status")));
        schedule.setNotes(rs.getString("notes"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            schedule.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            schedule.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return schedule;
    }
}