package com.ccms.utils;

import com.ccms.model.entities.User;
import com.ccms.service.AuthenticationService;

/**
 * Session manager utility class for handling user sessions across the application
 * Provides a centralized way to manage current user sessions and authentication state
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class SessionManager {
    
    private static SessionManager instance;
    private String currentSessionId;
    private User currentUser;
    private final AuthenticationService authService;
    
    /**
     * Private constructor for singleton pattern
     */
    private SessionManager() {
        this.authService = AuthenticationService.getInstance();
    }
    
    /**
     * Gets the singleton instance of SessionManager
     * @return SessionManager instance
     */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    /**
     * Sets the current session after successful login
     * @param sessionId Session ID from authentication
     * @param user Authenticated user
     */
    public void setCurrentSession(String sessionId, User user) {
        this.currentSessionId = sessionId;
        this.currentUser = user;
    }
    
    /**
     * Gets the current session ID
     * @return Current session ID or null if not logged in
     */
    public String getCurrentSessionId() {
        return currentSessionId;
    }
    
    /**
     * Gets the current logged-in user
     * @return Current user or null if not logged in
     */
    public User getCurrentUser() {
        // Validate session before returning user
        if (currentSessionId != null) {
            User validatedUser = authService.validateSession(currentSessionId);
            if (validatedUser != null) {
                this.currentUser = validatedUser; // Update with latest user data
                return validatedUser;
            } else {
                // Session is invalid, clear local session
                clearSession();
            }
        }
        return null;
    }
    
    /**
     * Checks if a user is currently logged in
     * @return true if user is logged in with valid session
     */
    public boolean isLoggedIn() {
        return getCurrentUser() != null;
    }
    
    /**
     * Checks if the current user has administrator privileges
     * @return true if current user is an administrator
     */
    public boolean isCurrentUserAdmin() {
        User user = getCurrentUser();
        return user != null && user.getRole() == User.Role.ADMIN;
    }
    
    /**
     * Checks if the current user has supervisor privileges
     * @return true if current user is a supervisor
     */
    public boolean isCurrentUserSupervisor() {
        User user = getCurrentUser();
        return user != null && user.getRole() == User.Role.SUPERVISOR;
    }
    
    /**
     * Checks if the current user has agent role
     * @return true if current user is an agent
     */
    public boolean isCurrentUserAgent() {
        User user = getCurrentUser();
        return user != null && user.getRole() == User.Role.AGENT;
    }
    
    /**
     * Checks if the current user has a specific role
     * @param role Role to check
     * @return true if current user has the specified role
     */
    public boolean hasRole(User.Role role) {
        User user = getCurrentUser();
        return user != null && user.getRole() == role;
    }
    
    /**
     * Gets the current user's ID
     * @return User ID or -1 if not logged in
     */
    public int getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getUserId() : -1;
    }
    
    /**
     * Gets the current user's username
     * @return Username or null if not logged in
     */
    public String getCurrentUsername() {
        User user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }
    
    /**
     * Gets the current user's full name
     * @return Full name or null if not logged in
     */
    public String getCurrentUserFullName() {
        User user = getCurrentUser();
        return user != null ? user.getFullName() : null;
    }
    
    /**
     * Gets the current user's role as a string
     * @return Role name or null if not logged in
     */
    public String getCurrentUserRole() {
        User user = getCurrentUser();
        return user != null ? user.getRole().toString() : null;
    }
    
    /**
     * Logs out the current user
     * @return true if logout was successful
     */
    public boolean logout() {
        boolean success = false;
        
        if (currentSessionId != null) {
            success = authService.logout(currentSessionId);
        }
        
        // Clear local session regardless of logout result
        clearSession();
        
        return success;
    }
    
    /**
     * Clears the current session data
     */
    public void clearSession() {
        this.currentSessionId = null;
        this.currentUser = null;
    }
    
    /**
     * Refreshes the current user data from the database
     * @return Updated user or null if session is invalid
     */
    public User refreshCurrentUser() {
        if (currentSessionId != null) {
            User refreshedUser = authService.validateSession(currentSessionId);
            if (refreshedUser != null) {
                this.currentUser = refreshedUser;
                return refreshedUser;
            } else {
                clearSession();
            }
        }
        return null;
    }
    
    /**
     * Checks if the current session is still valid
     * @return true if session is valid
     */
    public boolean isSessionValid() {
        if (currentSessionId == null) {
            return false;
        }
        
        User validatedUser = authService.validateSession(currentSessionId);
        if (validatedUser == null) {
            clearSession();
            return false;
        }
        
        return true;
    }
    
    /**
     * Gets the authentication service instance
     * @return AuthenticationService instance
     */
    public AuthenticationService getAuthService() {
        return authService;
    }
    
    /**
     * Checks if the current user can access admin features
     * @return true if user has admin or supervisor privileges
     */
    public boolean canAccessAdminFeatures() {
        return isCurrentUserAdmin() || isCurrentUserSupervisor();
    }
    
    /**
     * Checks if the current user can manage other users
     * @return true if user has admin privileges
     */
    public boolean canManageUsers() {
        return isCurrentUserAdmin();
    }
    
    /**
     * Checks if the current user can view reports
     * @return true if user has admin or supervisor privileges
     */
    public boolean canViewReports() {
        return isCurrentUserAdmin() || isCurrentUserSupervisor();
    }
    
    /**
     * Checks if the current user can manage agents
     * @return true if user has admin or supervisor privileges
     */
    public boolean canManageAgents() {
        return isCurrentUserAdmin() || isCurrentUserSupervisor();
    }
    
    /**
     * Gets a display-friendly string for the current user
     * @return User display string or "Not logged in"
     */
    public String getCurrentUserDisplayString() {
        User user = getCurrentUser();
        if (user != null) {
            return String.format("%s (%s)", user.getFullName(), user.getRole().toString());
        }
        return "Not logged in";
    }
    
    /**
     * Validates that a user is logged in and throws exception if not
     * @throws IllegalStateException if no user is logged in
     */
    public void requireLogin() throws IllegalStateException {
        if (!isLoggedIn()) {
            throw new IllegalStateException("User must be logged in to perform this operation");
        }
    }
    
    /**
     * Validates that the current user has admin privileges
     * @throws IllegalStateException if user is not an admin
     */
    public void requireAdmin() throws IllegalStateException {
        requireLogin();
        if (!isCurrentUserAdmin()) {
            throw new IllegalStateException("Administrator privileges required for this operation");
        }
    }
    
    /**
     * Validates that the current user has supervisor or admin privileges
     * @throws IllegalStateException if user doesn't have required privileges
     */
    public void requireSupervisorOrAdmin() throws IllegalStateException {
        requireLogin();
        if (!canAccessAdminFeatures()) {
            throw new IllegalStateException("Supervisor or Administrator privileges required for this operation");
        }
    }
    
    /**
     * Validates that the current user has a specific role
     * @param requiredRole Required role
     * @throws IllegalStateException if user doesn't have the required role
     */
    public void requireRole(User.Role requiredRole) throws IllegalStateException {
        requireLogin();
        if (!hasRole(requiredRole)) {
            throw new IllegalStateException(requiredRole + " role required for this operation");
        }
    }
}