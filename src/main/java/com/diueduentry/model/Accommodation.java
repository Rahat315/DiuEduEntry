package com.diueduentry.model;

public class Accommodation {
    private String id;
    private String name;
    private String location;
    private String type;
    private double price;
    private boolean available;
    private String imageUrl; // For future image integration

    // Constructor
    public Accommodation(String id, String name, String location, String type, double price, boolean available, String imageUrl) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.type = type;
        this.price = price;
        this.available = available;
        this.imageUrl = imageUrl;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}