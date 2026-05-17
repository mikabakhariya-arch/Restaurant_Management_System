package com.Resturant.model;

import java.sql.Timestamp;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // ========== Order Fields ==========
    private int orderId;
    private int userId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private Timestamp orderDate;
    private double totalAmount;
    private String status;
    private String specialRequests;
    private Integer tableNumber;
    private String paymentMethod;
    private String paymentStatus;
    private Timestamp createdAt;
    
    // ========== Order Items (For displaying items in order) ==========
    private List<OrderItem> orderItems;
    
    // ========== Constructors ==========
    
    public Order() {
        this.orderItems = new ArrayList<>();
    }
    
    public Order(int userId, double totalAmount, String status) {
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderItems = new ArrayList<>();
    }
    
    public Order(int userId, String customerName, String customerEmail, String customerPhone, 
                 double totalAmount, String specialRequests, Integer tableNumber) {
        this.userId = userId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.totalAmount = totalAmount;
        this.specialRequests = specialRequests;
        this.tableNumber = tableNumber;
        this.status = "pending";
        this.paymentMethod = "cash";
        this.paymentStatus = "pending";
        this.orderItems = new ArrayList<>();
    }
    
    // ========== Getters ==========
    
    public int getOrderId() {
        return orderId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public String getCustomerEmail() {
        return customerEmail;
    }
    
    public String getCustomerPhone() {
        return customerPhone;
    }
    
    public Timestamp getOrderDate() {
        return orderDate;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public Integer getTableNumber() {
        return tableNumber;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }
    
    // ========== Setters ==========
    
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }
    
    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }
    
    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    public void setTableNumber(Integer tableNumber) {
        this.tableNumber = tableNumber;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }
    
    // ========== Helper Methods - Formatting ==========
    
    /**
     * Returns formatted total amount with dollar sign
     * Example: 58.00 -> "$58.00"
     */
    public String getFormattedTotalAmount() {
        DecimalFormat df = new DecimalFormat("#.00");
        return "$" + df.format(totalAmount);
    }
    
    /**
     * Returns formatted order date
     * Example: 2024-05-01 14:30:00 -> "May 01, 2024"
     */
    public String getFormattedOrderDate() {
        if (orderDate == null) return "N/A";
        return new SimpleDateFormat("MMM dd, yyyy").format(orderDate);
    }
    
    /**
     * Returns formatted order date with time
     * Example: 2024-05-01 14:30:00 -> "May 01, 2024 at 02:30 PM"
     */
    public String getFormattedOrderDateTime() {
        if (orderDate == null) return "N/A";
        return new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a").format(orderDate);
    }
    
    /**
     * Returns formatted order date for database
     */
    public String getFormattedOrderDateForInput() {
        if (orderDate == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd").format(orderDate);
    }
    
    // ========== Helper Methods - Status ==========
    
    /**
     * Returns CSS class for status badge
     */
    public String getStatusBadgeClass() {
        switch (status) {
            case "pending": return "badge-warning";
            case "confirmed": return "badge-info";
            case "preparing": return "badge-primary";
            case "ready": return "badge-secondary";
            case "completed": return "badge-success";
            case "cancelled": return "badge-danger";
            default: return "badge-light";
        }
    }
    
    /**
     * Returns status text for display
     */
    public String getStatusText() {
        switch (status) {
            case "pending": return "Pending";
            case "confirmed": return "Confirmed";
            case "preparing": return "Preparing";
            case "ready": return "Ready for Pickup";
            case "completed": return "Completed";
            case "cancelled": return "Cancelled";
            default: return status;
        }
    }
    
    /**
     * Returns payment status badge class
     */
    public String getPaymentStatusBadgeClass() {
        switch (paymentStatus) {
            case "paid": return "badge-success";
            case "pending": return "badge-warning";
            case "failed": return "badge-danger";
            default: return "badge-light";
        }
    }
    
    /**
     * Returns payment status text
     */
    public String getPaymentStatusText() {
        switch (paymentStatus) {
            case "paid": return "Paid";
            case "pending": return "Pending";
            case "failed": return "Failed";
            default: return paymentStatus;
        }
    }
    
    // ========== Helper Methods - Status Checks ==========
    
    public boolean isPending() {
        return "pending".equals(status);
    }
    
    public boolean isConfirmed() {
        return "confirmed".equals(status);
    }
    
    public boolean isPreparing() {
        return "preparing".equals(status);
    }
    
    public boolean isReady() {
        return "ready".equals(status);
    }
    
    public boolean isCompleted() {
        return "completed".equals(status);
    }
    
    public boolean isCancelled() {
        return "cancelled".equals(status);
    }
    
    public boolean isPaid() {
        return "paid".equals(paymentStatus);
    }
    
    public boolean isDineIn() {
        return tableNumber != null && tableNumber > 0;
    }
    
    // ========== Helper Methods - Order Items ==========
    
    /**
     * Adds an item to the order
     */
    public void addOrderItem(OrderItem item) {
        if (orderItems == null) {
            orderItems = new ArrayList<>();
        }
        orderItems.add(item);
    }
    
    /**
     * Removes an item from the order
     */
    public void removeOrderItem(OrderItem item) {
        if (orderItems != null) {
            orderItems.remove(item);
        }
    }
    
    /**
     * Removes an item by index
     */
    public void removeOrderItem(int index) {
        if (orderItems != null && index >= 0 && index < orderItems.size()) {
            orderItems.remove(index);
        }
    }
    
    /**
     * Returns the number of items in the order
     */
    public int getItemCount() {
        return orderItems != null ? orderItems.size() : 0;
    }
    
    /**
     * Returns the total quantity of all items
     */
    public int getTotalQuantity() {
        if (orderItems == null) return 0;
        return orderItems.stream().mapToInt(OrderItem::getQuantity).sum();
    }
    
    /**
     * Calculates subtotal from order items
     */
    public double calculateSubtotal() {
        if (orderItems == null) return 0.0;
        return orderItems.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }
    
    /**
     * Updates total amount based on order items
     */
    public void updateTotalAmount() {
        this.totalAmount = calculateSubtotal();
    }
    
    /**
     * Clears all items from order
     */
    public void clearOrderItems() {
        if (orderItems != null) {
            orderItems.clear();
        }
    }
    
    // ========== Helper Methods - Next Status ==========
    
    /**
     * Returns the next available status
     */
    public String getNextStatus() {
        switch (status) {
            case "pending": return "confirmed";
            case "confirmed": return "preparing";
            case "preparing": return "ready";
            case "ready": return "completed";
            default: return status;
        }
    }
    
    /**
     * Returns the previous available status
     */
    public String getPreviousStatus() {
        switch (status) {
            case "confirmed": return "pending";
            case "preparing": return "confirmed";
            case "ready": return "preparing";
            case "completed": return "ready";
            default: return status;
        }
    }
    
    /**
     * Checks if status can be changed
     */
    public boolean canChangeStatus() {
        return !isCompleted() && !isCancelled();
    }
    
    /**
     * Returns all available statuses for dropdown
     */
    public static String[] getAllStatuses() {
        return new String[]{"pending", "confirmed", "preparing", "ready", "completed", "cancelled"};
    }
    
    /**
     * Returns available statuses for update (excluding certain statuses)
     */
    public String[] getUpdatableStatuses() {
        if (isCompleted() || isCancelled()) {
            return new String[]{status};
        }
        return getAllStatuses();
    }
    
    // ========== Override Methods ==========
    
    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", customerName='" + customerName + '\'' +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Order order = (Order) obj;
        return orderId == order.orderId;
    }
    
    @Override
    public int hashCode() {
        return orderId;
    }

	public void setItemId(int int1) {
		// TODO Auto-generated method stub
		
	}

	public void setMenuItemName(String string) {
		// TODO Auto-generated method stub
		
	}

	public void setQuantity(int int1) {
		// TODO Auto-generated method stub
		
	}
}