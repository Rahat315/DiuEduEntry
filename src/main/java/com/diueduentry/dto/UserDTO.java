package com.diueduentry.dto;

import com.diueduentry.model.User;

public class UserDTO {
    private Long id;
    private String email;
    private String fullName; // Renamed for consistency with the User entity
    private String role;

    public UserDTO() {}

    public UserDTO(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.fullName = user.getFullName(); // Use the correct getter from the User entity
        this.role = user.getRole().name(); // Convert enum to string
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // Updated getter and setter to match the new property name
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}