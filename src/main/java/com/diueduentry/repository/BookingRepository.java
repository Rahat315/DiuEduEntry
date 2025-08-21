package com.diueduentry.repository;

import com.diueduentry.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Find bookings by email, ordered by booking date (newest first)
     */
    List<Booking> findByEmailOrderByBookingDateDesc(String email);

    /**
     * Find bookings by shelter ID, ordered by booking date (newest first)
     */
    List<Booking> findByShelterIdOrderByBookingDateDesc(Long shelterId);

    /**
     * Find bookings by status, ordered by booking date (newest first)
     */
    List<Booking> findByStatusOrderByBookingDateDesc(String status);

    /**
     * Find all bookings ordered by booking date (newest first)
     */
    List<Booking> findAllByOrderByBookingDateDesc();

    /**
     * Find bookings by check-in date and status
     */
    List<Booking> findByCheckInDateAndStatus(LocalDate checkInDate, String status);

    /**
     * Find bookings by check-in date range and status
     */
    List<Booking> findByCheckInDateBetweenAndStatus(LocalDate startDate, LocalDate endDate, String status);

    /**
     * Find bookings by shelter ID and status list
     */
    List<Booking> findByShelterIdAndStatusIn(Long shelterId, List<String> statuses);

    /**
     * Find bookings by status list
     */
    List<Booking> findByStatusIn(List<String> statuses);

    /**
     * Count bookings by status
     */
    long countByStatus(String status);

    /**
     * Find bookings by booking date range
     */
    List<Booking> findByBookingDateBetweenOrderByBookingDateDesc(LocalDate startDate, LocalDate endDate);

    /**
     * Search bookings by customer details (name or email)
     */
    List<Booking> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName, String lastName, String email);

    /**
     * Find bookings by phone number
     */
    List<Booking> findByPhone(String phone);

    /**
     * Find bookings by student ID
     */
    List<Booking> findByStudentId(String studentId);

    /**
     * Find bookings that are expiring soon (check-out date within specified days)
     * FIXED - Using native MySQL query with correct table name 'bookings'
     */
    @Query(value = """
        SELECT * FROM bookings b 
        WHERE b.status IN (:statuses) 
        AND DATE_ADD(b.check_in_date, INTERVAL b.duration MONTH) 
        BETWEEN :startDate AND :endDate
        """, nativeQuery = true)
    List<Booking> findExpiringBookings(@Param("statuses") List<String> statuses,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    /**
     * Find conflicting bookings for a shelter within a date range
     * FIXED - Using native MySQL query with correct table name 'bookings'
     */
    @Query(value = """
        SELECT * FROM bookings b 
        WHERE b.shelter_id = :shelterId 
        AND b.status IN (:statuses) 
        AND (b.check_in_date < :checkOutDate 
        AND DATE_ADD(b.check_in_date, INTERVAL b.duration MONTH) > :checkInDate)
        """, nativeQuery = true)
    List<Booking> findConflictingBookings(@Param("shelterId") Long shelterId,
                                          @Param("checkInDate") LocalDate checkInDate,
                                          @Param("checkOutDate") LocalDate checkOutDate,
                                          @Param("statuses") List<String> statuses);

    /**
     * Find bookings by shelter location
     */
    List<Booking> findByShelterLocationOrderByBookingDateDesc(String shelterLocation);

    /**
     * Get monthly booking statistics
     */
    @Query("SELECT YEAR(b.bookingDate), MONTH(b.bookingDate), COUNT(b) " +
            "FROM Booking b " +
            "WHERE b.bookingDate >= :startDate " +
            "GROUP BY YEAR(b.bookingDate), MONTH(b.bookingDate) " +
            "ORDER BY YEAR(b.bookingDate) DESC, MONTH(b.bookingDate) DESC")
    List<Object[]> getMonthlyBookingStats(@Param("startDate") LocalDate startDate);

    /**
     * Get revenue by month
     */
    @Query("SELECT YEAR(b.bookingDate), MONTH(b.bookingDate), SUM(b.totalCost) " +
            "FROM Booking b " +
            "WHERE b.status IN :statuses AND b.bookingDate >= :startDate " +
            "GROUP BY YEAR(b.bookingDate), MONTH(b.bookingDate) " +
            "ORDER BY YEAR(b.bookingDate) DESC, MONTH(b.bookingDate) DESC")
    List<Object[]> getMonthlyRevenue(@Param("statuses") List<String> statuses,
                                     @Param("startDate") LocalDate startDate);

    /**
     * Find top customers by number of bookings
     */
    @Query("SELECT b.email, b.firstName, b.lastName, COUNT(b) as bookingCount " +
            "FROM Booking b " +
            "GROUP BY b.email, b.firstName, b.lastName " +
            "ORDER BY bookingCount DESC")
    List<Object[]> findTopCustomers();

    /**
     * Find bookings with specific room type
     */
    List<Booking> findByRoomTypeOrderByBookingDateDesc(String roomType);

    /**
     * Find bookings by duration
     */
    List<Booking> findByDurationOrderByBookingDateDesc(Integer duration);

    /**
     * Find bookings created today
     */
    List<Booking> findByBookingDate(LocalDate bookingDate);

    /**
     * Find bookings with emergency contacts
     */
    List<Booking> findByEmergencyContactNameIsNotNullOrderByBookingDateDesc();

    /**
     * Find bookings without emergency contacts
     */
    List<Booking> findByEmergencyContactNameIsNullOrderByBookingDateDesc();

    /**
     * Count total bookings for a specific shelter
     */
    long countByShelterId(Long shelterId);

    /**
     * Find bookings by email and status
     */
    List<Booking> findByEmailAndStatusOrderByBookingDateDesc(String email, String status);

    /**
     * Find bookings with special requests
     */
    List<Booking> findBySpecialRequestsIsNotNullAndSpecialRequestsNotOrderByBookingDateDesc(String emptyString);

    /**
     * Get average booking duration
     */
    @Query("SELECT AVG(b.duration) FROM Booking b WHERE b.status IN :statuses")
    Double getAverageBookingDuration(@Param("statuses") List<String> statuses);

    /**
     * Get total revenue
     */
    @Query("SELECT SUM(b.totalCost) FROM Booking b WHERE b.status IN :statuses")
    Double getTotalRevenue(@Param("statuses") List<String> statuses);

    /**
     * Find bookings by year
     */
    @Query("SELECT b FROM Booking b WHERE YEAR(b.bookingDate) = :year ORDER BY b.bookingDate DESC")
    List<Booking> findBookingsByYear(@Param("year") int year);

    /**
     * Find most booked shelters
     */
    @Query("SELECT b.shelterId, b.shelterName, b.shelterLocation, COUNT(b) as bookingCount " +
            "FROM Booking b " +
            "GROUP BY b.shelterId, b.shelterName, b.shelterLocation " +
            "ORDER BY bookingCount DESC")
    List<Object[]> findMostBookedShelters();

    /**
     * Check if email has any active booking
     */
    boolean existsByEmailAndStatusIn(String email, List<String> statuses);

    /**
     * Delete bookings older than specified date (for cleanup)
     */
    void deleteByBookingDateBeforeAndStatus(LocalDate date, String status);
}