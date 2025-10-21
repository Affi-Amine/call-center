package com.ccms.config.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Database configuration and connection management using HikariCP
 * Provides connection pooling for optimal performance
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class DatabaseConfig {
    private static final Logger LOGGER = Logger.getLogger(DatabaseConfig.class.getName());
    
    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/ccms_db";
    private static final String DB_USERNAME = "ccms_user";
    private static final String DB_PASSWORD = "ccms_password";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    private static HikariDataSource dataSource;
    
    /**
     * Initialize the database connection pool
     */
    public static void initialize() {
        try {
            HikariConfig config = new HikariConfig();
            
            // Basic connection settings
            config.setJdbcUrl(DB_URL);
            config.setUsername(DB_USERNAME);
            config.setPassword(DB_PASSWORD);
            config.setDriverClassName(DB_DRIVER);
            
            // Connection pool settings
            config.setMaximumPoolSize(20);
            config.setMinimumIdle(5);
            config.setConnectionTimeout(30000); // 30 seconds
            config.setIdleTimeout(600000); // 10 minutes
            config.setMaxLifetime(1800000); // 30 minutes
            
            // Performance and reliability settings
            config.setLeakDetectionThreshold(60000); // 1 minute
            config.setConnectionTestQuery("SELECT 1");
            config.setAutoCommit(true);
            
            // Pool name for monitoring
            config.setPoolName("CCMS-HikariCP");
            
            // Additional MySQL specific settings
            config.addDataSourceProperty("useSSL", "false");
            config.addDataSourceProperty("allowPublicKeyRetrieval", "true");
            config.addDataSourceProperty("serverTimezone", "UTC");
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            
            dataSource = new HikariDataSource(config);
            
            LOGGER.info("Database connection pool initialized successfully");
            
            // Test the connection
            testConnection();
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize database connection pool", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }
    
    /**
     * Get a connection from the pool
     * @return Database connection
     * @throws SQLException if connection cannot be obtained
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("Database not initialized. Call initialize() first.");
        }
        return dataSource.getConnection();
    }
    
    /**
     * Test database connectivity
     */
    private static void testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                LOGGER.info("Database connection test successful");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database connection test failed", e);
            throw new RuntimeException("Database connection test failed", e);
        }
    }
    
    /**
     * Close the data source and all connections
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            LOGGER.info("Database connection pool shutdown completed");
        }
    }
    
    /**
     * Get connection pool statistics
     * @return Pool statistics as string
     */
    public static String getPoolStats() {
        if (dataSource != null) {
            return String.format(
                "Pool Stats - Active: %d, Idle: %d, Total: %d, Waiting: %d",
                dataSource.getHikariPoolMXBean().getActiveConnections(),
                dataSource.getHikariPoolMXBean().getIdleConnections(),
                dataSource.getHikariPoolMXBean().getTotalConnections(),
                dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection()
            );
        }
        return "Pool not initialized";
    }
}