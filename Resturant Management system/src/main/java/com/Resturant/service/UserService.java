package com.Resturant.service;

import com.Resturant.model.User;
import java.util.List;

/**
 * User Service Interface
 * Defines all user-related business operations
 */
public interface UserService {
    
    // ========== Authentication Methods ==========
    
    /**
     * Authenticate user with email and password
     * @param email user email
     * @param password user password
     * @return User object if authenticated, null otherwise
     */
    User authenticateUser(String email, String password);
    
    /**
     * Register a new user
     * @param user User object to register
     * @return true if registration successful
     */
    boolean registerUser(User user);
    
    /**
     * Check if email already exists
     * @param email email to check
     * @return true if email exists
     */
    boolean isEmailExists(String email);
    
    // ========== User Management Methods ==========
    
    /**
     * Get user by ID
     * @param userId user ID
     * @return User object
     */
    User getUserById(int userId);
    
    /**
     * Get user by email
     * @param email user email
     * @return User object
     */
    User getUserByEmail(String email);
    
    /**
     * Get all users
     * @return List of all users
     */
    List<User> getAllUsers();
    
    /**
     * Update user profile
     * @param user User with updated information
     * @return true if update successful
     */
    boolean updateUserProfile(User user);
    
    /**
     * Delete user by ID
     * @param userId user ID
     * @return true if deletion successful
     */
    boolean deleteUser(int userId);
    
    // ========== Password Management Methods ==========
    
    /**
     * Change user password
     * @param email user email
     * @param oldPassword current password
     * @param newPassword new password
     * @return true if password changed successfully
     */
    boolean changePassword(String email, String oldPassword, String newPassword);
    
    /**
     * Reset user password (admin only)
     * @param email user email
     * @param newPassword new password
     * @return true if reset successful
     */
    boolean resetPassword(String email, String newPassword);
    
    // ========== Account Lock/Unlock Methods ==========
    
    /**
     * Lock user account
     * @param email user email
     * @return true if lock successful
     */
    boolean lockUserAccount(String email);
    
    /**
     * Unlock user account
     * @param email user email
     * @return true if unlock successful
     */
    boolean unlockUserAccount(String email);
    
    /**
     * Check if account is locked
     * @param email user email
     * @return true if account is locked
     */
    boolean isAccountLocked(String email);
    
    /**
     * Increment failed login attempts
     * @param email user email
     */
    void incrementFailedAttempts(String email);
    
    /**
     * Reset failed login attempts
     * @param email user email
     */
    void resetFailedAttempts(String email);
    
    /**
     * Get remaining login attempts
     * @param email user email
     * @return number of attempts remaining
     */
    int getRemainingAttempts(String email);
    
    // ========== Statistics Methods ==========
    
    /**
     * Get total number of users
     * @return total user count
     */
    int getTotalUserCount();
    
    /**
     * Get user count by role
     * @param role user role (admin/customer)
     * @return count of users with specified role
     */
    int getUserCountByRole(String role);
    
    /**
     * Get locked users count
     * @return number of locked accounts
     */
    int getLockedUsersCount();
}