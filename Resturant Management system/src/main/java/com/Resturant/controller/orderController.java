package com.Resturant.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.Resturant.model.Order;
import com.Resturant.model.OrderItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/orders")
public class orderController extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/culinary_canvas_db?useSSL=false&serverTimezone=Asia/Kathmandu";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String action = request.getParameter("action");

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String userRole = (String) session.getAttribute("userRole");

        if (action == null || "my-orders".equals(action)) {
            List<Order> orders = getOrdersByUserId(userId);
            request.setAttribute("orders", orders);
            // FIX: correct path based on project structure screenshot
            request.getRequestDispatcher("/WEB-INF/Pages/orders.jsp").forward(request, response);

        } else if ("view".equals(action)) {
            int orderId = Integer.parseInt(request.getParameter("id"));
            Order order = getOrderById(orderId);

            if (order != null && (order.getUserId() == userId || "admin".equals(userRole))) {
                // FIX: getOrderItemsByOrderId now correctly returns List<OrderItem>
                List<OrderItem> orderItems = getOrderItemsByOrderId(orderId);
                order.setOrderItems(orderItems);
                request.setAttribute("order", order);
                request.getRequestDispatcher("/WEB-INF/Pages/orders.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/orders");
            }

        } else if ("admin".equals(action)) {
            if (!"admin".equals(userRole)) {
                response.sendRedirect(request.getContextPath() + "/orders");
                return;
            }

            String status = request.getParameter("status");
            List<Order> orders = (status != null && !status.isEmpty() && !"all".equals(status))
                    ? getOrdersByStatus(status) : getAllOrders();

            request.setAttribute("orders", orders);
            request.setAttribute("pendingCount", getOrderCountByStatus("pending"));
            request.setAttribute("confirmedCount", getOrderCountByStatus("confirmed"));
            request.setAttribute("preparingCount", getOrderCountByStatus("preparing"));
            request.setAttribute("readyCount", getOrderCountByStatus("ready"));
            request.setAttribute("completedCount", getOrderCountByStatus("completed"));
            request.setAttribute("cancelledCount", getOrderCountByStatus("cancelled"));
            request.setAttribute("totalCount", getAllOrdersCount());
            request.setAttribute("totalRevenue", getTotalRevenue());
            request.setAttribute("selectedStatus", status);
            request.getRequestDispatcher("/WEB-INF/Pages/dashboard.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String action = request.getParameter("action");

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String userRole = (String) session.getAttribute("userRole");

        if ("create".equals(action)) {
            createOrder(request, response, userId);
        } else if ("cancel".equals(action)) {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            Order order = getOrderById(orderId);
            if (order != null && order.getUserId() == userId && "pending".equals(order.getStatus())) {
                updateOrderStatus(orderId, "cancelled");
                response.sendRedirect(request.getContextPath() + "/orders?msg=cancelled");
            } else {
                response.sendRedirect(request.getContextPath() + "/orders?msg=error");
            }
        } else if ("update-status".equals(action)) {
            if (!"admin".equals(userRole)) {
                response.sendRedirect(request.getContextPath() + "/orders");
                return;
            }
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            String status = request.getParameter("status");
            updateOrderStatus(orderId, status);
            response.sendRedirect(request.getContextPath() + "/orders?action=admin&msg=updated");
        } else if ("update-payment".equals(action)) {
            if (!"admin".equals(userRole)) {
                response.sendRedirect(request.getContextPath() + "/orders");
                return;
            }
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            String paymentStatus = request.getParameter("paymentStatus");
            updatePaymentStatus(orderId, paymentStatus);
            response.sendRedirect(request.getContextPath() + "/orders?action=admin&msg=payment-updated");
        }
    }

    private void createOrder(HttpServletRequest request, HttpServletResponse response, int userId)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        // FIX: cart stores CartItem objects (from MenuServlet), not OrderItem
        List<?> rawCart = (List<?>) session.getAttribute("cart");

        if (rawCart == null || rawCart.isEmpty()) {
            request.setAttribute("errorMsg", "Your cart is empty");
            request.getRequestDispatcher("/WEB-INF/Pages/orders.jsp").forward(request, response);
            return;
        }

        String customerName = request.getParameter("customerName");
        String customerEmail = request.getParameter("customerEmail");
        String customerPhone = request.getParameter("customerPhone");
        String specialRequests = request.getParameter("specialRequests");
        String tableNumberStr = request.getParameter("tableNumber");
        String paymentMethod = request.getParameter("paymentMethod");

        Integer tableNumber = (tableNumberStr != null && !tableNumberStr.isEmpty()) ?
                Integer.parseInt(tableNumberStr) : null;

        if (paymentMethod == null || paymentMethod.isEmpty()) paymentMethod = "cash";

        // Build OrderItems from cart and calculate total
        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;

        for (Object cartObj : rawCart) {
            if (cartObj instanceof menuControoller.CartItem) {
                menuControoller.CartItem cartItem = (menuControoller.CartItem) cartObj;
                OrderItem oi = new OrderItem();
                oi.setMenuItemId(cartItem.getItemId());
                oi.setQuantity(cartItem.getQuantity());
                oi.setUnitPrice(cartItem.getPrice());
                oi.setSubtotal(cartItem.getTotal());
                orderItems.add(oi);
                totalAmount += cartItem.getTotal();
            }
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setCustomerPhone(customerPhone);
        order.setTotalAmount(totalAmount);
        order.setSpecialRequests(specialRequests);
        order.setTableNumber(tableNumber);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus("pending");
        order.setStatus("pending");

        int orderId = saveOrder(order);

        if (orderId > 0) {
            for (OrderItem item : orderItems) {
                item.setOrderId(orderId);
                saveOrderItem(item);
            }
            session.removeAttribute("cart");
            response.sendRedirect(request.getContextPath() + "/orders?msg=created&id=" + orderId);
        } else {
            request.setAttribute("errorMsg", "Failed to create order. Please try again.");
            request.getRequestDispatcher("/WEB-INF/Pages/orders.jsp").forward(request, response);
        }
    }

    // ========== DATABASE METHODS ==========

    private int saveOrder(Order order) {
        String sql = "INSERT INTO orders (user_id, customer_name, customer_email, customer_phone, " +
                "total_amount, special_requests, table_number, payment_method, payment_status, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, order.getUserId());
            pstmt.setString(2, order.getCustomerName());
            pstmt.setString(3, order.getCustomerEmail());
            pstmt.setString(4, order.getCustomerPhone());
            pstmt.setDouble(5, order.getTotalAmount());
            pstmt.setString(6, order.getSpecialRequests());
            if (order.getTableNumber() != null) pstmt.setInt(7, order.getTableNumber());
            else pstmt.setNull(7, java.sql.Types.INTEGER);
            pstmt.setString(8, order.getPaymentMethod());
            pstmt.setString(9, order.getPaymentStatus());
            pstmt.setString(10, order.getStatus());
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private void saveOrderItem(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, menu_item_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, item.getOrderId());
            pstmt.setInt(2, item.getMenuItemId());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setDouble(4, item.getUnitPrice());
            pstmt.setDouble(5, item.getSubtotal());
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // FIX: returns List<OrderItem> not List<Order>
    private List<OrderItem> getOrderItemsByOrderId(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        // FIX: menu_items uses 'id' not 'm.id' in join; fixed column reference
        String sql = "SELECT oi.*, m.name as menu_item_name FROM order_items oi " +
                "JOIN menu_items m ON oi.menu_item_id = m.id WHERE oi.order_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setOrderId(rs.getInt("order_id"));
                item.setMenuItemId(rs.getInt("menu_item_id"));
                item.setMenuItemName(rs.getString("menu_item_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setSubtotal(rs.getDouble("subtotal"));
                items.add(item);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return items;
    }

    private List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.full_name as customer_name FROM orders o LEFT JOIN users u ON o.user_id = u.user_id ORDER BY o.order_id DESC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) orders.add(mapResultSetToOrder(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    private List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_id DESC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) orders.add(mapResultSetToOrder(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    private List<Order> getOrdersByStatus(String status) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.full_name as customer_name FROM orders o LEFT JOIN users u ON o.user_id = u.user_id WHERE o.status = ? ORDER BY o.order_id DESC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) orders.add(mapResultSetToOrder(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return orders;
    }

    private Order getOrderById(int orderId) {
        String sql = "SELECT o.*, u.full_name as customer_name FROM orders o LEFT JOIN users u ON o.user_id = u.user_id WHERE o.order_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapResultSetToOrder(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private void updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status); pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void updatePaymentStatus(int orderId, String paymentStatus) {
        String sql = "UPDATE orders SET payment_status = ? WHERE order_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, paymentStatus); pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private int getOrderCountByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int getAllOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private double getTotalRevenue() {
        String sql = "SELECT SUM(total_amount) FROM orders WHERE status = 'completed'";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0.0;
    }

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setCustomerEmail(rs.getString("customer_email"));
        order.setCustomerPhone(rs.getString("customer_phone"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setSpecialRequests(rs.getString("special_requests"));
        int tableNumber = rs.getInt("table_number");
        if (!rs.wasNull()) order.setTableNumber(tableNumber);
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setPaymentStatus(rs.getString("payment_status"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        return order;
    }
}