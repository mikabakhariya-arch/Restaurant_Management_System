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

import com.Resturant.model.Booking;

@WebServlet("/booking")
public class bookingController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/culinary_canvas_db?useSSL=false&serverTimezone=Asia/Kathmandu";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        String action = request.getParameter("action");
        
        if ("my-bookings".equals(action)) {
            // Show customer's own bookings
            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            int userId = (int) session.getAttribute("userId");
            List<Booking> bookings = getBookingsByUserId(userId);
            request.setAttribute("bookings", bookings);
            request.getRequestDispatcher("/WEB-INF/Pages/booking/my-bookings.jsp").forward(request, response);
            
        } else if ("admin".equals(action)) {
            // Admin view all bookings
            if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            String status = request.getParameter("status");
            List<Booking> bookings;
            if (status != null && !status.isEmpty() && !"all".equals(status)) {
                bookings = getBookingsByStatus(status);
            } else {
                bookings = getAllBookings();
            }
            
            int pendingCount = getBookingCountByStatus("pending");
            int confirmedCount = getBookingCountByStatus("confirmed");
            int completedCount = getBookingCountByStatus("completed");
            int cancelledCount = getBookingCountByStatus("cancelled");
            int totalCount = getAllBookingsCount();
            
            request.setAttribute("bookings", bookings);
            request.setAttribute("pendingCount", pendingCount);
            request.setAttribute("confirmedCount", confirmedCount);
            request.setAttribute("completedCount", completedCount);
            request.setAttribute("cancelledCount", cancelledCount);
            request.setAttribute("totalCount", totalCount);
            request.setAttribute("selectedStatus", status);
            request.getRequestDispatcher("/WEB-INF/Pages/admin/bookings.jsp").forward(request, response);
            
        } else {
            // Show booking form
            request.getRequestDispatcher("/WEB-INF/Pages/booking/booking-form.jsp").forward(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("create".equals(action)) {
            // Create new booking
            HttpSession session = request.getSession(false);
            
            String customerName = request.getParameter("customerName");
            String customerEmail = request.getParameter("customerEmail");
            String customerPhone = request.getParameter("customerPhone");
            int numberOfGuests = Integer.parseInt(request.getParameter("numberOfGuests"));
            String bookingDateStr = request.getParameter("bookingDate");
            String bookingTime = request.getParameter("bookingTime");
            String specialRequests = request.getParameter("specialRequests");
            int tableNumber = Integer.parseInt(request.getParameter("tableNumber"));
            
            // Validation
            if (customerName == null || customerName.trim().isEmpty()) {
                request.setAttribute("errorMsg", "Please enter your name");
                request.getRequestDispatcher("/WEB-INF/Pages/booking/booking-form.jsp").forward(request, response);
                return;
            }
            
            if (numberOfGuests < 1 || numberOfGuests > 20) {
                request.setAttribute("errorMsg", "Number of guests must be between 1 and 20");
                request.getRequestDispatcher("/WEB-INF/Pages/booking/booking-form.jsp").forward(request, response);
                return;
            }
            
            // Check if table is available
            if (!isTableAvailable(tableNumber, bookingDateStr, bookingTime)) {
                request.setAttribute("errorMsg", "Table " + tableNumber + " is already booked for this date and time. Please select another table.");
                request.getRequestDispatcher("/WEB-INF/Pages/booking/booking-form.jsp").forward(request, response);
                return;
            }
            
            int userId = (session != null && session.getAttribute("userId") != null) ? 
                         (int) session.getAttribute("userId") : 0;
            
            Timestamp bookingDate = Timestamp.valueOf(bookingDateStr + " 00:00:00");
            
            Booking booking = new Booking();
            booking.setUserId(userId);
            booking.setCustomerName(customerName);
            booking.setCustomerEmail(customerEmail);
            booking.setCustomerPhone(customerPhone);
            booking.setNumberOfGuests(numberOfGuests);
            booking.setBookingDate(bookingDate);
            booking.setBookingTime(bookingTime);
            booking.setSpecialRequests(specialRequests);
            booking.setTableNumber(tableNumber);
            booking.setStatus("pending");
            
            boolean created = createBooking(booking);
            
            if (created) {
                request.setAttribute("successMsg", "Booking request submitted successfully! Please wait for confirmation.");
                request.getRequestDispatcher("/WEB-INF/Pages/booking/booking-form.jsp").forward(request, response);
            } else {
                request.setAttribute("errorMsg", "Failed to create booking. Please try again.");
                request.getRequestDispatcher("/WEB-INF/Pages/booking/booking-form.jsp").forward(request, response);
            }
            
        } else if ("update-status".equals(action)) {
            // Admin update booking status
            HttpSession session = request.getSession(false);
            if (session == null || !"admin".equals(session.getAttribute("userRole"))) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            int bookingId = Integer.parseInt(request.getParameter("bookingId"));
            String status = request.getParameter("status");
            
            updateBookingStatus(bookingId, status);
            response.sendRedirect(request.getContextPath() + "/booking?action=admin&msg=updated");
            
        } else if ("cancel".equals(action)) {
            // Customer cancel booking
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            
            int bookingId = Integer.parseInt(request.getParameter("bookingId"));
            cancelBooking(bookingId);
            response.sendRedirect(request.getContextPath() + "/booking?action=my-bookings&msg=cancelled");
        }
    }
    
    // ========== Database Methods ==========
    
    private boolean createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (user_id, customer_name, customer_email, customer_phone, " +
                     "number_of_guests, booking_date, booking_time, special_requests, table_number, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, booking.getUserId());
            pstmt.setString(2, booking.getCustomerName());
            pstmt.setString(3, booking.getCustomerEmail());
            pstmt.setString(4, booking.getCustomerPhone());
            pstmt.setInt(5, booking.getNumberOfGuests());
            pstmt.setTimestamp(6, booking.getBookingDate());
            pstmt.setString(7, booking.getBookingTime());
            pstmt.setString(8, booking.getSpecialRequests());
            pstmt.setInt(9, booking.getTableNumber());
            pstmt.setString(10, booking.getStatus());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_date DESC, booking_time ASC";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    private List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC, booking_time ASC";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    private List<Booking> getBookingsByStatus(String status) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE status = ? ORDER BY booking_date DESC, booking_time ASC";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    private void updateBookingStatus(int bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, bookingId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void cancelBooking(int bookingId) {
        String sql = "UPDATE bookings SET status = 'cancelled' WHERE booking_id = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bookingId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private boolean isTableAvailable(int tableNumber, String bookingDate, String bookingTime) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE table_number = ? AND booking_date = ? AND booking_time = ? AND status != 'cancelled'";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tableNumber);
            pstmt.setDate(2, java.sql.Date.valueOf(bookingDate));
            pstmt.setString(3, bookingTime);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true;
    }
    
    private int getBookingCountByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status = ?";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    private int getAllBookingsCount() {
        String sql = "SELECT COUNT(*) FROM bookings";
        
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
    
    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setCustomerName(rs.getString("customer_name"));
        booking.setCustomerEmail(rs.getString("customer_email"));
        booking.setCustomerPhone(rs.getString("customer_phone"));
        booking.setNumberOfGuests(rs.getInt("number_of_guests"));
        booking.setBookingDate(rs.getTimestamp("booking_date"));
        booking.setBookingTime(rs.getString("booking_time"));
        booking.setSpecialRequests(rs.getString("special_requests"));
        booking.setTableNumber(rs.getInt("table_number"));
        booking.setStatus(rs.getString("status"));
        booking.setCreatedAt(rs.getTimestamp("created_at"));
        return booking;
    }
}