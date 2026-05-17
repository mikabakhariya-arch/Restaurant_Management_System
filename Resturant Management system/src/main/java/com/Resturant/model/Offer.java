package com.Resturant.model;

import java.sql.Timestamp;
import java.io.Serializable;
import java.text.SimpleDateFormat;

public class Offer implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int offerId;
    private String title;
    private String description;
    private String discountType;
    private double discountValue;
    private String code;
    private Timestamp startDate;
    private Timestamp endDate;
    private String imageUrl;
    private String terms;
    private boolean isActive;
    private Timestamp createdAt;
    
    // Constructors
    public Offer() {}
    
    public Offer(String title, String description, String discountType, double discountValue, 
                 String code, Timestamp startDate, Timestamp endDate, String imageUrl, String terms) {
        this.title = title;
        this.description = description;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.code = code;
        this.startDate = startDate;
        this.endDate = endDate;
        this.imageUrl = imageUrl;
        this.terms = terms;
        this.isActive = true;
    }
    
    // Getters
    public int getOfferId() { return offerId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDiscountType() { return discountType; }
    public double getDiscountValue() { return discountValue; }
    public String getCode() { return code; }
    public Timestamp getStartDate() { return startDate; }
    public Timestamp getEndDate() { return endDate; }
    public String getImageUrl() { return imageUrl; }
    public String getTerms() { return terms; }
    public boolean isActive() { return isActive; }
    public Timestamp getCreatedAt() { return createdAt; }
    
    // Setters
    public void setOfferId(int offerId) { this.offerId = offerId; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setDiscountType(String discountType) { this.discountType = discountType; }
    public void setDiscountValue(double discountValue) { this.discountValue = discountValue; }
    public void setCode(String code) { this.code = code; }
    public void setStartDate(Timestamp startDate) { this.startDate = startDate; }
    public void setEndDate(Timestamp endDate) { this.endDate = endDate; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setTerms(String terms) { this.terms = terms; }
    public void setActive(boolean active) { isActive = active; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    // Helper methods
    public String getFormattedStartDate() {
        if (startDate == null) return "N/A";
        return new SimpleDateFormat("MMM dd, yyyy").format(startDate);
    }
    
    public String getFormattedEndDate() {
        if (endDate == null) return "N/A";
        return new SimpleDateFormat("MMM dd, yyyy").format(endDate);
    }
    
    public String getFormattedDiscount() {
        if ("percentage".equals(discountType)) {
            return (int) discountValue + "% OFF";
        } else {
            return "$" + String.format("%.2f", discountValue) + " OFF";
        }
    }
    
    public boolean isValid() {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return isActive && startDate != null && endDate != null && 
               now.after(startDate) && now.before(endDate);
    }
    
    public String getStatusBadgeClass() {
        if (!isActive) return "badge-danger";
        if (isValid()) return "badge-success";
        return "badge-warning";
    }
    
    public String getStatusText() {
        if (!isActive) return "Expired";
        if (isValid()) return "Active";
        return "Coming Soon";
    }
}