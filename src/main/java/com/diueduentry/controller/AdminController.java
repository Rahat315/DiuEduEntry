package com.diueduentry.controller;

import com.diueduentry.model.User;
import com.diueduentry.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/admin") // All URLs in this controller will be prefixed with /admin
public class AdminController {

    // Inject the UserRepository to fetch user data. This is the correct repository to use.
    @Autowired
    private UserRepository userRepository;

    /**
     * Handles GET requests to "/admin" and displays the main admin panel.
     *
     * This method relies on Spring Security to ensure that only authenticated users with the
     * 'ADMIN' role can access it. It fetches the details of the logged-in admin and
     * passes them to the view template.
     *
     * @param model The Spring Model to add attributes to, for the view to use.
     * @param principal An object provided by Spring Security representing the logged-in user.
     * @return The name of the Thymeleaf template to render.
     */
    @GetMapping
    public String showAdminPanel(Model model, Principal principal) {
        // Safety check: if for some reason no user is logged in, redirect to the login page.
        if (principal == null) {
            return "redirect:/login";
        }

        // Get the username (which is the email in our application) from the Principal object.
        String userEmail = principal.getName();

        // Use the email to find the complete User object in the database.
        User loggedInUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found in database with email: " + userEmail));

        // Add the found User object to the model with the attribute name "user" (changed from "admin").
        model.addAttribute("user", loggedInUser);

        // Return the name of your HTML file.
        // This tells Thymeleaf to render "src/main/resources/templates/admin_panel.html".
        return "admin_panel";
    }
}