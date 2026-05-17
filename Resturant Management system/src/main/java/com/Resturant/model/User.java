package com.Resturant.model;

import java.sql.Timestamp;
import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int userId;
    private String fullName;
    private String email;
    private String password;
    private String role;
    private boolean accountLocked;
    private int failedAttempts;
    private Timestamp lockTime;
    private Timestamp lastLogin;
    private Timestamp createdAt;
    
    // Constructors
    public User() {}
    
    public User(String fullName, String email, String password, String role) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.accountLocked = false;
        this.failedAttempts = 0;
    }
    
    // Getters
    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public boolean isAccountLocked() { return accountLocked; }
    public int getFailedAttempts() { return failedAttempts; }
    public Timestamp getLockTime() { return lockTime; }
    public Timestamp getLastLogin() { return lastLogin; }
    public Timestamp getCreatedAt() { return createdAt; }
    
    // Setters
    public void setUserId(int userId) { this.userId = userId; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setAccountLocked(boolean accountLocked) { this.accountLocked = accountLocked; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }
    public void setLockTime(Timestamp lockTime) { this.lockTime = lockTime; }
    public void setLastLogin(Timestamp lastLogin) { this.lastLogin = lastLogin; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    // Helper methods
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }
    
    public boolean isCustomer() {
        return "customer".equalsIgnoreCase(role);
    }
}