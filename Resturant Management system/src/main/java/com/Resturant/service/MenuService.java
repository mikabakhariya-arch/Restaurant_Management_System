package com.Resturant.service;

import com.Resturant.model.MenuItem;
import java.util.List;

/**
 * Menu Service Interface
 * Defines all menu-related business operations
 */
public interface MenuService {
    
    // ========== Retrieval Methods ==========
    
    /**
     * Get all menu items
     * @return List of all menu items
     */
    List<MenuItem> getAllMenuItems();
    
    /**
     * Get menu items by category
     * @param category category name (appetizers, main, desserts, drinks)
     * @return List of menu items in category
     */
    List<MenuItem> getMenuItemsByCategory(String category);
    
    /**
     * Get menu items by type
     * @param type type (featured, standard)
     * @return List of menu items by type
     */
    List<MenuItem> getMenuItemsByType(String type);
    
    /**
     * Search menu items by keyword
     * @param keyword search keyword
     * @return List of matching menu items
     */
    List<MenuItem> searchMenuItems(String keyword);
    
    /**
     * Get menu item by ID
     * @param id menu item ID
     * @return MenuItem object
     */
    MenuItem getMenuItemById(int id);
    
    /**
     * Get featured menu items
     * @return List of featured items
     */
    List<MenuItem> getFeaturedItems();
    
    /**
     * Get latest menu items
     * @param limit maximum number of items
     * @return List of latest items
     */
    List<MenuItem> getLatestItems(int limit);
    
    /**
     * Get menu items by price range
     * @param min minimum price
     * @param max maximum price
     * @return List of items in price range
     */
    List<MenuItem> getMenuItemsByPriceRange(double min, double max);
    
    // ========== CRUD Methods ==========
    
    /**
     * Add new menu item
     * @param item MenuItem to add
     * @return true if addition successful
     */
    boolean addMenuItem(MenuItem item);
    
    /**
     * Update existing menu item
     * @param item MenuItem with updated information
     * @return true if update successful
     */
    boolean updateMenuItem(MenuItem item);
    
    /**
     * Delete menu item by ID
     * @param id menu item ID
     * @return true if deletion successful
     */
    boolean deleteMenuItem(int id);
    
    // ========== Utility Methods ==========
    
    /**
     * Get all categories
     * @return List of all categories
     */
    List<String> getAllCategories();
    
    /**
     * Get available items count
     * @return number of available items
     */
    int getAvailableItemsCount();
    
    /**
     * Update item availability
     * @param id menu item ID
     * @param isAvailable availability status
     * @return true if update successful
     */
    boolean updateItemAvailability(int id, boolean isAvailable);
    
    /**
     * Get filtered menu items
     * @param category category filter
     * @param search search filter
     * @return List of filtered items
     */
    List<MenuItem> getFilteredMenuItems(String category, String search);
}