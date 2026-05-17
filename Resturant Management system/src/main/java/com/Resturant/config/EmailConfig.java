package com.Resturant.config;

/**
 * Email Configuration Class
 * Manages email settings for notifications
 * Note: Configure with your actual email credentials
 */
public class EmailConfig {
    
    // SMTP Server Configuration
    public static final String SMTP_HOST = "smtp.gmail.com";
    public static final String SMTP_PORT = "587";
    public static final String SMTP_AUTH = "true";
    public static final String SMTP_STARTTLS = "true";
    
    // Email Account (Configure these with your actual credentials)
    public static final String EMAIL_FROM = "noreply@culinarycanvas.com";
    public static final String EMAIL_USERNAME = "your-email@gmail.com";  // Change this
    public static final String EMAIL_PASSWORD = "your-password";         // Change this
    
    // Email Configuration
    public static final String CHARSET = "UTF-8";
    public static final String CONTENT_TYPE = "text/html";
    
    // Admin Email (for notifications)
    public static final String ADMIN_EMAIL = "admin@culinarycanvas.com";
    
    /**
     * Check if email is configured
     * @return true if email is configured
     */
    public static boolean isConfigured() {
        return !EMAIL_USERNAME.equals("your-email@gmail.com") 
                && !EMAIL_PASSWORD.equals("your-password");
    }
    
    /**
     * Get SMTP properties as string
     * @return SMTP configuration
     */
    public static String getSmtpConfig() {
        return "mail.smtp.host=" + SMTP_HOST + 
               ", mail.smtp.port=" + SMTP_PORT + 
               ", mail.smtp.auth=" + SMTP_AUTH;
    }
}