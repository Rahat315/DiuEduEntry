package com.diueduentry.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shelters")
public class Shelter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;             // Shelter name

    @Column(nullable = false)
    private String location;         // Location

    @Column(name = "available_date", nullable = false)
    private LocalDate availableDate; // Available from date

    @Column(nullable = false)
    private double rent;              // Rent price

    @Column(length = 1000)
    private String description;      // Description

    @Column(name = "photo_url")
    private String photoUrl;         // Path or URL to the photo

    @ElementCollection
    @CollectionTable(name = "shelter_amenities", joinColumns = @JoinColumn(name = "shelter_id"))
    @Column(name = "amenity")
    private List<String> amenities = new ArrayList<>(); // Added amenities field, initialized

    // Default constructor
    public Shelter() {}

    // Constructor with all fields (updated to include amenities)
    public Shelter(String name, String location, LocalDate availableDate, double rent, String description, String photoUrl, List<String> amenities) {
        this.name = name;
        this.location = location;
        this.availableDate = availableDate;
        this.rent = rent;
        this.description = description;
        this.photoUrl = photoUrl;
        this.amenities = amenities != null ? amenities : new ArrayList<>();
    }

    // Constructor without photoUrl (updated to include amenities)
    public Shelter(String name, String location, LocalDate availableDate, double rent, String description) {
        this.name = name;
        this.location = location;
        this.availableDate = availableDate;
        this.rent = rent;
        this.description = description;
        this.amenities = new ArrayList<>();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public LocalDate getAvailableDate() {
        return availableDate;
    }

    public void setAvailableDate(LocalDate availableDate) {
        this.availableDate = availableDate;
    }

    public double getRent() {
        return rent;
    }

    public void setRent(double rent) {
        this.rent = rent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    // Getter and setter for amenities
    public List<String> getAmenities() {
        return amenities;
    }

    public void setAmenities(List<String> amenities) {
        this.amenities = amenities != null ? amenities : new ArrayList<>();
    }

    // Utility methods
    public boolean isAvailableOn(LocalDate date) {
        return availableDate.isEqual(date) || availableDate.isBefore(date);
    }

    public String getFormattedAvailableDate() {
        return availableDate != null ? availableDate.toString() : "";
    }

    // toString method (updated to include amenities)
    @Override
    public String toString() {
        return "Shelter{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", availableDate=" + availableDate +
                ", rent=" + rent +
                ", description='" + description + '\'' +
                ", photoUrl='" + photoUrl + '\'' +
                ", amenities=" + amenities +
                '}';
    }

    // equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Shelter)) return false;
        Shelter shelter = (Shelter) o;
        return id != null && id.equals(shelter.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}