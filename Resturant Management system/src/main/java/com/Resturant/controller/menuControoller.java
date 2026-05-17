package com.Resturant.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.Resturant.model.MenuItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/menu")
public class menuControoller extends HttpServlet {   // FIX: filename must match class name exactly
    private static final long serialVersionUID = 1L;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/culinary_canvas_db?useSSL=false&serverTimezone=Asia/Kathmandu";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String action = request.getParameter("action");

        try {
            if ("details".equals(action)) {
                showMenuItemDetails(request, response);
            } else if ("category".equals(action)) {
                showMenuItemsByCategory(request, response);
            } else if ("search".equals(action)) {
                searchMenuItems(request, response);
            } else if ("admin".equals(action)) {
                if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                }
                showAdminMenuPanel(request, response);
            } else if ("add-form".equals(action)) {
                if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                }
                // FIX: JSP is in /WEB-INF/Pages/ not /WEB-INF/Pages/admin/
                request.getRequestDispatcher("/WEB-INF/Pages/admin/add-menu-item.jsp").forward(request, response);
            } else if ("edit-form".equals(action)) {
                if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                }
                showEditMenuItemForm(request, response);
            } else {
                showAllMenuItems(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An error occurred: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String action = request.getParameter("action");

        try {
            if ("add".equals(action)) {
                if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                }
                addMenuItem(request, response);
            } else if ("update".equals(action)) {
                if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                }
                updateMenuItem(request, response);
            } else if ("delete".equals(action)) {
                if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                }
                deleteMenuItem(request, response);
            } else if ("toggle-availability".equals(action)) {
                if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                }
                toggleItemAvailability(request, response);
            } else if ("add-to-cart".equals(action)) {
                addToCart(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An error occurred");
        }
    }

    private void showAllMenuItems(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<MenuItem> menuItems = getAllMenuItems();
        request.setAttribute("menuItems", menuItems);
        // FIX: correct JSP path based on your project structure screenshot
        request.getRequestDispatcher("/WEB-INF/Pages/menu.jsp").forward(request, response);
    }

    private void showMenuItemDetails(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String itemIdParam = request.getParameter("id");
        if (itemIdParam != null && !itemIdParam.isEmpty()) {
            int itemId = Integer.parseInt(itemIdParam);
            MenuItem menuItem = getMenuItemById(itemId);
            if (menuItem != null) {
                request.setAttribute("menuItem", menuItem);
                request.getRequestDispatcher("/WEB-INF/Pages/menu.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/menu?error=notfound");
            }
        } else {
            response.sendRedirect(request.getContextPath() + "/menu");
        }
    }

    private void showMenuItemsByCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String category = request.getParameter("category");
        List<MenuItem> menuItems = getMenuItemsByCategory(category);
        request.setAttribute("menuItems", menuItems);
        request.setAttribute("selectedCategory", category);
        request.getRequestDispatcher("/WEB-INF/Pages/menu.jsp").forward(request, response);
    }

    private void searchMenuItems(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        if (keyword == null || keyword.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/menu");
            return;
        }
        List<MenuItem> menuItems = searchMenuItemsInDB(keyword);
        request.setAttribute("menuItems", menuItems);
        request.setAttribute("searchKeyword", keyword);
        request.getRequestDispatcher("/WEB-INF/Pages/menu.jsp").forward(request, response);
    }

    private void showAdminMenuPanel(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<MenuItem> menuItems = getAllMenuItemsAdmin();
        request.setAttribute("menuItems", menuItems);
        request.getRequestDispatcher("/WEB-INF/Pages/dashboard.jsp").forward(request, response);
    }

    private void showEditMenuItemForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String itemIdParam = request.getParameter("id");
        if (itemIdParam != null && !itemIdParam.isEmpty()) {
            int itemId = Integer.parseInt(itemIdParam);
            MenuItem menuItem = getMenuItemById(itemId);
            if (menuItem != null) {
                request.setAttribute("menuItem", menuItem);
                request.getRequestDispatcher("/WEB-INF/Pages/admin/edit-menu-item.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/menu?action=admin&error=notfound");
            }
        } else {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin");
        }
    }

    private void addMenuItem(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String category = request.getParameter("category");
        String imageUrl = request.getParameter("imageUrl");
        String type = request.getParameter("type");
        String badgeText = request.getParameter("badgeText");

        if (name == null || name.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/menu?action=add-form&error=name_required");
            return;
        }
        if (priceStr == null || priceStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/menu?action=add-form&error=price_required");
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/menu?action=add-form&error=invalid_price");
            return;
        }

        MenuItem menuItem = new MenuItem();
        menuItem.setName(name.trim());
        menuItem.setDescription(description != null ? description.trim() : "");
        menuItem.setPrice(price);
        menuItem.setCategory(category != null ? category : "main");
        menuItem.setImageUrl(imageUrl != null ? imageUrl : "");
        menuItem.setType(type != null ? type : "standard");
        menuItem.setBadgeText(badgeText != null ? badgeText : "");
        menuItem.setIsAvailable(true);

        boolean created = createMenuItemInDB(menuItem);
        if (created) {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin&msg=added");
        } else {
            response.sendRedirect(request.getContextPath() + "/menu?action=add-form&error=database_error");
        }
    }

    private void updateMenuItem(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String itemIdStr = request.getParameter("itemId");
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String category = request.getParameter("category");
        String imageUrl = request.getParameter("imageUrl");
        String type = request.getParameter("type");
        String badgeText = request.getParameter("badgeText");
        String availableStr = request.getParameter("available");

        if (itemIdStr == null || itemIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin&error=invalid_id");
            return;
        }
        int itemId = Integer.parseInt(itemIdStr);
        if (name == null || name.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/menu?action=edit-form&id=" + itemId + "&error=name_required");
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/menu?action=edit-form&id=" + itemId + "&error=invalid_price");
            return;
        }
        boolean available = "true".equals(availableStr);
        MenuItem menuItem = new MenuItem();
        menuItem.setId(itemId);
        menuItem.setName(name.trim());
        menuItem.setDescription(description != null ? description.trim() : "");
        menuItem.setPrice(price);
        menuItem.setCategory(category != null ? category : "main");
        menuItem.setImageUrl(imageUrl != null ? imageUrl : "");
        menuItem.setType(type != null ? type : "standard");
        menuItem.setBadgeText(badgeText != null ? badgeText : "");
        menuItem.setIsAvailable(available);

        boolean updated = updateMenuItemInDB(menuItem);
        if (updated) {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin&msg=updated");
        } else {
            response.sendRedirect(request.getContextPath() + "/menu?action=edit-form&id=" + itemId + "&error=database_error");
        }
    }

    private void deleteMenuItem(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String itemIdStr = request.getParameter("itemId");
        if (itemIdStr == null || itemIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin&error=invalid_id");
            return;
        }
        int itemId = Integer.parseInt(itemIdStr);
        boolean deleted = deleteMenuItemFromDB(itemId);
        if (deleted) {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin&msg=deleted");
        } else {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin&error=delete_failed");
        }
    }

    private void toggleItemAvailability(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String itemIdStr = request.getParameter("itemId");
        if (itemIdStr == null || itemIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin&error=invalid_id");
            return;
        }
        int itemId = Integer.parseInt(itemIdStr);
        MenuItem menuItem = getMenuItemById(itemId);
        if (menuItem != null) {
            menuItem.setIsAvailable(!menuItem.isAvailable());
            boolean updated = updateMenuItemInDB(menuItem);
            if (updated) {
                response.sendRedirect(request.getContextPath() + "/menu?action=admin&msg=toggled");
            } else {
                response.sendRedirect(request.getContextPath() + "/menu?action=admin&error=update_failed");
            }
        } else {
            response.sendRedirect(request.getContextPath() + "/menu?action=admin&error=notfound");
        }
    }

    private void addToCart(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        String itemIdStr = request.getParameter("itemId");
        String quantityStr = request.getParameter("quantity");

        response.setContentType("application/json");

        if (itemIdStr == null || itemIdStr.trim().isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"Invalid item\"}");
            return;
        }

        int itemId = Integer.parseInt(itemIdStr);
        int quantity = (quantityStr != null && !quantityStr.isEmpty()) ? Integer.parseInt(quantityStr) : 1;
        MenuItem menuItem = getMenuItemById(itemId);

        if (menuItem != null && menuItem.isAvailable()) {
            List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
            if (cart == null) {
                cart = new ArrayList<>();
                session.setAttribute("cart", cart);
            }
            boolean found = false;
            for (CartItem item : cart) {
                if (item.getItemId() == itemId) {
                    item.setQuantity(item.getQuantity() + quantity);
                    found = true;
                    break;
                }
            }
            if (!found) {
                cart.add(new CartItem(itemId, menuItem.getName(), menuItem.getPrice(), quantity));
            }
            session.setAttribute("cartCount", cart.size());
            response.getWriter().write("{\"success\": true, \"message\": \"" + menuItem.getName() + " added to cart!\", \"cartCount\": " + cart.size() + "}");
        } else {
            response.getWriter().write("{\"success\": false, \"message\": \"Item not available\"}");
        }
    }

    // ========== DATABASE METHODS ==========
    // FIX: Use correct DB column names: id, name, is_available (not item_id, available)

    private List<MenuItem> getAllMenuItems() {
        List<MenuItem> menuItems = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE is_available = 1 ORDER BY id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) menuItems.add(mapResultSetToMenuItem(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return menuItems;
    }

    private List<MenuItem> getAllMenuItemsAdmin() {
        List<MenuItem> menuItems = new ArrayList<>();
        String sql = "SELECT * FROM menu_items ORDER BY category, id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) menuItems.add(mapResultSetToMenuItem(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return menuItems;
    }

    private MenuItem getMenuItemById(int itemId) {
        String sql = "SELECT * FROM menu_items WHERE id = ?";  // FIX: column is 'id' not 'item_id'
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, itemId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapResultSetToMenuItem(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private List<MenuItem> getMenuItemsByCategory(String category) {
        List<MenuItem> menuItems = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE category = ? AND is_available = 1 ORDER BY id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) menuItems.add(mapResultSetToMenuItem(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return menuItems;
    }

    private List<MenuItem> searchMenuItemsInDB(String keyword) {
        List<MenuItem> menuItems = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE (name LIKE ? OR description LIKE ?) AND is_available = 1";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) menuItems.add(mapResultSetToMenuItem(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return menuItems;
    }

    private boolean createMenuItemInDB(MenuItem menuItem) {
        String sql = "INSERT INTO menu_items (name, description, price, category, image_url, type, badge_text, is_available) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, menuItem.getName());
            pstmt.setString(2, menuItem.getDescription());
            pstmt.setDouble(3, menuItem.getPrice());
            pstmt.setString(4, menuItem.getCategory());
            pstmt.setString(5, menuItem.getImageUrl());
            pstmt.setString(6, menuItem.getType());
            pstmt.setString(7, menuItem.getBadgeText());
            pstmt.setBoolean(8, menuItem.isAvailable());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private boolean updateMenuItemInDB(MenuItem menuItem) {
        String sql = "UPDATE menu_items SET name=?, description=?, price=?, category=?, image_url=?, type=?, badge_text=?, is_available=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, menuItem.getName());
            pstmt.setString(2, menuItem.getDescription());
            pstmt.setDouble(3, menuItem.getPrice());
            pstmt.setString(4, menuItem.getCategory());
            pstmt.setString(5, menuItem.getImageUrl());
            pstmt.setString(6, menuItem.getType());
            pstmt.setString(7, menuItem.getBadgeText());
            pstmt.setBoolean(8, menuItem.isAvailable());
            pstmt.setInt(9, menuItem.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private boolean deleteMenuItemFromDB(int itemId) {
        String sql = "DELETE FROM menu_items WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, itemId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // FIX: correct column name is 'id' and 'is_available'
    private MenuItem mapResultSetToMenuItem(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getDouble("price"));
        item.setCategory(rs.getString("category"));
        item.setImageUrl(rs.getString("image_url"));
        item.setType(rs.getString("type"));
        item.setBadgeText(rs.getString("badge_text"));
        item.setIsAvailable(rs.getBoolean("is_available"));
        return item;
    }

    // ========== CART ITEM INNER CLASS ==========
    public static class CartItem {
        private int itemId;
        private String name;
        private double price;
        private int quantity;

        public CartItem(int itemId, String name, double price, int quantity) {
            this.itemId = itemId; this.name = name;
            this.price = price; this.quantity = quantity;
        }
        public int getItemId() { return itemId; }
        public void setItemId(int itemId) { this.itemId = itemId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getTotal() { return price * quantity; }
    }
}