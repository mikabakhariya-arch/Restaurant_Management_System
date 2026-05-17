package com.Resturant.service;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class EmailValidator {
    
    // RFC 5322 compliant email regex pattern
    private static final String EMAIL_PATTERN = 
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    
    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);
    
    // Common disposable email domains
    private static final String[] DISPOSABLE_DOMAINS = {
        "tempmail.com", "10minutemail.com", "throwaway.com", "guerrillamail.com",
        "mailinator.com", "yopmail.com", "spamgourmet.com", "spambox.com",
        "trashmail.com", "fakeinbox.com", "tempinbox.com", "jetable.com"
    };
    
    // Common typos in email domains
    private static final String[][] COMMON_TYPOS = {
        {"gmail.con", "gmail.com"},
        {"gmial.com", "gmail.com"},
        {"hotmal.com", "hotmail.com"},
        {"hotmail.con", "hotmail.com"},
        {"yahoo.con", "yahoo.com"},
        {"yhoo.com", "yahoo.com"},
        {"outlok.com", "outlook.com"},
        {"outlook.con", "outlook.com"}
    };
    
    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        email = email.trim();
        
        // Check length limits (max 254 characters for email)
        if (email.length() > 254) {
            return false;
        }
        
        // Check pattern
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }
    
    /**
     * Validate email with additional checks
     */
    public static boolean isEmailValidStrict(String email) {
        if (!isValidEmail(email)) {
            return false;
        }
        
        email = email.toLowerCase().trim();
        
        // Check for consecutive dots
        if (email.contains("..")) {
            return false;
        }
        
        // Check if starts or ends with dot
        if (email.startsWith(".") || email.endsWith(".")) {
            return false;
        }
        
        // Check local part length (before @)
        String[] parts = email.split("@");
        if (parts.length != 2) {
            return false;
        }
        
        String localPart = parts[0];
        String domain = parts[1];
        
        // Local part should not exceed 64 characters
        if (localPart.length() > 64) {
            return false;
        }
        
        // Domain should not exceed 255 characters
        if (domain.length() > 255) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Check if email is from disposable/temporary service
     */
    public static boolean isDisposableEmail(String email) {
        if (!isValidEmail(email)) {
            return true; // Invalid email considered disposable
        }
        
        String domain = email.split("@")[1].toLowerCase();
        
        for (String disposableDomain : DISPOSABLE_DOMAINS) {
            if (domain.equals(disposableDomain) || domain.endsWith("." + disposableDomain)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Correct common typos in email domains
     */
    public static String correctEmailTypos(String email) {
        if (!isValidEmail(email)) {
            return email;
        }
        
        String correctedEmail = email.toLowerCase().trim();
        String domain = correctedEmail.split("@")[1];
        
        for (String[] typo : COMMON_TYPOS) {
            if (domain.equals(typo[0])) {
                correctedEmail = correctedEmail.replace(typo[0], typo[1]);
                break;
            }
        }
        
        return correctedEmail;
    }
    
    /**
     * Get domain from email
     */
    public static String getEmailDomain(String email) {
        if (!isValidEmail(email)) {
            return null;
        }
        
        return email.split("@")[1].toLowerCase();
    }
    
    /**
     * Mask email for privacy (e.g., u***r@example.com)
     */
    public static String maskEmail(String email) {
        if (!isValidEmail(email)) {
            return email;
        }
        
        String[] parts = email.split("@");
        String localPart = parts[0];
        String domain = parts[1];
        
        if (localPart.length() <= 2) {
            return "*".repeat(localPart.length()) + "@" + domain;
        }
        
        String maskedLocal = localPart.charAt(0) + 
                            "*".repeat(Math.min(localPart.length() - 2, 4)) + 
                            localPart.charAt(localPart.length() - 1);
        
        return maskedLocal + "@" + domain;
    }
    
    /**
     * Extract username from email
     */
    public static String getUsernameFromEmail(String email) {
        if (!isValidEmail(email)) {
            return null;
        }
        
        return email.split("@")[0];
    }
    
    /**
     * Check if email is from educational institution
     */
    public static boolean isEducationalEmail(String email) {
        if (!isValidEmail(email)) {
            return false;
        }
        
        String domain = getEmailDomain(email);
        return domain.endsWith(".edu") || 
               domain.endsWith(".ac.uk") || 
               domain.endsWith(".edu.au") ||
               domain.contains(".edu.");
    }
    
    /**
     * Check if email is from corporate domain
     */
    public static boolean isCorporateEmail(String email, String companyDomain) {
        if (!isValidEmail(email)) {
            return false;
        }
        
        String domain = getEmailDomain(email);
        return domain.equalsIgnoreCase(companyDomain);
    }
    
    /**
     * Validate email with comprehensive checks
     */
    public static ValidationResult validateEmailComprehensive(String email) {
        ValidationResult result = new ValidationResult();
        
        // Check if null or empty
        if (email == null || email.trim().isEmpty()) {
            result.setValid(false);
            result.setErrorMessage("Email cannot be empty");
            return result;
        }
        
        email = email.trim();
        
        // Check format
        if (!isValidEmail(email)) {
            result.setValid(false);
            result.setErrorMessage("Invalid email format");
            return result;
        }
        
        // Check strict validation
        if (!isEmailValidStrict(email)) {
            result.setValid(false);
            result.setErrorMessage("Email contains invalid characters or structure");
            return result;
        }
        
        // Check for disposable email
        if (isDisposableEmail(email)) {
            result.setValid(false);
            result.setErrorMessage("Temporary/disposable email addresses are not allowed");
            return result;
        }
        
        // Check for typos and suggest correction
        String corrected = correctEmailTypos(email);
        if (!corrected.equals(email)) {
            result.setValid(true);
            result.setWarningMessage("Did you mean " + corrected + "?");
            result.setSuggestedEmail(corrected);
        } else {
            result.setValid(true);
        }
        
        result.setEmail(email);
        result.setDomain(getEmailDomain(email));
        result.setUsername(getUsernameFromEmail(email));
        
        return result;
    }
    
    /**
     * Validation Result Class
     */
    public static class ValidationResult {
        private boolean valid;
        private String errorMessage;
        private String warningMessage;
        private String suggestedEmail;
        private String email;
        private String domain;
        private String username;
        
        public ValidationResult() {
            this.valid = true;
            this.errorMessage = "";
            this.warningMessage = "";
            this.suggestedEmail = "";
        }
        
        // Getters and Setters
        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public String getWarningMessage() { return warningMessage; }
        public void setWarningMessage(String warningMessage) { this.warningMessage = warningMessage; }
        
        public String getSuggestedEmail() { return suggestedEmail; }
        public void setSuggestedEmail(String suggestedEmail) { this.suggestedEmail = suggestedEmail; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getDomain() { return domain; }
        public void setDomain(String domain) { this.domain = domain; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        @Override
        public String toString() {
            return "ValidationResult{" +
                    "valid=" + valid +
                    ", errorMessage='" + errorMessage + '\'' +
                    ", warningMessage='" + warningMessage + '\'' +
                    ", suggestedEmail='" + suggestedEmail + '\'' +
                    ", email='" + email + '\'' +
                    ", domain='" + domain + '\'' +
                    ", username='" + username + '\'' +
                    '}';
        }
    }
}