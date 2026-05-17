package com.Resturant.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.Resturant.model.Offer;

@WebServlet("/offers")
public class offerController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/culinary_canvas_db?useSSL=false&serverTimezone=Asia/Kathmandu";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        String action = request.getParameter("action");
        
        // Customer view - show all active offers
        if (action == null || "view".equals(action)) {
            List<Offer> activeOffers = getActiveOffers();
            List<Offer> upcomingOffers = getUpcomingOffers();
            
            request.setAttribute("activeOffers", activeOffers);
            request.setAttribute("upcomingOffers", upcomingOffers);
            request.getRequestDispatcher("/WEB-INF/Pages/offers/offers.jsp").forward(request, response);
            
        } 
        // Admin view - manage all offers
        else if ("admin".equals(action)) {
            if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            List<Offer> allOffers = getAllOffers();
            int activeCount = getOfferCountByStatus(true, null);
            int expiredCount = getOfferCountByStatus(false, null);
            int upcomingCount = getOfferCountByStatus(true, "upcoming");
            
            request.setAttribute("offers", allOffers);
            request.setAttribute("activeCount", activeCount);
            request.setAttribute("expiredCount", expiredCount);
            request.setAttribute("upcomingCount", upcomingCount);
            request.getRequestDispatcher("/WEB-INF/Pages/admin/offers.jsp").forward(request, response);
            
        } 
        // Edit offer form
        else if ("edit".equals(action)) {
            if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            int offerId = Integer.parseInt(request.getParameter("id"));
            Offer offer = getOfferById(offerId);
            request.setAttribute("offer", offer);
            request.getRequestDispatcher("/WEB-INF/Pages/admin/edit-offer.jsp").forward(request, response);
            
        } 
        // Delete offer
        else if ("delete".equals(action)) {
            if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            int offerId = Integer.parseInt(request.getParameter("id"));
            deleteOffer(offerId);
            response.sendRedirect(request.getContextPath() + "/offers?action=admin&msg=deleted");
            
        } 
        // Show add offer form
        else if ("add".equals(action)) {
            if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            request.getRequestDispatcher("/WEB-INF/Pages/admin/add-offer.jsp").forward(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        HttpSession session = request.getSession(false);
        
        if ("create".equals(action)) {
            // Create new offer
            if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String discountType = request.getParameter("discountType");
            double discountValue = Double.parseDouble(request.getParameter("discountValue"));
            String code = request.getParameter("code");
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            String imageUrl = request.getParameter("imageUrl");
            String terms = request.getParameter("terms");
            
            // Validation
            if (title == null || title.trim().isEmpty()) {
                request.setAttribute("errorMsg", "Please enter offer title");
                request.getRequestDispatcher("/WEB-INF/Pages/admin/add-offer.jsp").forward(request, response);
                return;
            }
            
            Timestamp startDate = Timestamp.valueOf(startDateStr + " 00:00:00");
            Timestamp endDate = Timestamp.valueOf(endDateStr + " 23:59:59");
            
            Offer offer = new Offer();
            offer.setTitle(title);
            offer.setDescription(description);
            offer.setDiscountType(discountType);
            offer.setDiscountValue(discountValue);
            offer.setCode(code.toUpperCase());
            offer.setStartDate(startDate);
            offer.setEndDate(endDate);
            offer.setImageUrl(imageUrl);
            offer.setTerms(terms);
            offer.setActive(true);
            
            boolean created = createOffer(offer);
            
            if (created) {
                response.sendRedirect(request.getContextPath() + "/offers?action=admin&msg=added");
            } else {
                request.setAttribute("errorMsg", "Failed to create offer");
                request.getRequestDispatcher("/WEB-INF/Pages/admin/add-offer.jsp").forward(request, response);
            }
            
        } else if ("update".equals(action)) {
            // Update existing offer
            if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            int offerId = Integer.parseInt(request.getParameter("offerId"));
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String discountType = request.getParameter("discountType");
            double discountValue = Double.parseDouble(request.getParameter("discountValue"));
            String code = request.getParameter("code");
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            String imageUrl = request.getParameter("imageUrl");
            String terms = request.getParameter("terms");
            boolean isActive = "on".equals(request.getParameter("isActive"));
            
            Timestamp startDate = Timestamp.valueOf(startDateStr + " 00:00:00");
            Timestamp endDate = Timestamp.valueOf(endDateStr + " 23:59:59");
            
            Offer offer = new Offer();
            offer.setOfferId(offerId);
            offer.setTitle(title);
            offer.setDescription(description);
            offer.setDiscountType(discountType);
            offer.setDiscountValue(discountValue);
            offer.setCode(code.toUpperCase());
            offer.setStartDate(startDate);
            offer.setEndDate(endDate);
            offer.setImageUrl(imageUrl);
            offer.setTerms(terms);
            offer.setActive(isActive);
            
            boolean updated = updateOffer(offer);
            
            if (updated) {
                response.sendRedirect(request.getContextPath() + "/offers?action=admin&msg=updated");
            } else {
                request.setAttribute("errorMsg", "Failed to update offer");
                request.getRequestDispatcher("/WEB-INF/Pages/admin/edit-offer.jsp").forward(request, response);
            }
            
        } else if ("validate-code".equals(action)) {
            // Validate promo code (AJAX)
            String code = request.getParameter("code");
            Offer offer = getOfferByCode(code);
            
            response.setContentType("application/json");
            if (offer != null && offer.isValid()) {
                response.getWriter().write("{\"valid\":true,\"discount\":\"" + offer.getFormattedDiscount() + "\"}");
            } else {
                response.getWriter().write("{\"valid\":false}");
            }
        }
    }
    
    // ========== Database Methods ==========
    
    private List<Offer> getActiveOffers() {
        List<Offer> offers = new ArrayList<>();
        String sql = "SELECT * FROM offers WHERE is_active = 1 AND start_date <= NOW() AND end_date >= NOW() ORDER BY end_date ASC";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                offers.add(mapResultSetToOffer(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return offers;
    }
    
    private List<Offer> getUpcomingOffers() {
        List<Offer> offers = new ArrayList<>();
        String sql = "SELECT * FROM offers WHERE is_active = 1 AND start_date > NOW() ORDER BY start_date ASC";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                offers.add(mapResultSetToOffer(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return offers;
    }
    
    private List<Offer> getAllOffers() {
        List<Offer> offers = new ArrayList<>();
        String sql = "SELECT * FROM offers ORDER BY created_at DESC";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                offers.add(mapResultSetToOffer(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return offers;
    }
    
    private Offer getOfferById(int offerId) {
        String sql = "SELECT * FROM offers WHERE offer_id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, offerId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToOffer(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private Offer getOfferByCode(String code) {
        String sql = "SELECT * FROM offers WHERE code = ? AND is_active = 1 AND start_date <= NOW() AND end_date >= NOW()";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, code.toUpperCase());
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToOffer(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private boolean createOffer(Offer offer) {
        String sql = "INSERT INTO offers (title, description, discount_type, discount_value, code, start_date, end_date, image_url, terms, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, offer.getTitle());
            pstmt.setString(2, offer.getDescription());
            pstmt.setString(3, offer.getDiscountType());
            pstmt.setDouble(4, offer.getDiscountValue());
            pstmt.setString(5, offer.getCode());
            pstmt.setTimestamp(6, offer.getStartDate());
            pstmt.setTimestamp(7, offer.getEndDate());
            pstmt.setString(8, offer.getImageUrl());
            pstmt.setString(9, offer.getTerms());
            pstmt.setBoolean(10, offer.isActive());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean updateOffer(Offer offer) {
        String sql = "UPDATE offers SET title = ?, description = ?, discount_type = ?, discount_value = ?, code = ?, start_date = ?, end_date = ?, image_url = ?, terms = ?, is_active = ? WHERE offer_id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, offer.getTitle());
            pstmt.setString(2, offer.getDescription());
            pstmt.setString(3, offer.getDiscountType());
            pstmt.setDouble(4, offer.getDiscountValue());
            pstmt.setString(5, offer.getCode());
            pstmt.setTimestamp(6, offer.getStartDate());
            pstmt.setTimestamp(7, offer.getEndDate());
            pstmt.setString(8, offer.getImageUrl());
            pstmt.setString(9, offer.getTerms());
            pstmt.setBoolean(10, offer.isActive());
            pstmt.setInt(11, offer.getOfferId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void deleteOffer(int offerId) {
        String sql = "DELETE FROM offers WHERE offer_id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, offerId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private int getOfferCountByStatus(boolean isActive, String type) {
        String sql;
        if ("upcoming".equals(type)) {
            sql = "SELECT COUNT(*) FROM offers WHERE is_active = 1 AND start_date > NOW()";
        } else {
            sql = isActive ? "SELECT COUNT(*) FROM offers WHERE is_active = 1 AND start_date <= NOW() AND end_date >= NOW()"
                           : "SELECT COUNT(*) FROM offers WHERE is_active = 0 OR end_date < NOW()";
        }
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    private Offer mapResultSetToOffer(ResultSet rs) throws SQLException {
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
        offer.setCreatedAt(rs.getTimestamp("created_at"));
        return offer;
    }
}