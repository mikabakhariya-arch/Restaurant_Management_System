package com.Resturant.config;

import java.io.File;

/**
 * File Upload Configuration Class
 * Manages file upload settings
 */
public class UploadConfig {
    
    // Upload directories
    public static final String BASE_UPLOAD_DIR = "uploads";
    public static final String MENU_IMAGES_DIR = "menu";
    public static final String USER_AVATARS_DIR = "avatars";
    public static final String OFFER_IMAGES_DIR = "offers";
    
    // File size limits (in bytes)
    public static final long MAX_FILE_SIZE = 5 * 1024 * 1024;      // 5 MB
    public static final long MAX_MENU_IMAGE_SIZE = 3 * 1024 * 1024; // 3 MB
    public static final long MAX_AVATAR_SIZE = 1 * 1024 * 1024;     // 1 MB
    
    // Allowed file types
    public static final String[] ALLOWED_IMAGE_TYPES = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
    public static final String[] ALLOWED_DOCUMENT_TYPES = {".pdf", ".doc", ".docx"};
    
    // Image dimensions
    public static final int MENU_IMAGE_WIDTH = 800;
    public static final int MENU_IMAGE_HEIGHT = 600;
    public static final int AVATAR_WIDTH = 150;
    public static final int AVATAR_HEIGHT = 150;
    public static final int OFFER_IMAGE_WIDTH = 400;
    public static final int OFFER_IMAGE_HEIGHT = 300;
    
    /**
     * Get full upload path
     * @param subDirectory sub directory name
     * @return full path
     */
    public static String getUploadPath(String subDirectory) {
        return BASE_UPLOAD_DIR + File.separator + subDirectory;
    }
    
    /**
     * Get menu images path
     * @return menu images directory path
     */
    public static String getMenuImagesPath() {
        return getUploadPath(MENU_IMAGES_DIR);
    }
    
    /**
     * Get user avatars path
     * @return avatars directory path
     */
    public static String getUserAvatarsPath() {
        return getUploadPath(USER_AVATARS_DIR);
    }
    
    /**
     * Get offer images path
     * @return offers directory path
     */
    public static String getOfferImagesPath() {
        return getUploadPath(OFFER_IMAGES_DIR);
    }
    
    /**
     * Check if file extension is allowed
     * @param fileName file name to check
     * @param allowedTypes array of allowed extensions
     * @return true if allowed
     */
    public static boolean isAllowedExtension(String fileName, String[] allowedTypes) {
        if (fileName == null) return false;
        String extension = getFileExtension(fileName).toLowerCase();
        for (String type : allowedTypes) {
            if (type.toLowerCase().equals(extension)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Check if file is valid image
     * @param fileName file name to check
     * @return true if valid image
     */
    public static boolean isValidImage(String fileName) {
        return isAllowedExtension(fileName, ALLOWED_IMAGE_TYPES);
    }
    
    /**
     * Get file extension
     * @param fileName file name
     * @return extension (e.g., ".jpg")
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int lastDot = fileName.lastIndexOf(".");
        if (lastDot == -1) return "";
        return fileName.substring(lastDot);
    }
    
    /**
     * Generate unique file name
     * @param originalName original file name
     * @return unique file name
     */
    public static String generateUniqueFileName(String originalName) {
        String extension = getFileExtension(originalName);
        return System.currentTimeMillis() + "_" + System.nanoTime() + extension;
    }
}