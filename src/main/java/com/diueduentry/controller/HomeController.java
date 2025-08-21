package com.diueduentry.controller;

import com.diueduentry.model.Shelter;
import com.diueduentry.repository.ShelterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private ShelterRepository shelterRepository;

    // Home page: show all shelters
    @GetMapping({"/", "/home", "/index"})
    public String home(Model model) {
        List<Shelter> shelters = shelterRepository.findAll();
        model.addAttribute("shelters", shelters);
        return "index";
    }

    // Shelter page: show all shelters
    @GetMapping("/shelter")
    public String findShelter(Model model) {
        List<Shelter> shelters = shelterRepository.findAll();
        model.addAttribute("shelters", shelters);
        return "shelter";
    }

    // Search handler: filter by location, date, and budget
    @GetMapping("/search")
    public String searchShelters(
            @RequestParam("location") String location,
            @RequestParam("checkIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("budget") double budget,
            Model model
    ) {
        // Using LessThanEqual: find shelters available from date <= check-in date
        List<Shelter> shelters = shelterRepository
                .findByLocationIgnoreCaseAndAvailableDateLessThanEqualAndRentLessThanEqual(location, checkIn, budget);

        // Alternative: Use custom query (uncomment if preferred)
        // List<Shelter> shelters = shelterRepository.findAvailableShelters(location, checkIn, budget);

        model.addAttribute("shelters", shelters);
        model.addAttribute("location", location);
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("budget", budget);

        if (shelters.isEmpty()) {
            model.addAttribute("noResultsMessage", "No shelters found for your search criteria.");
        }

        return "search-results"; // Return dedicated search results page
    }
}