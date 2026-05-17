package com.Resturant.model;

import java.io.Serializable;
import java.text.DecimalFormat;

public class orderItems implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // ========== Fields ==========
    private int itemId;           // Primary key
    private int orderId;          // Foreign key to orders table
    private int menuItemId;       // Foreign key to menu_items table
    private String menuItemName;  // Denormalized field for easy display
    private int quantity;         // Quantity ordered
    private double unitPrice;     // Price at time of order
    private double subtotal;      // quantity * unitPrice
    
    // Additional fields for menu item details (for display purposes)
    private String menuItemCategory;
    private String menuItemImageUrl;
    private String menuItemDescription;
    
    // ========== Constructors ==========
    
    public orderItems() {}
    
    public orderItems(int menuItemId, String menuItemName, int quantity, double unitPrice) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
    }
    
    public orderItems(int menuItemId, String menuItemName, int quantity, double unitPrice, String menuItemCategory) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
        this.menuItemCategory = menuItemCategory;
    }
    
    public orderItems(int orderId, int menuItemId, String menuItemName, int quantity, double unitPrice, double subtotal) {
        this.orderId = orderId;
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }
    
    // ========== Getters ==========
    
    public int getItemId() {
        return itemId;
    }
    
    public int getOrderId() {
        return orderId;
    }
    
    public int getMenuItemId() {
        return menuItemId;
    }
    
    public String getMenuItemName() {
        return menuItemName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public double getUnitPrice() {
        return unitPrice;
    }
    
    public double getSubtotal() {
        return subtotal;
    }
    
    public String getMenuItemCategory() {
        return menuItemCategory;
    }
    
    public String getMenuItemImageUrl() {
        return menuItemImageUrl;
    }
    
    public String getMenuItemDescription() {
        return menuItemDescription;
    }
    
    // ========== Setters ==========
    
    public void setItemId(int itemId) {
        this.itemId = itemId;
    }
    
    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }
    
    public void setMenuItemId(int menuItemId) {
        this.menuItemId = menuItemId;
    }
    
    public void setMenuItemName(String menuItemName) {
        this.menuItemName = menuItemName;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.subtotal = this.quantity * this.unitPrice;
    }
    
    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        this.subtotal = this.quantity * this.unitPrice;
    }
    
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
    
    public void setMenuItemCategory(String menuItemCategory) {
        this.menuItemCategory = menuItemCategory;
    }
    
    public void setMenuItemImageUrl(String menuItemImageUrl) {
        this.menuItemImageUrl = menuItemImageUrl;
    }
    
    public void setMenuItemDescription(String menuItemDescription) {
        this.menuItemDescription = menuItemDescription;
    }
    
    // ========== Helper Methods - Formatting ==========
    
    /**
     * Returns formatted unit price with dollar sign
     * Example: 34.00 -> "$34.00"
     */
    public String getFormattedUnitPrice() {
        DecimalFormat df = new DecimalFormat("#.00");
        return "$" + df.format(unitPrice);
    }
    
    /**
     * Returns formatted subtotal with dollar sign
     * Example: 68.00 -> "$68.00"
     */
    public String getFormattedSubtotal() {
        DecimalFormat df = new DecimalFormat("#.00");
        return "$" + df.format(subtotal);
    }
    
    /**
     * Returns unit price as string without dollar sign
     */
    public String getUnitPriceAsString() {
        return String.format("%.2f", unitPrice);
    }
    
    /**
     * Returns subtotal as string without dollar sign
     */
    public String getSubtotalAsString() {
        return String.format("%.2f", subtotal);
    }
    
    // ========== Helper Methods - Calculations ==========
    
    /**
     * Recalculates subtotal based on quantity and unit price
     */
    public void recalculateSubtotal() {
        this.subtotal = this.quantity * this.unitPrice;
    }
    
    /**
     * Increases quantity by 1
     */
    public void incrementQuantity() {
        this.quantity++;
        recalculateSubtotal();
    }
    
    /**
     * Decreases quantity by 1 (minimum 1)
     */
    public void decrementQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            recalculateSubtotal();
        }
    }
    
    /**
     * Updates quantity to specific value
     */
    public void updateQuantity(int newQuantity) {
        if (newQuantity >= 1) {
            this.quantity = newQuantity;
            recalculateSubtotal();
        }
    }
    
    // ========== Helper Methods - Validation ==========
    
    /**
     * Checks if order item is valid
     */
    public boolean isValid() {
        return menuItemId > 0 && 
               menuItemName != null && !menuItemName.trim().isEmpty() &&
               quantity >= 1 &&
               unitPrice >= 0 &&
               subtotal >= 0;
    }
    
    /**
     * Checks if quantity is within valid range
     */
    public boolean isValidQuantity() {
        return quantity >= 1 && quantity <= 99;
    }
    
    // ========== Helper Methods - Display ==========
    
    /**
     * Returns quantity with "x" for display
     * Example: 2 -> "2x"
     */
    public String getQuantityDisplay() {
        return quantity + "x";
    }
    
    /**
     * Returns item summary for cart display
     */
    public String getCartSummary() {
        return quantity + "x " + menuItemName + " - " + getFormattedSubtotal();
    }
    
    /**
     * Returns category icon based on menu item category
     */
    public String getCategoryIcon() {
        if (menuItemCategory == null) return "🍽️";
        switch (menuItemCategory) {
            case "appetizers": return "🍔";
            case "main": return "🍽️";
            case "desserts": return "🍰";
            case "drinks": return "🍷";
            default: return "🍴";
        }
    }
    
    /**
     * Returns default image if none provided
     */
    public String getImageUrlOrDefault() {
        if (menuItemImageUrl != null && !menuItemImageUrl.isEmpty()) {
            return menuItemImageUrl;
        }
        if (menuItemCategory == null) {
            return "https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=100&h=100&fit=crop";
        }
        switch (menuItemCategory) {
            case "appetizers":
                return "https://images.unsplash.com/photo-1546069901-d2bfec3c6c5a?w=100&h=100&fit=crop";
            case "main":
                return "https://images.unsplash.com/photo-1546069901-d2bfec3c6c5a?w=100&h=100&fit=crop";
            case "desserts":
                return "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=100&h=100&fit=crop";
            case "drinks":
                return "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b?w=100&h=100&fit=crop";
            default:
                return "https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=100&h=100&fit=crop";
        }
    }
    
    // ========== Static Methods ==========
    
    /**
     * Creates an OrderItem from a MenuItem
     */
    public static orderItems fromMenuItem(MenuItem menuItem, int quantity) {
        orderItems item = new orderItems();
        item.setMenuItemId(menuItem.getId());
        item.setMenuItemName(menuItem.getName());
        item.setQuantity(quantity);
        item.setUnitPrice(menuItem.getPrice());
        item.setSubtotal(quantity * menuItem.getPrice());
        item.setMenuItemCategory(menuItem.getCategory());
        item.setMenuItemImageUrl(menuItem.getImageUrl());
        item.setMenuItemDescription(menuItem.getDescription());
        return item;
    }
    
    /**
     * Creates a copy of an OrderItem
     */
    public orderItems copy() {
        orderItems copy = new orderItems();
        copy.setItemId(this.itemId);
        copy.setOrderId(this.orderId);
        copy.setMenuItemId(this.menuItemId);
        copy.setMenuItemName(this.menuItemName);
        copy.setQuantity(this.quantity);
        copy.setUnitPrice(this.unitPrice);
        copy.setSubtotal(this.subtotal);
        copy.setMenuItemCategory(this.menuItemCategory);
        copy.setMenuItemImageUrl(this.menuItemImageUrl);
        copy.setMenuItemDescription(this.menuItemDescription);
        return copy;
    }
    
    // ========== Override Methods ==========
    
    @Override
    public String toString() {
        return "OrderItem{" +
                "itemId=" + itemId +
                ", orderId=" + orderId +
                ", menuItemId=" + menuItemId +
                ", menuItemName='" + menuItemName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        orderItems that = (orderItems) obj;
        return itemId == that.itemId;
    }
    
    @Override
    public int hashCode() {
        return itemId;
    }
}