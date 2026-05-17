package com.Resturant.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.Resturant.model.MenuItem;
import com.Resturant.model.Offer;

@WebServlet("/home")
public class homeController extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/culinary_canvas_db?useSSL=false&serverTimezone=Asia/Kathmandu";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            List<MenuItem> featuredItems = getFeaturedMenuItems(3);
            List<MenuItem> latestItems = getLatestMenuItems(6);
            List<Offer> activeOffers = getActiveOffers(3);
            int totalMenuItems = getTotalMenuItems();
            int happyCustomers = getTotalOrders();

            request.setAttribute("featuredItems", featuredItems);
            request.setAttribute("latestItems", latestItems);
            request.setAttribute("activeOffers", activeOffers);
            request.setAttribute("totalMenuItems", totalMenuItems);
            request.setAttribute("happyCustomers", happyCustomers);
            request.setAttribute("yearsExperience", 5);
            request.setAttribute("chefSpecialty", "International Cuisine");

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMsg", "Database error: " + e.getMessage());
        }

        // FIX: Your JSP is at /WEB-INF/Pages/home.jsp (confirmed from project structure)
        request.getRequestDispatcher("/WEB-INF/Pages/home.jsp").forward(request, response);
    }

    private List<MenuItem> getFeaturedMenuItems(int limit) throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        // FIX: column is 'is_available' not 'available', and 'id' not 'item_id'
        String sql = "SELECT id, name, description, price, category, type, image_url, badge_text, is_available " +
                "FROM menu_items WHERE type = 'featured' AND is_available = 1 LIMIT ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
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
                items.add(item);
            }
        }
        return items;
    }

    private List<MenuItem> getLatestMenuItems(int limit) throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT id, name, description, price, category, type, image_url, badge_text, is_available " +
                "FROM menu_items WHERE is_available = 1 ORDER BY id DESC LIMIT ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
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
                items.add(item);
            }
        }
        return items;
    }

    private List<Offer> getActiveOffers(int limit) throws SQLException {
        List<Offer> offers = new ArrayList<>();
        String sql = "SELECT offer_id, title, description, discount_type, discount_value, code, " +
                "start_date, end_date, image_url, terms, is_active " +
                "FROM offers WHERE is_active = 1 AND start_date <= NOW() AND end_date >= NOW() " +
                "ORDER BY end_date ASC LIMIT ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Offer offer = new Offer();
                offer.setOfferId(rs.getInt("offer_id"));
                offer.setTitle(rs.getString("title"));
                offer.setDescription(rs.getString("description"));
                offer.setDiscountType(rs.getString("discount_type"));
                offer.setDiscountValue(rs.getDouble("discount_value"));
                offer.setCode(rs.getString("code"));
                offer.setStartDate(rs.getTimestamp("start_date"));
                offer.setEndDate(rs.getTimestamp("end_date"));
                offer.setImageUrl(rs.getString("image_url"));
                offer.setTerms(rs.getString("terms"));
                offer.setActive(rs.getBoolean("is_active"));
                offers.add(offer);
            }
        }
        return offers;
    }

    private int getTotalMenuItems() throws SQLException {
        String sql = "SELECT COUNT(*) FROM menu_items WHERE is_available = 1";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private int getTotalOrders() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = 'completed'";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
}