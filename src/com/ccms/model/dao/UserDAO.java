package com.ccms.model.dao;

import com.ccms.model.entities.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for User entity
 * Defines CRUD operations and custom queries for users
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public interface UserDAO {
    
    /**
     * Create a new user in the database
     * @param user User object to create
     * @return Generated user ID
     * @throws SQLException if database operation fails
     */
    int create(User user) throws SQLException;
    
    /**
     * Find user by ID
     * @param userId User ID to search for
     * @return Optional containing user if found, empty otherwise
     * @throws SQLException if database operation fails
     */
    Optional<User> findById(int userId) throws SQLException;
    
    /**
     * Find user by username
     * @param username Username to search for
     * @return Optional containing user if found, empty otherwise
     * @throws SQLException if database operation fails
     */
    Optional<User> findByUsername(String username) throws SQLException;
    
    /**
     * Find user by email
     * @param email Email to search for
     * @return Optional containing user if found, empty otherwise
     * @throws SQLException if database operation fails
     */
    Optional<User> findByEmail(String email) throws SQLException;
    
    /**
     * Get all users
     * @return List of all users
     * @throws SQLException if database operation fails
     */
    List<User> findAll() throws SQLException;
    
    /**
     * Get users by role
     * @param role User role to filter by
     * @return List of users with specified role
     * @throws SQLException if database operation fails
     */
    List<User> findByRole(User.Role role) throws SQLException;
    
    /**
     * Get active users only
     * @return List of active users
     * @throws SQLException if database operation fails
     */
    List<User> findActiveUsers() throws SQLException;
    
    /**
     * Update existing user
     * @param user User object with updated data
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean update(User user) throws SQLException;
    
    /**
     * Update user password
     * @param userId User ID
     * @param newPasswordHash New password hash
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updatePassword(int userId, String newPasswordHash) throws SQLException;
    
    /**
     * Activate or deactivate user
     * @param userId User ID
     * @param isActive New active status
     * @return true if update was successful
     * @throws SQLException if database operation fails
     */
    boolean updateActiveStatus(int userId, boolean isActive) throws SQLException;
    
    /**
     * Delete user by ID
     * @param userId User ID to delete
     * @return true if deletion was successful
     * @throws SQLException if database operation fails
     */
    boolean delete(int userId) throws SQLException;
    
    /**
     * Check if username exists
     * @param username Username to check
     * @return true if username exists
     * @throws SQLException if database operation fails
     */
    boolean existsByUsername(String username) throws SQLException;
    
    /**
     * Check if email exists
     * @param email Email to check
     * @return true if email exists
     * @throws SQLException if database operation fails
     */
    boolean existsByEmail(String email) throws SQLException;
    
    /**
     * Get total count of users
     * @return Total number of users
     * @throws SQLException if database operation fails
     */
    int getTotalCount() throws SQLException;
    
    /**
     * Get count of users by role
     * @param role User role
     * @return Number of users with specified role
     * @throws SQLException if database operation fails
     */
    int getCountByRole(User.Role role) throws SQLException;
    
    /**
     * Get count of active users
     * @return Number of active users
     * @throws SQLException if database operation fails
     */
    int getActiveUserCount() throws SQLException;
    
    /**
     * Search users by name or username
     * @param searchTerm Search term to match against name or username
     * @return List of matching users
     * @throws SQLException if database operation fails
     */
    List<User> searchUsers(String searchTerm) throws SQLException;
    
    /**
     * Get users with pagination
     * @param offset Starting offset
     * @param limit Maximum number of records
     * @return List of users within the specified range
     * @throws SQLException if database operation fails
     */
    List<User> findWithPagination(int offset, int limit) throws SQLException;
    
    /**
     * Validate user credentials
     * @param username Username
     * @param passwordHash Password hash to validate
     * @return Optional containing user if credentials are valid
     * @throws SQLException if database operation fails
     */
    Optional<User> validateCredentials(String username, String passwordHash) throws SQLException;
}