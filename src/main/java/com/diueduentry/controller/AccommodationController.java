package com.diueduentry.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccommodationController {

    // Removed duplicate /signup mapping - handled by AuthController

    @GetMapping("/admission_help")
    public String help() {
        return "admission_help";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}