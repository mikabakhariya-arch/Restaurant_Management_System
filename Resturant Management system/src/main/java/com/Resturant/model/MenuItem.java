package com.Resturant.model;

import java.sql.Timestamp;

public class MenuItem {
    private int id;           // FIX: dashboard uses setId(), not setItemId()
    private String name;
    private String description;
    private double price;
    private String category;
    private String imageUrl;
    private String type;
    private String badgeText;
    private boolean isAvailable;  // FIX: dashboard uses setIsAvailable(), not setAvailable()
    private Timestamp createdAt;

    public MenuItem() {}

    // id (used by dashboard + home controllers)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Keep itemId as alias so MenuServlet still works
    public int getItemId() { return id; }
    public void setItemId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBadgeText() { return badgeText; }
    public void setBadgeText(String badgeText) { this.badgeText = badgeText; }

    // isAvailable (used by dashboard + home controllers)
    public boolean isAvailable() { return isAvailable; }
    public void setIsAvailable(boolean isAvailable) { this.isAvailable = isAvailable; }
    public void setAvailable(boolean available) { this.isAvailable = available; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}