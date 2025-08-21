package com.diueduentry.service;

import com.diueduentry.Enum.Role; // Import the Role enum
import com.diueduentry.model.User;
import com.diueduentry.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user. This is the central logic point.
     * It encodes the password and sets the default role.
     */
    public User registerUser(User user) {
        // Encode the plain-text password from the form
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        // Set default role to USER
        user.setRole(Role.USER);

        // Note: The isEnabled() method in your new User model always returns true,
        // so we don't need to set an 'enabled' field anymore.

        return userRepository.save(user);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}