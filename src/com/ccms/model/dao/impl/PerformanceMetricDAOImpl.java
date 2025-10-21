package com.ccms.model.dao.impl;

import com.ccms.config.database.DatabaseConfig;
import com.ccms.model.dao.PerformanceMetricDAO;
import com.ccms.model.entities.PerformanceMetric;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of PerformanceMetricDAO interface
 * Handles database operations for PerformanceMetric entities
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class PerformanceMetricDAOImpl implements PerformanceMetricDAO {
    
    private static final Logger LOGGER = Logger.getLogger(PerformanceMetricDAOImpl.class.getName());
    
    // SQL Queries
    private static final String INSERT_METRIC = 
        "INSERT INTO performance_metrics (agent_id, metric_date, calls_handled, avg_call_duration, " +
        "customer_satisfaction, performance_score, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_BY_ID = 
        "SELECT * FROM performance_metrics WHERE metric_id = ?";
    
    private static final String SELECT_ALL = 
        "SELECT * FROM performance_metrics ORDER BY metric_date DESC";
    
    private static final String UPDATE_METRIC = 
        "UPDATE performance_metrics SET agent_id = ?, metric_date = ?, calls_handled = ?, " +
        "avg_call_duration = ?, customer_satisfaction = ?, performance_score = ?, notes = ? WHERE metric_id = ?";
    
    private static final String DELETE_METRIC = 
        "DELETE FROM performance_metrics WHERE metric_id = ?";
    
    private static final String SELECT_BY_AGENT = 
        "SELECT * FROM performance_metrics WHERE agent_id = ? ORDER BY metric_date DESC";
    
    private static final String SELECT_BY_DATE = 
        "SELECT * FROM performance_metrics WHERE metric_date = ? ORDER BY performance_score DESC";
    
    private static final String SELECT_BY_DATE_RANGE = 
        "SELECT * FROM performance_metrics WHERE metric_date BETWEEN ? AND ? ORDER BY metric_date DESC";
    
    private static final String SELECT_BY_AGENT_AND_DATE_RANGE = 
        "SELECT * FROM performance_metrics WHERE agent_id = ? AND metric_date BETWEEN ? AND ? ORDER BY metric_date DESC";
    
    private static final String SELECT_LATEST_BY_AGENT = 
        "SELECT * FROM performance_metrics WHERE agent_id = ? ORDER BY metric_date DESC LIMIT 1";
    
    private static final String SELECT_BY_MIN_SCORE = 
        "SELECT * FROM performance_metrics WHERE performance_score >= ? ORDER BY performance_score DESC";
    
    private static final String SELECT_BY_MAX_SCORE = 
        "SELECT * FROM performance_metrics WHERE performance_score <= ? ORDER BY performance_score DESC";
    
    private static final String SELECT_BY_SCORE_RANGE = 
        "SELECT * FROM performance_metrics WHERE performance_score BETWEEN ? AND ? ORDER BY performance_score DESC";
    
    private static final String SELECT_TOP_PERFORMERS = 
        "SELECT * FROM performance_metrics WHERE metric_date BETWEEN ? AND ? " +
        "ORDER BY performance_score DESC LIMIT ?";
    
    private static final String SELECT_BOTTOM_PERFORMERS = 
        "SELECT * FROM performance_metrics WHERE metric_date BETWEEN ? AND ? " +
        "ORDER BY performance_score ASC LIMIT ?";
    
    private static final String SELECT_AVG_SCORE_BY_AGENT = 
        "SELECT AVG(performance_score) FROM performance_metrics WHERE agent_id = ? AND metric_date BETWEEN ? AND ?";
    
    private static final String SELECT_AVG_SCORE = 
        "SELECT AVG(performance_score) FROM performance_metrics WHERE metric_date BETWEEN ? AND ?";
    
    private static final String SELECT_AVG_CUSTOMER_SATISFACTION = 
        "SELECT AVG(customer_satisfaction) FROM performance_metrics WHERE metric_date BETWEEN ? AND ?";
    
    private static final String SELECT_MAX_SCORE_BY_AGENT = 
        "SELECT MAX(performance_score) FROM performance_metrics WHERE agent_id = ? AND metric_date BETWEEN ? AND ?";
    
    private static final String SELECT_MIN_SCORE_BY_AGENT = 
        "SELECT MIN(performance_score) FROM performance_metrics WHERE agent_id = ? AND metric_date BETWEEN ? AND ?";
    
    private static final String SELECT_TOTAL_CALLS_BY_AGENT = 
        "SELECT SUM(calls_handled) FROM performance_metrics WHERE agent_id = ? AND metric_date BETWEEN ? AND ?";
    
    private static final String SELECT_AVG_CALL_DURATION_BY_AGENT = 
        "SELECT AVG(avg_call_duration) FROM performance_metrics WHERE agent_id = ? AND metric_date BETWEEN ? AND ?";
    
    private static final String SELECT_AVG_CUSTOMER_SATISFACTION_BY_AGENT = 
        "SELECT AVG(customer_satisfaction) FROM performance_metrics WHERE agent_id = ? AND metric_date BETWEEN ? AND ?";
    
    private static final String COUNT_ALL = 
        "SELECT COUNT(*) FROM performance_metrics";
    
    private static final String COUNT_BY_AGENT = 
        "SELECT COUNT(*) FROM performance_metrics WHERE agent_id = ?";
    
    private static final String COUNT_BY_DATE_RANGE = 
        "SELECT COUNT(*) FROM performance_metrics WHERE metric_date BETWEEN ? AND ?";
    
    private static final String SEARCH_METRICS = 
        "SELECT * FROM performance_metrics WHERE notes LIKE ? ORDER BY metric_date DESC";
    
    private static final String SELECT_WITH_PAGINATION = 
        "SELECT * FROM performance_metrics ORDER BY metric_date DESC LIMIT ? OFFSET ?";
    
    private static final String EXISTS_BY_AGENT_AND_DATE = 
        "SELECT COUNT(*) FROM performance_metrics WHERE agent_id = ? AND metric_date = ?";
    
    private static final String UPDATE_PERFORMANCE_SCORE = 
        "UPDATE performance_metrics SET performance_score = ? WHERE metric_id = ?";
    
    private static final String UPDATE_CUSTOMER_SATISFACTION = 
        "UPDATE performance_metrics SET customer_satisfaction = ? WHERE metric_id = ?";
    
    private static final String SELECT_DEPARTMENT_PERFORMANCE = 
        "SELECT a.department, COUNT(DISTINCT pm.agent_id) as agent_count, " +
        "AVG(pm.performance_score) as avg_score, SUM(pm.calls_handled) as total_calls, " +
        "AVG(pm.avg_call_duration) as avg_duration, AVG(pm.customer_satisfaction) as avg_satisfaction " +
        "FROM performance_metrics pm JOIN agents a ON pm.agent_id = a.agent_id " +
        "WHERE pm.metric_date BETWEEN ? AND ? GROUP BY a.department";
    
    @Override
    public int create(PerformanceMetric metric) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_METRIC, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, metric.getAgentId());
            stmt.setDate(2, Date.valueOf(metric.getMetricDate()));
            stmt.setInt(3, metric.getCallsHandled());
            stmt.setDouble(4, metric.getAvgCallDuration());
            stmt.setDouble(5, metric.getCustomerSatisfaction());
            stmt.setDouble(6, metric.getPerformanceScore());
            stmt.setString(7, metric.getNotes());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating performance metric failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int metricId = generatedKeys.getInt(1);
                    metric.setMetricId(metricId);
                    LOGGER.info("Performance metric created successfully with ID: " + metricId);
                    return metricId;
                } else {
                    throw new SQLException("Creating performance metric failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating performance metric", e);
            throw e;
        }
    }
    
    @Override
    public Optional<PerformanceMetric> findById(int metricId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {
            
            stmt.setInt(1, metricId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPerformanceMetric(rs));
                }
            }
            
            return Optional.empty();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performance metric by ID: " + metricId, e);
            throw e;
        }
    }
    
    @Override
    public List<PerformanceMetric> findAll() throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                metrics.add(mapResultSetToPerformanceMetric(rs));
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding all performance metrics", e);
            throw e;
        }
        
        return metrics;
    }
    
    @Override
    public boolean update(PerformanceMetric metric) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_METRIC)) {
            
            stmt.setInt(1, metric.getAgentId());
            stmt.setDate(2, Date.valueOf(metric.getMetricDate()));
            stmt.setInt(3, metric.getCallsHandled());
            stmt.setDouble(4, metric.getAvgCallDuration());
            stmt.setDouble(5, metric.getCustomerSatisfaction());
            stmt.setDouble(6, metric.getPerformanceScore());
            stmt.setString(7, metric.getNotes());
            stmt.setInt(8, metric.getMetricId());
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Performance metric updated successfully: " + metric.getMetricId());
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating performance metric: " + metric.getMetricId(), e);
            throw e;
        }
    }
    
    @Override
    public boolean delete(int metricId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_METRIC)) {
            
            stmt.setInt(1, metricId);
            
            int affectedRows = stmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                LOGGER.info("Performance metric deleted successfully: " + metricId);
            }
            
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting performance metric: " + metricId, e);
            throw e;
        }
    }
    
    @Override
    public List<PerformanceMetric> findByAgentId(int agentId) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performance metrics by agent ID: " + agentId, e);
            throw e;
        }
        
        return metrics;
    }
    
    @Override
    public List<PerformanceMetric> findByDate(LocalDate date) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_DATE)) {
            
            stmt.setDate(1, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performance metrics by date: " + date, e);
            throw e;
        }
        
        return metrics;
    }
    
    @Override
    public List<PerformanceMetric> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_DATE_RANGE)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performance metrics by date range: " + startDate + " to " + endDate, e);
            throw e;
        }
        
        return metrics;
    }
    
    @Override
    public List<PerformanceMetric> findByAgentAndDateRange(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_AGENT_AND_DATE_RANGE)) {
            
            stmt.setInt(1, agentId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performance metrics by agent and date range", e);
            throw e;
        }
        
        return metrics;
    }
    
    @Override
    public Optional<PerformanceMetric> findLatestByAgent(int agentId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_LATEST_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPerformanceMetric(rs));
                }
            }
            
            return Optional.empty();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding latest performance metric by agent: " + agentId, e);
            throw e;
        }
    }
    
    @Override
    public List<PerformanceMetric> findByMinScore(double minScore) throws SQLException {
        return findByScoreComparison(SELECT_BY_MIN_SCORE, minScore);
    }
    
    @Override
    public List<PerformanceMetric> findByMaxScore(double maxScore) throws SQLException {
        return findByScoreComparison(SELECT_BY_MAX_SCORE, maxScore);
    }
    
    @Override
    public List<PerformanceMetric> findByScoreRange(double minScore, double maxScore) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SCORE_RANGE)) {
            
            stmt.setDouble(1, minScore);
            stmt.setDouble(2, maxScore);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performance metrics by score range", e);
            throw e;
        }
        
        return metrics;
    }
    
    @Override
    public List<PerformanceMetric> findTopPerformers(LocalDate startDate, LocalDate endDate, int limit) throws SQLException {
        return findPerformersByRank(SELECT_TOP_PERFORMERS, startDate, endDate, limit);
    }
    
    @Override
    public List<PerformanceMetric> findBottomPerformers(LocalDate startDate, LocalDate endDate, int limit) throws SQLException {
        return findPerformersByRank(SELECT_BOTTOM_PERFORMERS, startDate, endDate, limit);
    }
    
    @Override
    public double getAverageScoreByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_AVG_SCORE_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            
            return 0.0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting average score by agent", e);
            throw e;
        }
    }
    
    @Override
    public double getAverageScore(LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_AVG_SCORE)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            
            return 0.0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting average score", e);
            throw e;
        }
    }
    
    @Override
    public double getAverageCustomerSatisfaction(LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_AVG_CUSTOMER_SATISFACTION)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            
            return 0.0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting average customer satisfaction", e);
            throw e;
        }
    }
    
    @Override
    public double getMaxScoreByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        return getScoreStatByAgent(SELECT_MAX_SCORE_BY_AGENT, agentId, startDate, endDate);
    }
    
    @Override
    public double getMinScoreByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        return getScoreStatByAgent(SELECT_MIN_SCORE_BY_AGENT, agentId, startDate, endDate);
    }
    
    @Override
    public int getTotalCallsByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_TOTAL_CALLS_BY_AGENT)) {
            
            stmt.setInt(1, agentId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting total calls by agent", e);
            throw e;
        }
    }
    
    @Override
    public double getAverageCallDurationByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        return getDoubleStatByAgent(SELECT_AVG_CALL_DURATION_BY_AGENT, agentId, startDate, endDate);
    }
    
    @Override
    public double getAverageCustomerSatisfactionByAgent(int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        return getDoubleStatByAgent(SELECT_AVG_CUSTOMER_SATISFACTION_BY_AGENT, agentId, startDate, endDate);
    }
    
    @Override
    public int getTotalCount() throws SQLException {
        return getCount(COUNT_ALL);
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
            }
            
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting count by agent", e);
            throw e;
        }
    }
    
    @Override
    public int getCountByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_DATE_RANGE)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting count by date range", e);
            throw e;
        }
    }
    
    @Override
    public List<PerformanceMetric> searchMetrics(String searchTerm) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SEARCH_METRICS)) {
            
            stmt.setString(1, "%" + searchTerm + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error searching performance metrics", e);
            throw e;
        }
        
        return metrics;
    }
    
    @Override
    public List<PerformanceMetric> findWithPagination(int offset, int limit) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_WITH_PAGINATION)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performance metrics with pagination", e);
            throw e;
        }
        
        return metrics;
    }
    
    @Override
    public boolean existsByAgentAndDate(int agentId, LocalDate date) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(EXISTS_BY_AGENT_AND_DATE)) {
            
            stmt.setInt(1, agentId);
            stmt.setDate(2, Date.valueOf(date));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
            return false;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking if performance metric exists", e);
            throw e;
        }
    }
    
    @Override
    public boolean updatePerformanceScore(int metricId, double performanceScore) throws SQLException {
        return updateSingleField(UPDATE_PERFORMANCE_SCORE, performanceScore, metricId);
    }
    
    @Override
    public boolean updateCustomerSatisfaction(int metricId, double customerSatisfaction) throws SQLException {
        return updateSingleField(UPDATE_CUSTOMER_SATISFACTION, customerSatisfaction, metricId);
    }
    
    @Override
    public PerformanceTrend getPerformanceTrend(int agentId, LocalDate currentStartDate, LocalDate currentEndDate,
                                              LocalDate previousStartDate, LocalDate previousEndDate) throws SQLException {
        double currentAvgScore = getAverageScoreByAgent(agentId, currentStartDate, currentEndDate);
        double previousAvgScore = getAverageScoreByAgent(agentId, previousStartDate, previousEndDate);
        int currentTotalCalls = getTotalCallsByAgent(agentId, currentStartDate, currentEndDate);
        int previousTotalCalls = getTotalCallsByAgent(agentId, previousStartDate, previousEndDate);
        
        double scoreChange = currentAvgScore - previousAvgScore;
        double percentageChange = previousAvgScore != 0 ? (scoreChange / previousAvgScore) * 100 : 0;
        int callsChange = currentTotalCalls - previousTotalCalls;
        
        String trend;
        if (Math.abs(percentageChange) < 5) {
            trend = "STABLE";
        } else if (percentageChange > 0) {
            trend = "IMPROVING";
        } else {
            trend = "DECLINING";
        }
        
        return new PerformanceTrend(agentId, currentAvgScore, previousAvgScore, scoreChange,
                                  percentageChange, currentTotalCalls, previousTotalCalls, callsChange, trend);
    }
    
    @Override
    public List<DepartmentPerformance> getDepartmentPerformance(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<DepartmentPerformance> departmentPerformances = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_DEPARTMENT_PERFORMANCE)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String department = rs.getString("department");
                    int agentCount = rs.getInt("agent_count");
                    double avgScore = rs.getDouble("avg_score");
                    int totalCalls = rs.getInt("total_calls");
                    double avgDuration = rs.getDouble("avg_duration");
                    double avgSatisfaction = rs.getDouble("avg_satisfaction");
                    
                    // Calculate top and bottom performers (simplified)
                    int topPerformers = (int) Math.ceil(agentCount * 0.2); // Top 20%
                    int bottomPerformers = (int) Math.ceil(agentCount * 0.2); // Bottom 20%
                    
                    departmentPerformances.add(new DepartmentPerformance(
                        department, agentCount, avgScore, totalCalls, avgDuration,
                        avgSatisfaction, topPerformers, bottomPerformers
                    ));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting department performance", e);
            throw e;
        }
        
        return departmentPerformances;
    }
    
    // Helper methods
    
    private PerformanceMetric mapResultSetToPerformanceMetric(ResultSet rs) throws SQLException {
        PerformanceMetric metric = new PerformanceMetric();
        metric.setMetricId(rs.getInt("metric_id"));
        metric.setAgentId(rs.getInt("agent_id"));
        metric.setMetricDate(rs.getDate("metric_date").toLocalDate());
        metric.setCallsHandled(rs.getInt("calls_handled"));
        metric.setAvgCallDuration(rs.getDouble("avg_call_duration"));
        metric.setCustomerSatisfaction(rs.getDouble("customer_satisfaction"));
        metric.setPerformanceScore(rs.getDouble("performance_score"));
        metric.setNotes(rs.getString("notes"));
        return metric;
    }
    
    private List<PerformanceMetric> findByScoreComparison(String query, double score) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setDouble(1, score);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performance metrics by score comparison", e);
            throw e;
        }
        
        return metrics;
    }
    
    private List<PerformanceMetric> findPerformersByRank(String query, LocalDate startDate, LocalDate endDate, int limit) throws SQLException {
        List<PerformanceMetric> metrics = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            stmt.setInt(3, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    metrics.add(mapResultSetToPerformanceMetric(rs));
                }
            }
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding performers by rank", e);
            throw e;
        }
        
        return metrics;
    }
    
    private double getScoreStatByAgent(String query, int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, agentId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            
            return 0.0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting score statistic by agent", e);
            throw e;
        }
    }
    
    private double getDoubleStatByAgent(String query, int agentId, LocalDate startDate, LocalDate endDate) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, agentId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
            
            return 0.0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting double statistic by agent", e);
            throw e;
        }
    }
    
    private int getCount(String query) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
            return 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting count", e);
            throw e;
        }
    }
    
    private boolean updateSingleField(String query, double value, int metricId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setDouble(1, value);
            stmt.setInt(2, metricId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating single field for metric: " + metricId, e);
            throw e;
        }
    }
}