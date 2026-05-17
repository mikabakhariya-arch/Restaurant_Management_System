package com.Resturant.model;

import java.io.Serializable;

public class Home implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int totalMenuItems;
    private int happyCustomers;
    private int yearsExperience;
    private String chefSpecialty;
    private int featuredItemsCount;
    private int activeOffersCount;
    private double averageRating;
    
    // Constructors
    public Home() {}
    
    public Home(int totalMenuItems, int happyCustomers, int yearsExperience, String chefSpecialty) {
        this.totalMenuItems = totalMenuItems;
        this.happyCustomers = happyCustomers;
        this.yearsExperience = yearsExperience;
        this.chefSpecialty = chefSpecialty;
    }
    
    // Getters
    public int getTotalMenuItems() { return totalMenuItems; }
    public int getHappyCustomers() { return happyCustomers; }
    public int getYearsExperience() { return yearsExperience; }
    public String getChefSpecialty() { return chefSpecialty; }
    public int getFeaturedItemsCount() { return featuredItemsCount; }
    public int getActiveOffersCount() { return activeOffersCount; }
    public double getAverageRating() { return averageRating; }
    
    // Setters
    public void setTotalMenuItems(int totalMenuItems) { this.totalMenuItems = totalMenuItems; }
    public void setHappyCustomers(int happyCustomers) { this.happyCustomers = happyCustomers; }
    public void setYearsExperience(int yearsExperience) { this.yearsExperience = yearsExperience; }
    public void setChefSpecialty(String chefSpecialty) { this.chefSpecialty = chefSpecialty; }
    public void setFeaturedItemsCount(int featuredItemsCount) { this.featuredItemsCount = featuredItemsCount; }
    public void setActiveOffersCount(int activeOffersCount) { this.activeOffersCount = activeOffersCount; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    
    // Helper method
    public String getFormattedAverageRating() {
        return String.format("%.1f", averageRating);
    }
    
    @Override
    public String toString() {
        return "HomeStats{" +
                "totalMenuItems=" + totalMenuItems +
                ", happyCustomers=" + happyCustomers +
                ", yearsExperience=" + yearsExperience +
                ", chefSpecialty='" + chefSpecialty + '\'' +
                '}';
    }
}