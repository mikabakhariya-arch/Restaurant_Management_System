package com.Resturant.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.Resturant.config.AppConfig;
import com.Resturant.config.DbConfig;
import com.Resturant.model.User;

/**
 * User Service Implementation
 * Implements all user-related business operations
 */
public class UserServiceImpl implements UserService {
    
    // ========== Authentication Methods ==========
    
    @Override
    public User authenticateUser(String email, String password) {
        String sql = "SELECT user_id, full_name, email, password, role, account_locked, failed_attempts, lock_time FROM users WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // Check if account is locked
                boolean isLocked = rs.getBoolean("account_locked");
                if (isLocked) {
                    Timestamp lockTime = rs.getTimestamp("lock_time");
                    if (lockTime != null) {
                        long minutesLocked = (System.currentTimeMillis() - lockTime.getTime()) / (60 * 1000);
                        if (minutesLocked >= AppConfig.ACCOUNT_LOCK_MINUTES) {
                            unlockUserAccount(email);
                        } else {
                            return null;
                        }
                    }
                }
                
                String dbPassword = rs.getString("password");
                String hashedPassword = PasswordUtil.hashPasswordMD5(password);
                
                if (dbPassword.equals(hashedPassword)) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setAccountLocked(rs.getBoolean("account_locked"));
                    user.setFailedAttempts(rs.getInt("failed_attempts"));
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public boolean registerUser(User user) {
        if (user == null) return false;
        
        // Validate email
        if (!EmailValidator.isValidEmail(user.getEmail())) return false;
        
        // Validate password strength
        if (!PasswordUtil.validatePasswordStrength(user.getPassword())) return false;
        
        // Check if email already exists
        if (isEmailExists(user.getEmail())) return false;
        
        String sql = "INSERT INTO users (full_name, email, password, role, account_locked, failed_attempts) VALUES (?, ?, ?, ?, ?, ?)";
        String hashedPassword = PasswordUtil.hashPasswordMD5(user.getPassword());
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, hashedPassword);
            pstmt.setString(4, user.getRole() != null ? user.getRole() : "customer");
            pstmt.setBoolean(5, false);
            pstmt.setInt(6, 0);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean isEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // ========== User Management Methods ==========
    
    @Override
    public User getUserById(int userId) {
        String sql = "SELECT user_id, full_name, email, role, account_locked, failed_attempts, created_at FROM users WHERE user_id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setAccountLocked(rs.getBoolean("account_locked"));
                user.setFailedAttempts(rs.getInt("failed_attempts"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public User getUserByEmail(String email) {
        String sql = "SELECT user_id, full_name, email, role, account_locked, failed_attempts, created_at FROM users WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setAccountLocked(rs.getBoolean("account_locked"));
                user.setFailedAttempts(rs.getInt("failed_attempts"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, full_name, email, role, account_locked, failed_attempts, created_at FROM users ORDER BY user_id DESC";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setAccountLocked(rs.getBoolean("account_locked"));
                user.setFailedAttempts(rs.getInt("failed_attempts"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }
    
    @Override
    public boolean updateUserProfile(User user) {
        String sql = "UPDATE users SET full_name = ? WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getEmail());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ========== Password Management Methods ==========
    
    @Override
    public boolean changePassword(String email, String oldPassword, String newPassword) {
        User user = authenticateUser(email, oldPassword);
        if (user == null) return false;
        if (!PasswordUtil.validatePasswordStrength(newPassword)) return false;
        return resetPassword(email, newPassword);
    }
    
    @Override
    public boolean resetPassword(String email, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE email = ?";
        String hashedPassword = PasswordUtil.hashPasswordMD5(newPassword);
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, hashedPassword);
            pstmt.setString(2, email);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ========== Account Lock/Unlock Methods ==========
    
    @Override
    public boolean lockUserAccount(String email) {
        String sql = "UPDATE users SET account_locked = true, lock_time = CURRENT_TIMESTAMP WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean unlockUserAccount(String email) {
        String sql = "UPDATE users SET account_locked = false, failed_attempts = 0, lock_time = NULL WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean isAccountLocked(String email) {
        String sql = "SELECT account_locked, lock_time FROM users WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                boolean isLocked = rs.getBoolean("account_locked");
                if (isLocked) {
                    Timestamp lockTime = rs.getTimestamp("lock_time");
                    if (lockTime != null) {
                        long minutesLocked = (System.currentTimeMillis() - lockTime.getTime()) / (60 * 1000);
                        if (minutesLocked >= AppConfig.ACCOUNT_LOCK_MINUTES) {
                            unlockUserAccount(email);
                            return false;
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    @Override
    public void incrementFailedAttempts(String email) {
        String sql = "UPDATE users SET failed_attempts = failed_attempts + 1 WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            pstmt.executeUpdate();
            
            // Check if needs to be locked
            String checkSql = "SELECT failed_attempts FROM users WHERE email = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, email);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt("failed_attempts") >= AppConfig.MAX_LOGIN_ATTEMPTS) {
                    lockUserAccount(email);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void resetFailedAttempts(String email) {
        String sql = "UPDATE users SET failed_attempts = 0 WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public int getRemainingAttempts(String email) {
        String sql = "SELECT failed_attempts FROM users WHERE email = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int attempts = rs.getInt("failed_attempts");
                return Math.max(0, AppConfig.MAX_LOGIN_ATTEMPTS - attempts);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return AppConfig.MAX_LOGIN_ATTEMPTS;
    }
    
    // ========== Statistics Methods ==========
    
    @Override
    public int getTotalUserCount() {
        String sql = "SELECT COUNT(*) FROM users";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    @Override
    public int getUserCountByRole(String role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, role);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    @Override
    public int getLockedUsersCount() {
        String sql = "SELECT COUNT(*) FROM users WHERE account_locked = 1";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}