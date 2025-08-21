package com.diueduentry.service;

import com.diueduentry.model.Shelter;
import com.diueduentry.repository.ShelterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ShelterService {

    @Autowired
    private ShelterRepository shelterRepository;

    // Get all shelters
    public List<Shelter> findAll() {
        return shelterRepository.findAll();
    }

    // Find shelter by ID
    public Optional<Shelter> findById(Long id) {
        return shelterRepository.findById(id);
    }

    // Save shelter
    public Shelter save(Shelter shelter) {
        return shelterRepository.save(shelter);
    }

    // Delete shelter
    public void deleteById(Long id) {
        shelterRepository.deleteById(id);
    }

    // Search shelters by location, available date, and budget
    public List<Shelter> searchShelters(String location, LocalDate checkIn, double budget) {
        // Using GreaterThanEqual: shelter available from date >= check-in date
        return shelterRepository
                .findByLocationIgnoreCaseAndAvailableDateLessThanEqualAndRentLessThanEqual(location, checkIn, budget);
    }

    // Alternative search method using custom query
    public List<Shelter> searchSheltersCustom(String location, LocalDate checkIn, double budget) {
        return shelterRepository.findAvailableShelters(location, checkIn, budget);
    }

    // Legacy method name support (if you have calls to this elsewhere)
    public List<Shelter> findByLocationAndDateAndBudget(String location, LocalDate checkIn, double budget) {
        return shelterRepository
                .findByLocationIgnoreCaseAndAvailableDateLessThanEqualAndRentLessThanEqual(location, checkIn, budget);
    }

    // Find by location only
    public List<Shelter> findByLocation(String location) {
        return shelterRepository.findByLocationIgnoreCase(location);
    }

    // Find by budget
    public List<Shelter> findByBudget(double budget) {
        return shelterRepository.findByRentLessThanEqual(budget);
    }
}