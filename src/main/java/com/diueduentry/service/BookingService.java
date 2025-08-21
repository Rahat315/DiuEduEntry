package com.diueduentry.service;

import com.diueduentry.model.Booking;
import com.diueduentry.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    // Basic CRUD Operations
    public Booking saveBooking(Booking booking) {
        return bookingRepository.save(booking);
    }

    public Booking findById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    public Optional<Booking> findByIdOptional(Long id) {
        return bookingRepository.findById(id);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByBookingDateDesc();
    }

    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }

    // Email-based queries
    public List<Booking> findBookingsByEmail(String email) {
        return bookingRepository.findByEmailOrderByBookingDateDesc(email);
    }

    public List<Booking> findBookingsByEmailAndStatus(String email, String status) {
        return bookingRepository.findByEmailAndStatusOrderByBookingDateDesc(email, status);
    }

    // Shelter-based queries
    public List<Booking> findBookingsByShelterId(Long shelterId) {
        return bookingRepository.findByShelterIdOrderByBookingDateDesc(shelterId);
    }

    public List<Booking> findBookingsByShelterLocation(String location) {
        return bookingRepository.findByShelterLocationOrderByBookingDateDesc(location);
    }

    public long countBookingsByShelterId(Long shelterId) {
        return bookingRepository.countByShelterId(shelterId);
    }

    // Status-based queries
    public List<Booking> findBookingsByStatus(String status) {
        return bookingRepository.findByStatusOrderByBookingDateDesc(status);
    }

    public List<Booking> findBookingsByStatuses(List<String> statuses) {
        return bookingRepository.findByStatusIn(statuses);
    }

    public long countBookingsByStatus(String status) {
        return bookingRepository.countByStatus(status);
    }

    // Active bookings (non-cancelled, non-completed)
    public List<Booking> findActiveBookings() {
        List<String> activeStatuses = Arrays.asList("PENDING", "CONFIRMED", "CHECKED_IN");
        return bookingRepository.findByStatusIn(activeStatuses);
    }

    public boolean hasActiveBooking(String email) {
        List<String> activeStatuses = Arrays.asList("PENDING", "CONFIRMED", "CHECKED_IN");
        return bookingRepository.existsByEmailAndStatusIn(email, activeStatuses);
    }

    // Date-based queries
    public List<Booking> findBookingsByCheckInDate(LocalDate checkInDate, String status) {
        return bookingRepository.findByCheckInDateAndStatus(checkInDate, status);
    }

    public List<Booking> findBookingsByDateRange(LocalDate startDate, LocalDate endDate, String status) {
        return bookingRepository.findByCheckInDateBetweenAndStatus(startDate, endDate, status);
    }

    public List<Booking> findBookingsCreatedToday() {
        return bookingRepository.findByBookingDate(LocalDate.now());
    }

    public List<Booking> findBookingsByYear(int year) {
        return bookingRepository.findBookingsByYear(year);
    }

    // Search functionality
    public List<Booking> searchBookings(String searchTerm) {
        return bookingRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                searchTerm, searchTerm, searchTerm);
    }

    public List<Booking> findBookingsByPhone(String phone) {
        return bookingRepository.findByPhone(phone);
    }

    public List<Booking> findBookingsByStudentId(String studentId) {
        return bookingRepository.findByStudentId(studentId);
    }

    // Room and duration queries
    public List<Booking> findBookingsByRoomType(String roomType) {
        return bookingRepository.findByRoomTypeOrderByBookingDateDesc(roomType);
    }

    public List<Booking> findBookingsByDuration(Integer duration) {
        return bookingRepository.findByDurationOrderByBookingDateDesc(duration);
    }

    // Emergency contact queries
    public List<Booking> findBookingsWithEmergencyContacts() {
        return bookingRepository.findByEmergencyContactNameIsNotNullOrderByBookingDateDesc();
    }

    public List<Booking> findBookingsWithoutEmergencyContacts() {
        return bookingRepository.findByEmergencyContactNameIsNullOrderByBookingDateDesc();
    }

    // Special requests
    public List<Booking> findBookingsWithSpecialRequests() {
        return bookingRepository.findBySpecialRequestsIsNotNullAndSpecialRequestsNotOrderByBookingDateDesc("");
    }

    // Conflict checking
    public List<Booking> findConflictingBookings(Long shelterId, LocalDate checkInDate, LocalDate checkOutDate) {
        List<String> activeStatuses = Arrays.asList("PENDING", "CONFIRMED", "CHECKED_IN");
        try {
            return bookingRepository.findConflictingBookings(shelterId, checkInDate, checkOutDate, activeStatuses);
        } catch (Exception e) {
            // Fallback to Java-based conflict checking if database function fails
            return findConflictingBookingsJava(shelterId, checkInDate, checkOutDate);
        }
    }

    public boolean hasConflictingBookings(Long shelterId, LocalDate checkInDate, Integer duration) {
        LocalDate checkOutDate = checkInDate.plusMonths(duration);
        List<Booking> conflicts = findConflictingBookings(shelterId, checkInDate, checkOutDate);
        return !conflicts.isEmpty();
    }

    // Java-based conflict checking (fallback method)
    private List<Booking> findConflictingBookingsJava(Long shelterId, LocalDate checkInDate, LocalDate checkOutDate) {
        List<String> activeStatuses = Arrays.asList("PENDING", "CONFIRMED", "CHECKED_IN");
        List<Booking> shelterBookings = bookingRepository.findByShelterIdAndStatusIn(shelterId, activeStatuses);

        return shelterBookings.stream()
                .filter(booking -> {
                    LocalDate existingCheckIn = booking.getCheckInDate();
                    LocalDate existingCheckOut = existingCheckIn.plusMonths(booking.getDuration());

                    // Check if dates overlap: new booking starts before existing ends AND new booking ends after existing starts
                    return checkInDate.isBefore(existingCheckOut) && checkOutDate.isAfter(existingCheckIn);
                })
                .collect(Collectors.toList());
    }

    // Expiring bookings
    public List<Booking> findExpiringBookings(int daysFromNow) {
        List<String> activeStatuses = Arrays.asList("CONFIRMED", "CHECKED_IN");
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(daysFromNow);

        try {
            return bookingRepository.findExpiringBookings(activeStatuses, startDate, endDate);
        } catch (Exception e) {
            // Fallback: get all active bookings and filter in Java
            return findExpiringBookingsJava(daysFromNow);
        }
    }

    private List<Booking> findExpiringBookingsJava(int daysFromNow) {
        List<String> activeStatuses = Arrays.asList("CONFIRMED", "CHECKED_IN");
        List<Booking> activeBookings = bookingRepository.findByStatusIn(activeStatuses);
        LocalDate cutoffDate = LocalDate.now().plusDays(daysFromNow);

        return activeBookings.stream()
                .filter(booking -> {
                    LocalDate checkOutDate = booking.getCheckInDate().plusMonths(booking.getDuration());
                    return checkOutDate.isBefore(cutoffDate) || checkOutDate.isEqual(cutoffDate);
                })
                .collect(Collectors.toList());
    }

    // Business operations
    public Booking updateBookingStatus(Long id, String status) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            booking.setStatus(status);
            return bookingRepository.save(booking);
        }
        return null;
    }

    public boolean cancelBooking(Long id) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            if (canBeCancelled(booking)) {
                booking.setStatus("CANCELLED");
                bookingRepository.save(booking);
                return true;
            }
        }
        return false;
    }

    private boolean canBeCancelled(Booking booking) {
        String status = booking.getStatus();
        return !"COMPLETED".equals(status) && !"CANCELLED".equals(status);
    }

    // Statistics and Analytics
    public List<Object[]> getMonthlyBookingStats(LocalDate startDate) {
        return bookingRepository.getMonthlyBookingStats(startDate);
    }

    public List<Object[]> getMonthlyRevenue(LocalDate startDate) {
        List<String> revenueStatuses = Arrays.asList("CONFIRMED", "CHECKED_IN", "COMPLETED");
        return bookingRepository.getMonthlyRevenue(revenueStatuses, startDate);
    }

    public List<Object[]> getTopCustomers() {
        return bookingRepository.findTopCustomers();
    }

    public List<Object[]> getMostBookedShelters() {
        return bookingRepository.findMostBookedShelters();
    }

    public Double getAverageBookingDuration() {
        List<String> completedStatuses = Arrays.asList("CONFIRMED", "CHECKED_IN", "COMPLETED");
        return bookingRepository.getAverageBookingDuration(completedStatuses);
    }

    public Double getTotalRevenue() {
        List<String> revenueStatuses = Arrays.asList("CONFIRMED", "CHECKED_IN", "COMPLETED");
        return bookingRepository.getTotalRevenue(revenueStatuses);
    }

    // Utility methods
    public LocalDate calculateCheckOutDate(LocalDate checkInDate, Integer duration) {
        return checkInDate.plusMonths(duration);
    }

    public boolean isValidStatus(String status) {
        return status != null && Arrays.asList("PENDING", "CONFIRMED", "CHECKED_IN", "COMPLETED", "CANCELLED").contains(status);
    }

    // Cleanup operations (use with caution)
    @Transactional
    public void deleteOldCancelledBookings(int daysOld) {
        LocalDate cutoffDate = LocalDate.now().minusDays(daysOld);
        bookingRepository.deleteByBookingDateBeforeAndStatus(cutoffDate, "CANCELLED");
    }

    // Booking validation
    public BookingValidationResult validateBooking(Long shelterId, String email, LocalDate checkInDate, Integer duration) {
        // Check if user already has an active booking
        if (hasActiveBooking(email)) {
            return new BookingValidationResult(false, "You already have an active booking. Please complete or cancel it before making a new booking.");
        }

        // Check for conflicts
        if (hasConflictingBookings(shelterId, checkInDate, duration)) {
            return new BookingValidationResult(false, "The selected dates conflict with existing bookings for this shelter.");
        }

        // Check if check-in date is in the past
        if (checkInDate.isBefore(LocalDate.now())) {
            return new BookingValidationResult(false, "Check-in date cannot be in the past.");
        }

        // Check if duration is reasonable (e.g., not more than 12 months)
        if (duration <= 0 || duration > 12) {
            return new BookingValidationResult(false, "Duration must be between 1 and 12 months.");
        }

        return new BookingValidationResult(true, "Booking is valid.");
    }

    // Inner class for validation results
    public static class BookingValidationResult {
        private final boolean valid;
        private final String message;

        public BookingValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
    }
}