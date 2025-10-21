package com.ccms.model.entities;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * User entity representing system users (agents and administrators)
 * Maps to the 'users' table in the database
 * 
 * @author CCMS Development Team
 * @version 1.0
 */
public class User {
    
    // User roles enumeration
    public enum Role {
        AGENT, SUPERVISOR, ADMIN
    }
    
    private int userId;
    private String username;
    private String passwordHash;
    private String email;
    private Role role;
    private String firstName;
    private String lastName;
    private String phone;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLogin;
    
    // Default constructor
    public User() {
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Constructor with essential fields
    public User(String username, String passwordHash, String email, Role role, 
                String firstName, String lastName) {
        this();
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
    }
    
    // Full constructor
    public User(int userId, String username, String passwordHash, String email, 
                Role role, String firstName, String lastName, String phone, 
                boolean isActive, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Role getRole() {
        return role;
    }
    
    public void setRole(Role role) {
        this.role = role;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public LocalDateTime getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    // Utility methods
    
    /**
     * Get full name of the user
     * @return First name + Last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Check if user is an administrator
     * @return true if user role is ADMIN
     */
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
    
    /**
     * Check if user is an agent
     * @return true if user role is AGENT
     */
    public boolean isAgent() {
        return role == Role.AGENT;
    }
    
    /**
     * Validate user data
     * @return true if all required fields are valid
     */
    public boolean isValid() {
        return username != null && !username.trim().isEmpty() &&
               passwordHash != null && !passwordHash.trim().isEmpty() &&
               email != null && !email.trim().isEmpty() &&
               role != null &&
               firstName != null && !firstName.trim().isEmpty() &&
               lastName != null && !lastName.trim().isEmpty();
    }
    
    /**
     * Update the updatedAt timestamp
     */
    public void touch() {
        this.updatedAt = LocalDateTime.now();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return userId == user.userId &&
               Objects.equals(username, user.username) &&
               Objects.equals(email, user.email);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(userId, username, email);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", isActive=" + isActive +
                '}';
    }
    
    /**
     * Create a copy of this user without sensitive information
     * @return User object without password hash
     */
    public User toSafeUser() {
        User safeUser = new User();
        safeUser.setUserId(this.userId);
        safeUser.setUsername(this.username);
        safeUser.setEmail(this.email);
        safeUser.setRole(this.role);
        safeUser.setFirstName(this.firstName);
        safeUser.setLastName(this.lastName);
        safeUser.setPhone(this.phone);
        safeUser.setActive(this.isActive);
        safeUser.setCreatedAt(this.createdAt);
        safeUser.setUpdatedAt(this.updatedAt);
        // Intentionally exclude passwordHash
        return safeUser;
    }
}