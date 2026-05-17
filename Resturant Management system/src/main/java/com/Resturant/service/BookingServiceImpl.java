package com.Resturant.service;

import com.Resturant.model.Booking;
import com.Resturant.config.DbConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Booking Service Implementation
 * Implements all booking-related business operations
 */
public class BookingServiceImpl implements BookingService {
    
    // ========== Booking Management ==========
    
    @Override
    public boolean createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (user_id, customer_name, customer_email, customer_phone, " +
                     "number_of_guests, booking_date, booking_time, special_requests, table_number, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, booking.getUserId());
            pstmt.setString(2, booking.getCustomerName());
            pstmt.setString(3, booking.getCustomerEmail());
            pstmt.setString(4, booking.getCustomerPhone());
            pstmt.setInt(5, booking.getNumberOfGuests());
            pstmt.setDate(6, new java.sql.Date(booking.getBookingDate().getTime()));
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
    
    @Override
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBooking(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_date DESC, booking_time ASC";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    @Override
    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC, booking_time ASC";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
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
    
    @Override
    public List<Booking> getBookingsByStatus(String status) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE status = ? ORDER BY booking_date DESC, booking_time ASC";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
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
    
    @Override
    public List<Booking> getBookingsByDate(String date) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE DATE(booking_date) = ? ORDER BY booking_time ASC";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, date);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    @Override
    public boolean updateBookingStatus(int bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean cancelBooking(int bookingId) {
        return updateBookingStatus(bookingId, "cancelled");
    }
    
    @Override
    public boolean updateBooking(Booking booking) {
        String sql = "UPDATE bookings SET customer_name = ?, customer_email = ?, customer_phone = ?, " +
                     "number_of_guests = ?, booking_date = ?, booking_time = ?, special_requests = ?, " +
                     "table_number = ?, status = ? WHERE booking_id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, booking.getCustomerName());
            pstmt.setString(2, booking.getCustomerEmail());
            pstmt.setString(3, booking.getCustomerPhone());
            pstmt.setInt(4, booking.getNumberOfGuests());
            pstmt.setDate(5, new java.sql.Date(booking.getBookingDate().getTime()));
            pstmt.setString(6, booking.getBookingTime());
            pstmt.setString(7, booking.getSpecialRequests());
            pstmt.setInt(8, booking.getTableNumber());
            pstmt.setString(9, booking.getStatus());
            pstmt.setInt(10, booking.getBookingId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean deleteBooking(int bookingId) {
        String sql = "DELETE FROM bookings WHERE booking_id = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // ========== Availability Methods ==========
    
    @Override
    public boolean isTableAvailable(int tableNumber, String bookingDate, String bookingTime) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE table_number = ? AND booking_date = ? AND booking_time = ? AND status != 'cancelled'";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tableNumber);
            pstmt.setString(2, bookingDate);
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
    
    @Override
    public List<Integer> getAvailableTables(String bookingDate, String bookingTime, int numberOfGuests) {
        List<Integer> availableTables = new ArrayList<>();
        
        // Determine table capacity requirements
        int minSeats;
        if (numberOfGuests <= 2) {
            minSeats = 2;
        } else if (numberOfGuests <= 4) {
            minSeats = 4;
        } else if (numberOfGuests <= 6) {
            minSeats = 6;
        } else {
            minSeats = 8;
        }
        
        // Get all tables that can accommodate the guests
        String sql = "SELECT DISTINCT table_number FROM bookings WHERE booking_date = ? AND booking_time = ? AND status != 'cancelled'";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, bookingDate);
            pstmt.setString(2, bookingTime);
            ResultSet rs = pstmt.executeQuery();
            
            List<Integer> bookedTables = new ArrayList<>();
            while (rs.next()) {
                bookedTables.add(rs.getInt("table_number"));
            }
            
            // Check tables 1-10 (assuming 10 tables total)
            for (int table = 1; table <= 10; table++) {
                if (!bookedTables.contains(table)) {
                    // Check if table has enough capacity (simplified)
                    // Tables 1-3: 2 seats, 4-6: 4 seats, 7-8: 6 seats, 9-10: 8 seats
                    int capacity;
                    if (table <= 3) capacity = 2;
                    else if (table <= 6) capacity = 4;
                    else if (table <= 8) capacity = 6;
                    else capacity = 8;
                    
                    if (capacity >= minSeats) {
                        availableTables.add(table);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return availableTables;
    }
    
    @Override
    public boolean isValidBookingDateTime(String bookingDate, String bookingTime) {
        // Add business hours validation logic
        String[] validTimes = {"12:00 PM", "12:30 PM", "01:00 PM", "01:30 PM", "02:00 PM", 
                               "06:00 PM", "06:30 PM", "07:00 PM", "07:30 PM", "08:00 PM", "08:30 PM", "09:00 PM"};
        
        for (String validTime : validTimes) {
            if (validTime.equals(bookingTime)) {
                return true;
            }
        }
        return false;
    }
    
    // ========== Statistics Methods ==========
    
    @Override
    public int getBookingCountByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status = ?";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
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
    
    @Override
    public int getTotalBookingsCount() {
        String sql = "SELECT COUNT(*) FROM bookings";
        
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
    public List<Booking> getTodaysBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE DATE(booking_date) = CURDATE() ORDER BY booking_time ASC";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    @Override
    public List<Booking> getUpcomingBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE booking_date >= CURDATE() AND status NOT IN ('cancelled', 'completed') ORDER BY booking_date ASC, booking_time ASC";
        
        try (Connection conn = DbConfig.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    @Override
    public int getPendingBookingsCount() {
        return getBookingCountByStatus("pending");
    }
    
    // ========== Private Helper Methods ==========
    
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