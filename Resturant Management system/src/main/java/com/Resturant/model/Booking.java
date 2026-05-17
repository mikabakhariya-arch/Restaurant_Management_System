package com.Resturant.model;

import java.sql.Timestamp;
import java.io.Serializable;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int bookingId;
    private int userId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private int numberOfGuests;
    private Timestamp bookingDate;
    private String bookingTime;
    private String specialRequests;
    private int tableNumber;
    private String status;
    private Timestamp createdAt;
    
    // Constructors
    public Booking() {}
    
    public Booking(int userId, String customerName, String customerEmail, String customerPhone, 
                   int numberOfGuests, Timestamp bookingDate, String bookingTime, 
                   String specialRequests, int tableNumber) {
        this.userId = userId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.numberOfGuests = numberOfGuests;
        this.bookingDate = bookingDate;
        this.bookingTime = bookingTime;
        this.specialRequests = specialRequests;
        this.tableNumber = tableNumber;
        this.status = "pending";
    }
    
    // Getters
    public int getBookingId() { return bookingId; }
    public int getUserId() { return userId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public Timestamp getBookingDate() { return bookingDate; }
    public String getBookingTime() { return bookingTime; }
    public String getSpecialRequests() { return specialRequests; }
    public int getTableNumber() { return tableNumber; }
    public String getStatus() { return status; }
    public Timestamp getCreatedAt() { return createdAt; }
    
    // Setters
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public void setNumberOfGuests(int numberOfGuests) { this.numberOfGuests = numberOfGuests; }
    public void setBookingDate(Timestamp bookingDate) { this.bookingDate = bookingDate; }
    public void setBookingTime(String bookingTime) { this.bookingTime = bookingTime; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    // Helper methods
    public String getFormattedBookingDate() {
        if (bookingDate == null) return "N/A";
        return new java.text.SimpleDateFormat("MMM dd, yyyy").format(bookingDate);
    }
    
    public String getFormattedBookingDateTime() {
        if (bookingDate == null) return "N/A";
        return new java.text.SimpleDateFormat("MMM dd, yyyy").format(bookingDate) + " at " + bookingTime;
    }
    
    public String getStatusBadgeClass() {
        switch (status) {
            case "pending": return "badge-warning";
            case "confirmed": return "badge-success";
            case "cancelled": return "badge-danger";
            case "completed": return "badge-info";
            default: return "badge-secondary";
        }
    }
    
    public boolean isPending() {
        return "pending".equals(status);
    }
    
    public boolean isConfirmed() {
        return "confirmed".equals(status);
    }
    
    public boolean isCancelled() {
        return "cancelled".equals(status);
    }
}