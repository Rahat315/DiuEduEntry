package com.diueduentry.service;

import com.diueduentry.model.Accommodation;
import com.diueduentry.model.SearchRequest;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccommodationService {
    // Mock data (replace with database later)
    private final List<Accommodation> accommodations = Arrays.asList(
            new Accommodation("1", "Sunrise Hostel", "Dhanmondi", "Hostel", 500, true, "images/hostel1.jpg"),
            new Accommodation("2", "Cozy Homestay", "Near DIU", "Homestay", 800, true, "images/homestay1.jpg"),
            new Accommodation("3", "DIU Dorm", "Near DIU", "Dormitory", 400, true, "images/dorm1.jpg")
    );

    public List<Accommodation> searchAccommodations(SearchRequest request) {
        return accommodations.stream()
                .filter(a -> a.isAvailable())
                .filter(a -> request.getLocation() == null || a.getLocation().equalsIgnoreCase(request.getLocation()))
                .filter(a -> request.getType() == null || a.getType().equalsIgnoreCase(request.getType()))
                .filter(a -> request.getBudget() <= 0 || a.getPrice() <= request.getBudget())
                // Add checkIn/checkOut filtering when date logic is implemented
                .collect(Collectors.toList());
    }
}