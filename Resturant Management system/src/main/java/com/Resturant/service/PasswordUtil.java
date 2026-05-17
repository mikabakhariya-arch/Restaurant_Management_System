package com.Resturant.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
    
    // For SHA-256 hashing (store in database)
    private static final String HASH_ALGORITHM = "SHA-256";
    
    // For BCrypt (more secure - recommended)
    // You'll need to add BCrypt library: https://mvnrepository.com/artifact/org.mindrot/jbcrypt
    // Or use this built-in alternative
    
    /**
     * Hash a password using SHA-256 with salt
     */
    public static String hashPasswordSHA256(String password, String salt) {
        try {
            String saltedPassword = password + salt;
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hash = md.digest(saltedPassword.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }
    
    /**
     * Generate a random salt
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    /**
     * Verify password against stored hash
     */
    public static boolean verifyPasswordSHA256(String plainPassword, String storedHash, String salt) {
        String computedHash = hashPasswordSHA256(plainPassword, salt);
        return computedHash.equals(storedHash);
    }
    
    /**
     * Simple MD5 hashing (less secure - for legacy systems)
     */
    public static String hashPasswordMD5(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 hashing failed", e);
        }
    }
    
    /**
     * Check if password meets security requirements
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }
        
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
    
    /**
     * Generate a temporary random password
     */
    public static String generateTempPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        
        for (int i = 0; i < 10; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return password.toString();
    }
    
    /**
     * One-way hash for storing passwords (combined method)
     * Returns: "salt:hash" format
     */
    public static String encryptPassword(String plainPassword) {
        String salt = generateSalt();
        String hash = hashPasswordSHA256(plainPassword, salt);
        return salt + ":" + hash;
    }
    
    /**
     * Verify encrypted password (for salt:hash format)
     */
    public static boolean verifyEncryptedPassword(String plainPassword, String encryptedPassword) {
        String[] parts = encryptedPassword.split(":");
        if (parts.length != 2) {
            return false;
        }
        String salt = parts[0];
        String storedHash = parts[1];
        String computedHash = hashPasswordSHA256(plainPassword, salt);
        return computedHash.equals(storedHash);
    }

	public static boolean validatePasswordStrength(String newPassword) {
		// TODO Auto-generated method stub
		return false;
	}
}