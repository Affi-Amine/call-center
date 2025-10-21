package com.ccms.service;

import com.ccms.model.dao.UserDAO;
import com.ccms.model.dao.impl.UserDAOImpl;
import com.ccms.model.entities.User;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Authentication service for handling user login, logout, and session management
 * Provides secure password hashing with BCrypt and session tracking
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class AuthenticationService {
    
    private static final Logger LOGGER = Logger.getLogger(AuthenticationService.class.getName());
    private static AuthenticationService instance;
    
    private final UserDAO userDAO;
    private final ConcurrentHashMap<String, UserSession> activeSessions;
    private final int SESSION_TIMEOUT_MINUTES = 30;
    
    /**
     * Private constructor for singleton pattern
     */
    private AuthenticationService() {
        this.userDAO = new UserDAOImpl();
        this.activeSessions = new ConcurrentHashMap<>();
        
        // Start session cleanup thread
        startSessionCleanupThread();
    }
    
    /**
     * Gets the singleton instance of AuthenticationService
     * @return AuthenticationService instance
     */
    public static synchronized AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }
    
    /**
     * Authenticates a user with username and password
     * @param username User's username
     * @param password User's plain text password
     * @return AuthenticationResult containing success status and user info
     */
    public AuthenticationResult authenticate(String username, String password) {
        try {
            // Input validation
            if (username == null || username.trim().isEmpty()) {
                return new AuthenticationResult(false, "Username cannot be empty", null, null);
            }
            
            if (password == null || password.isEmpty()) {
                return new AuthenticationResult(false, "Password cannot be empty", null, null);
            }
            
            // Find user by username
            Optional<User> userOptional = userDAO.findByUsername(username.trim());
            
            if (!userOptional.isPresent()) {
                LOGGER.warning("Authentication failed: User not found - " + username);
                return new AuthenticationResult(false, "Invalid username or password", null, null);
            }
            
            User user = userOptional.get();
            
            // Check if user is active
            if (!user.isActive()) {
                LOGGER.warning("Authentication failed: User account is inactive - " + username);
                return new AuthenticationResult(false, "Account is inactive. Please contact administrator.", null, null);
            }
            
            // Verify password
            if (!verifyPassword(password, user.getPasswordHash())) {
                LOGGER.warning("Authentication failed: Invalid password - " + username);
                return new AuthenticationResult(false, "Invalid username or password", null, null);
            }
            
            // Update last login
            user.setLastLogin(LocalDateTime.now());
            userDAO.update(user);
            
            // Create session
            String sessionId = createSession(user);
            
            LOGGER.info("User authenticated successfully: " + username);
            return new AuthenticationResult(true, "Authentication successful", user, sessionId);
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during authentication for user: " + username, e);
            return new AuthenticationResult(false, "System error. Please try again later.", null, null);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during authentication for user: " + username, e);
            return new AuthenticationResult(false, "System error. Please try again later.", null, null);
        }
    }
    
    /**
     * Creates a new user account with encrypted password
     * @param user User object with plain text password
     * @param plainPassword Plain text password to encrypt
     * @return true if user was created successfully
     */
    public boolean createUser(User user, String plainPassword) {
        try {
            // Validate input
            if (user == null || plainPassword == null || plainPassword.isEmpty()) {
                return false;
            }
            
            // Check if username already exists
            if (userDAO.existsByUsername(user.getUsername())) {
                LOGGER.warning("User creation failed: Username already exists - " + user.getUsername());
                return false;
            }
            
            // Check if email already exists
            if (userDAO.existsByEmail(user.getEmail())) {
                LOGGER.warning("User creation failed: Email already exists - " + user.getEmail());
                return false;
            }
            
            // Hash password
            String hashedPassword = hashPassword(plainPassword);
            user.setPasswordHash(hashedPassword);
            
            // Set creation time
            user.setCreatedAt(LocalDateTime.now());
            user.setActive(true);
            
            // Create user
            int userId = userDAO.create(user);
            
            if (userId > 0) {
                LOGGER.info("User created successfully: " + user.getUsername());
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during user creation", e);
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during user creation", e);
            return false;
        }
    }
    
    /**
     * Changes a user's password
     * @param userId User ID
     * @param currentPassword Current plain text password
     * @param newPassword New plain text password
     * @return true if password was changed successfully
     */
    public boolean changePassword(int userId, String currentPassword, String newPassword) {
        try {
            // Validate input
            if (currentPassword == null || newPassword == null || 
                currentPassword.isEmpty() || newPassword.isEmpty()) {
                return false;
            }
            
            // Find user
            Optional<User> userOptional = userDAO.findById(userId);
            if (!userOptional.isPresent()) {
                return false;
            }
            
            User user = userOptional.get();
            
            // Verify current password
            if (!verifyPassword(currentPassword, user.getPasswordHash())) {
                LOGGER.warning("Password change failed: Invalid current password for user ID: " + userId);
                return false;
            }
            
            // Hash new password
            String hashedNewPassword = hashPassword(newPassword);
            
            // Update password
            boolean success = userDAO.updatePassword(userId, hashedNewPassword);
            
            if (success) {
                LOGGER.info("Password changed successfully for user ID: " + userId);
                
                // Invalidate all sessions for this user
                invalidateUserSessions(userId);
            }
            
            return success;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during password change for user ID: " + userId, e);
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during password change for user ID: " + userId, e);
            return false;
        }
    }
    
    /**
     * Validates a session and returns the associated user
     * @param sessionId Session ID to validate
     * @return User if session is valid, null otherwise
     */
    public User validateSession(String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) {
            return null;
        }
        
        UserSession session = activeSessions.get(sessionId);
        
        if (session == null) {
            return null;
        }
        
        // Check if session has expired
        if (session.isExpired()) {
            activeSessions.remove(sessionId);
            LOGGER.info("Session expired and removed: " + sessionId);
            return null;
        }
        
        // Update last activity
        session.updateLastActivity();
        
        return session.getUser();
    }
    
    /**
     * Logs out a user by invalidating their session
     * @param sessionId Session ID to invalidate
     * @return true if logout was successful
     */
    public boolean logout(String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) {
            return false;
        }
        
        UserSession session = activeSessions.remove(sessionId);
        
        if (session != null) {
            LOGGER.info("User logged out successfully: " + session.getUser().getUsername());
            return true;
        }
        
        return false;
    }
    
    /**
     * Gets the current user for a session
     * @param sessionId Session ID
     * @return User if session is valid, null otherwise
     */
    public User getCurrentUser(String sessionId) {
        return validateSession(sessionId);
    }
    
    /**
     * Checks if a user has a specific role
     * @param sessionId Session ID
     * @param requiredRole Required role
     * @return true if user has the required role
     */
    public boolean hasRole(String sessionId, User.Role requiredRole) {
        User user = validateSession(sessionId);
        return user != null && user.getRole() == requiredRole;
    }
    
    /**
     * Checks if a user is an administrator
     * @param sessionId Session ID
     * @return true if user is an administrator
     */
    public boolean isAdmin(String sessionId) {
        return hasRole(sessionId, User.Role.ADMIN);
    }
    
    /**
     * Checks if a user is a supervisor
     * @param sessionId Session ID
     * @return true if user is a supervisor
     */
    public boolean isSupervisor(String sessionId) {
        return hasRole(sessionId, User.Role.SUPERVISOR);
    }
    
    /**
     * Gets the number of active sessions
     * @return Number of active sessions
     */
    public int getActiveSessionCount() {
        return activeSessions.size();
    }
    
    /**
     * Invalidates all sessions for a specific user
     * @param userId User ID
     */
    public void invalidateUserSessions(int userId) {
        activeSessions.entrySet().removeIf(entry -> 
            entry.getValue().getUser().getUserId() == userId);
        LOGGER.info("All sessions invalidated for user ID: " + userId);
    }
    
    /**
     * Invalidates all active sessions
     */
    public void invalidateAllSessions() {
        int sessionCount = activeSessions.size();
        activeSessions.clear();
        LOGGER.info("All sessions invalidated. Count: " + sessionCount);
    }
    
    // Private helper methods
    
    /**
     * Hashes a plain text password using BCrypt
     * @param plainPassword Plain text password
     * @return Hashed password
     */
    private String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }
    
    /**
     * Verifies a plain text password against a hashed password
     * @param plainPassword Plain text password
     * @param hashedPassword Hashed password
     * @return true if passwords match
     */
    private boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error verifying password", e);
            return false;
        }
    }
    
    /**
     * Creates a new session for a user
     * @param user User to create session for
     * @return Session ID
     */
    private String createSession(User user) {
        String sessionId = generateSessionId();
        UserSession session = new UserSession(user, sessionId, SESSION_TIMEOUT_MINUTES);
        activeSessions.put(sessionId, session);
        return sessionId;
    }
    
    /**
     * Generates a unique session ID
     * @return Unique session ID
     */
    private String generateSessionId() {
        return java.util.UUID.randomUUID().toString();
    }
    
    /**
     * Starts a background thread to clean up expired sessions
     */
    private void startSessionCleanupThread() {
        Thread cleanupThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(300000); // Check every 5 minutes
                    cleanupExpiredSessions();
                } catch (InterruptedException e) {
                    LOGGER.info("Session cleanup thread interrupted");
                    break;
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Error in session cleanup thread", e);
                }
            }
        });
        
        cleanupThread.setDaemon(true);
        cleanupThread.setName("SessionCleanup");
        cleanupThread.start();
        
        LOGGER.info("Session cleanup thread started");
    }
    
    /**
     * Removes expired sessions from active sessions map
     */
    private void cleanupExpiredSessions() {
        int removedCount = 0;
        
        for (String sessionId : activeSessions.keySet()) {
            UserSession session = activeSessions.get(sessionId);
            if (session != null && session.isExpired()) {
                activeSessions.remove(sessionId);
                removedCount++;
            }
        }
        
        if (removedCount > 0) {
            LOGGER.info("Cleaned up " + removedCount + " expired sessions");
        }
    }
    
    /**
     * Inner class representing a user session
     */
    private static class UserSession {
        private final User user;
        private final String sessionId;
        private final LocalDateTime createdAt;
        private LocalDateTime lastActivity;
        private final int timeoutMinutes;
        
        public UserSession(User user, String sessionId, int timeoutMinutes) {
            this.user = user;
            this.sessionId = sessionId;
            this.createdAt = LocalDateTime.now();
            this.lastActivity = LocalDateTime.now();
            this.timeoutMinutes = timeoutMinutes;
        }
        
        public User getUser() {
            return user;
        }
        
        public String getSessionId() {
            return sessionId;
        }
        
        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
        
        public LocalDateTime getLastActivity() {
            return lastActivity;
        }
        
        public void updateLastActivity() {
            this.lastActivity = LocalDateTime.now();
        }
        
        public boolean isExpired() {
            return LocalDateTime.now().isAfter(lastActivity.plusMinutes(timeoutMinutes));
        }
    }
    
    /**
     * Result class for authentication operations
     */
    public static class AuthenticationResult {
        private final boolean success;
        private final String message;
        private final User user;
        private final String sessionId;
        
        public AuthenticationResult(boolean success, String message, User user, String sessionId) {
            this.success = success;
            this.message = message;
            this.user = user;
            this.sessionId = sessionId;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public User getUser() {
            return user;
        }
        
        public String getSessionId() {
            return sessionId;
        }
    }
}