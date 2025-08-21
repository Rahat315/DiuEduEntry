package com.diueduentry.repository;

import com.diueduentry.model.Shelter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShelterRepository extends JpaRepository<Shelter, Long> {

    // Method using LessThanEqual (shelter available from date <= check-in date)
    List<Shelter> findByLocationIgnoreCaseAndAvailableDateLessThanEqualAndRentLessThanEqual(
            String location,
            LocalDate availableDate,
            double rent
    );

    // Alternative: Custom query for LessThanEqual
    @Query("SELECT s FROM Shelter s WHERE UPPER(s.location) LIKE UPPER(CONCAT('%', :location, '%')) " +
            "AND s.availableDate <= :checkInDate AND s.rent <= :budget")
    List<Shelter> findAvailableShelters(
            @Param("location") String location,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("budget") double budget
    );

    // Find by location only
    List<Shelter> findByLocationIgnoreCase(String location);

    // Find by rent range
    List<Shelter> findByRentLessThanEqual(double rent);
}