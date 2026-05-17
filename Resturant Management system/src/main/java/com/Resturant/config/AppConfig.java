package com.Resturant.config;

/**
 * Application Configuration Class
 * Manages application-wide settings and constants
 */
public class AppConfig {
    
    // Application Information
    public static final String APP_NAME = "The Culinary Canvas";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_AUTHOR = "The Culinary Canvas Team";
    
    // Session Configuration
    public static final int SESSION_TIMEOUT_MINUTES = 30;
    public static final int REMEMBER_ME_DAYS = 30;
    
    // Security Configuration
    public static final int MAX_LOGIN_ATTEMPTS = 3;
    public static final int ACCOUNT_LOCK_MINUTES = 15;
    public static final int PASSWORD_MIN_LENGTH = 6;
    
    // Pagination Configuration
    public static final int ITEMS_PER_PAGE = 10;
    public static final int FEATURED_ITEMS_LIMIT = 3;
    public static final int LATEST_ITEMS_LIMIT = 6;
    
    // File Upload Configuration
    public static final long MAX_FILE_SIZE_MB = 5;
    public static final long MAX_FILE_SIZE_BYTES = MAX_FILE_SIZE_MB * 1024 * 1024;
    public static final String UPLOAD_DIRECTORY = "uploads";
    public static final String ALLOWED_IMAGE_TYPES = "jpg,jpeg,png,gif,webp";
    
    // Booking Configuration
    public static final int MAX_GUESTS = 20;
    public static final int MIN_GUESTS = 1;
    public static final int MAX_TABLE_NUMBER = 20;
    public static final int MIN_TABLE_NUMBER = 1;
    
    // Order Configuration
    public static final String[] ORDER_STATUSES = {"pending", "confirmed", "preparing", "ready", "completed", "cancelled"};
    public static final String[] PAYMENT_METHODS = {"cash", "card", "online"};
    public static final String[] PAYMENT_STATUSES = {"pending", "paid", "failed"};
    
    // Restaurant Information
    public static final String RESTAURANT_NAME = "The Culinary Canvas";
    public static final String RESTAURANT_PHONE = "+977 1-2345678";
    public static final String RESTAURANT_EMAIL = "info@culinarycanvas.com";
    public static final String RESTAURANT_ADDRESS = "123 Gourmet Street, Kathmandu, Nepal";
    
    // Business Hours
    public static final String WEEKDAY_HOURS = "11:00 AM - 10:00 PM";
    public static final String WEEKEND_HOURS = "10:00 AM - 11:00 PM";
    public static final String HOLIDAY_HOURS = "12:00 PM - 9:00 PM";
    
    /**
     * Get application info as string
     * @return formatted application info
     */
    public static String getAppInfo() {
        return APP_NAME + " v" + APP_VERSION;
    }
    
    /**
     * Check if file type is allowed
     * @param fileName file name to check
     * @return true if allowed
     */
    public static boolean isAllowedImageType(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        for (String allowed : ALLOWED_IMAGE_TYPES.split(",")) {
            if (allowed.equals(extension)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Validate number of guests
     * @param guests number of guests
     * @return true if valid
     */
    public static boolean isValidGuestCount(int guests) {
        return guests >= MIN_GUESTS && guests <= MAX_GUESTS;
    }
    
    /**
     * Validate table number
     * @param tableNumber table number
     * @return true if valid
     */
    public static boolean isValidTableNumber(int tableNumber) {
        return tableNumber >= MIN_TABLE_NUMBER && tableNumber <= MAX_TABLE_NUMBER;
    }
    
    /**
     * Validate order status
     * @param status order status
     * @return true if valid
     */
    public static boolean isValidOrderStatus(String status) {
        for (String s : ORDER_STATUSES) {
            if (s.equals(status)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Validate payment method
     * @param method payment method
     * @return true if valid
     */
    public static boolean isValidPaymentMethod(String method) {
        for (String m : PAYMENT_METHODS) {
            if (m.equals(method)) {
                return true;
            }
        }
        return false;
    }
}