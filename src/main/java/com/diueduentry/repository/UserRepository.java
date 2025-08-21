// src/main/java/com/diueduentry/repository/UserRepository.java
package com.diueduentry.repository;

import com.diueduentry.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); // Updated to return Optional
}