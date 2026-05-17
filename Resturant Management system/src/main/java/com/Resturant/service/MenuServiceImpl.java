package com.Resturant.service;

import com.Resturant.model.MenuItem;
import com.Resturant.config.DbConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Menu Service Implementation
 * Implements all menu-related business operations
 */
public class MenuServiceImpl implements MenuService {
    
    // ========== Retrieval Methods ==========
    
    @Override
    public List<MenuItem> getAllMenuItems() {
        return getFilteredMenuItems(null, null);
    }
    
    @Override
    public List<MenuItem> getMenuItemsByCategory(String category) {
        return getFilteredMenuItems(category, null);
    }
    
    @Override
    public List<MenuItem> getMenuItemsByType(String type) {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE type = ? AND is_available = 1 ORDER BY id";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, type);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToMenuItem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
    
    @Override
    public List<MenuItem> searchMenuItems(String keyword) {
        return getFilteredMenuItems(null, keyword);
    }
    
    @Override
    public MenuItem getMenuItemById(int id) {
        String sql = "SELECT * FROM menu_items WHERE id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToMenuItem(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<MenuItem> getFeaturedItems() {
        return getMenuItemsByType("featured");
    }
    
    @Override
    public List<MenuItem> getLatestItems(int limit) {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE is_available = 1 ORDER BY id DESC LIMIT ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToMenuItem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
    
    @Override
    public List<MenuItem> getMenuItemsByPriceRange(double min, double max) {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE price BETWEEN ? AND ? AND is_available = 1 ORDER BY price";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, min);
            pstmt.setDouble(2, max);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToMenuItem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
    
    // ========== CRUD Methods ==========
    
    @Override
    public boolean addMenuItem(MenuItem item) {
        String sql = "INSERT INTO menu_items (name, description, price, category, type, image_url, badge_text, is_available) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, item.getName());
            pstmt.setString(2, item.getDescription());
            pstmt.setDouble(3, item.getPrice());
            pstmt.setString(4, item.getCategory());
            pstmt.setString(5, item.getType());
            pstmt.setString(6, item.getImageUrl());
            pstmt.setString(7, item.getBadgeText());
            pstmt.setBoolean(8, item.isAvailable());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean updateMenuItem(MenuItem item) {
        String sql = "UPDATE menu_items SET name = ?, description = ?, price = ?, category = ?, type = ?, image_url = ?, badge_text = ?, is_available = ? WHERE id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, item.getName());
            pstmt.setString(2, item.getDescription());
            pstmt.setDouble(3, item.getPrice());
            pstmt.setString(4, item.getCategory());
            pstmt.setString(5, item.getType());
            pstmt.setString(6, item.getImageUrl());
            pstmt.setString(7, item.getBadgeText());
            pstmt.setBoolean(8, item.isAvailable());
            pstmt.setInt(9, item.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean deleteMenuItem(int id) {
        String sql = "DELETE FROM menu_items WHERE id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ========== Utility Methods ==========
    
    @Override
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM menu_items ORDER BY category";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }
    
    @Override
    public int getAvailableItemsCount() {
        String sql = "SELECT COUNT(*) FROM menu_items WHERE is_available = 1";
        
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
    public boolean updateItemAvailability(int id, boolean isAvailable) {
        String sql = "UPDATE menu_items SET is_available = ? WHERE id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBoolean(1, isAvailable);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public List<MenuItem> getFilteredMenuItems(String category, String search) {
        List<MenuItem> items = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM menu_items WHERE is_available = 1");
        List<Object> params = new ArrayList<>();
        
        if (category != null && !category.isEmpty() && !category.equals("all")) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        
        if (search != null && !search.isEmpty()) {
            sql.append(" AND (name LIKE ? OR description LIKE ?)");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }
        
        sql.append(" ORDER BY FIELD(type, 'featured', 'standard'), id");
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                items.add(mapResultSetToMenuItem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
    
    // ========== Private Helper Methods ==========
    
    private MenuItem mapResultSetToMenuItem(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getDouble("price"));
        item.setCategory(rs.getString("category"));
        item.setType(rs.getString("type"));
        item.setImageUrl(rs.getString("image_url"));
        item.setBadgeText(rs.getString("badge_text"));
        item.setIsAvailable(rs.getBoolean("is_available"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    }
}