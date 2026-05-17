package com.Resturant.service;

import com.Resturant.model.Booking;
import java.util.List;

/**
 * Booking Service Interface
 * Defines all booking-related business operations
 */
public interface BookingService {
    
    // ========== Booking Management ==========
    
    /**
     * Create a new booking
     * @param booking Booking to create
     * @return true if creation successful
     */
    boolean createBooking(Booking booking);
    
    /**
     * Get booking by ID
     * @param bookingId booking ID
     * @return Booking object
     */
    Booking getBookingById(int bookingId);
    
    /**
     * Get all bookings
     * @return List of all bookings
     */
    List<Booking> getAllBookings();
    
    /**
     * Get bookings by user ID
     * @param userId user ID
     * @return List of user's bookings
     */
    List<Booking> getBookingsByUserId(int userId);
    
    /**
     * Get bookings by status
     * @param status booking status (pending, confirmed, cancelled, completed)
     * @return List of bookings with status
     */
    List<Booking> getBookingsByStatus(String status);
    
    /**
     * Get bookings by date
     * @param date booking date
     * @return List of bookings on date
     */
    List<Booking> getBookingsByDate(String date);
    
    /**
     * Update booking status
     * @param bookingId booking ID
     * @param status new status
     * @return true if update successful
     */
    boolean updateBookingStatus(int bookingId, String status);
    
    /**
     * Cancel booking
     * @param bookingId booking ID
     * @return true if cancellation successful
     */
    boolean cancelBooking(int bookingId);
    
    /**
     * Update booking details
     * @param booking Booking with updated information
     * @return true if update successful
     */
    boolean updateBooking(Booking booking);
    
    /**
     * Delete booking
     * @param bookingId booking ID
     * @return true if deletion successful
     */
    boolean deleteBooking(int bookingId);
    
    // ========== Availability Methods ==========
    
    /**
     * Check if table is available
     * @param tableNumber table number
     * @param bookingDate booking date
     * @param bookingTime booking time
     * @return true if table is available
     */
    boolean isTableAvailable(int tableNumber, String bookingDate, String bookingTime);
    
    /**
     * Get available tables for a given date and time
     * @param bookingDate booking date
     * @param bookingTime booking time
     * @param numberOfGuests number of guests
     * @return List of available table numbers
     */
    List<Integer> getAvailableTables(String bookingDate, String bookingTime, int numberOfGuests);
    
    /**
     * Check if date and time is within business hours
     * @param bookingDate booking date
     * @param bookingTime booking time
     * @return true if within business hours
     */
    boolean isValidBookingDateTime(String bookingDate, String bookingTime);
    
    // ========== Statistics Methods ==========
    
    /**
     * Get booking count by status
     * @param status booking status
     * @return count of bookings with status
     */
    int getBookingCountByStatus(String status);
    
    /**
     * Get total number of bookings
     * @return total bookings count
     */
    int getTotalBookingsCount();
    
    /**
     * Get today's bookings
     * @return List of today's bookings
     */
    List<Booking> getTodaysBookings();
    
    /**
     * Get upcoming bookings (future dates)
     * @return List of upcoming bookings
     */
    List<Booking> getUpcomingBookings();
    
    /**
     * Get pending bookings count
     * @return number of pending bookings
     */
    int getPendingBookingsCount();
}