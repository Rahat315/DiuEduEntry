package com.diueduentry.controller;

import com.diueduentry.model.Booking;
import com.diueduentry.model.Shelter;
import com.diueduentry.service.BookingService;
import com.diueduentry.service.ShelterService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

@Controller
public class BookingController {

    private final ShelterService shelterService;
    private final BookingService bookingService;

    public BookingController(ShelterService shelterService, BookingService bookingService) {
        this.shelterService = shelterService;
        this.bookingService = bookingService;
    }

    // ✅ UPDATED: Changed URL pattern to match HTML form
    @GetMapping("/book/{shelterId}")
    public String showBookingPage(@PathVariable Long shelterId, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<Shelter> shelterOpt = shelterService.findById(shelterId);
            if (shelterOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Shelter not found!");
                return "redirect:/index";
            }

            Shelter shelter = shelterOpt.get();
            model.addAttribute("shelter", shelter);

            // Add some statistics for the shelter
            long totalBookings = bookingService.countBookingsByShelterId(shelterId);
            model.addAttribute("totalBookings", totalBookings);

            return "booking"; // Returns booking.html template

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error loading shelter details: " + e.getMessage());
            return "redirect:/index";
        }
    }

    // ✅ KEEP EXISTING URL for backward compatibility
    @GetMapping("/booking/{shelterId}")
    public String showBookingPageOld(@PathVariable Long shelterId, Model model, RedirectAttributes redirectAttributes) {
        return showBookingPage(shelterId, model, redirectAttributes);
    }

    // ✅ UPDATED: Added paymentMethod parameter and DIU discount calculation
    @PostMapping("/confirm-booking")
    public String confirmBooking(
            @RequestParam("shelterId") Long shelterId,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam(value = "studentId", required = false) String studentId,
            @RequestParam("checkInDate") String checkInDate,
            @RequestParam("duration") Integer duration,
            @RequestParam(value = "roomType", required = false) String roomType,
            @RequestParam(value = "specialRequests", required = false) String specialRequests,
            @RequestParam(value = "emergencyName", required = false) String emergencyName,
            @RequestParam(value = "emergencyPhone", required = false) String emergencyPhone,
            @RequestParam("paymentMethod") String paymentMethod, // ✅ NEW: Added paymentMethod
            @RequestParam(value = "agreeTerms", required = false) String agreeTerms,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            // ✅ UPDATED: Enhanced validation including paymentMethod
            if (firstName == null || firstName.trim().isEmpty() ||
                    lastName == null || lastName.trim().isEmpty() ||
                    email == null || email.trim().isEmpty() ||
                    phone == null || phone.trim().isEmpty() ||
                    checkInDate == null || checkInDate.trim().isEmpty() ||
                    duration == null ||
                    paymentMethod == null || paymentMethod.trim().isEmpty() ||
                    agreeTerms == null) {

                redirectAttributes.addFlashAttribute("error", "Please fill in all required fields and accept the terms.");
                return "redirect:/book/" + shelterId;
            }

            // Get shelter details
            Optional<Shelter> shelterOpt = shelterService.findById(shelterId);
            if (shelterOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Shelter not found!");
                return "redirect:/index";
            }
            Shelter shelter = shelterOpt.get();

            // Parse and validate check-in date
            LocalDate moveInDate = LocalDate.parse(checkInDate);

            // Use the comprehensive booking validation
            BookingService.BookingValidationResult validationResult =
                    bookingService.validateBooking(shelterId, email.trim().toLowerCase(), moveInDate, duration);

            if (!validationResult.isValid()) {
                redirectAttributes.addFlashAttribute("error", validationResult.getMessage());
                return "redirect:/book/" + shelterId;
            }

            // Additional validation: check if check-in date is after shelter's available date
            LocalDate shelterAvailableDate = shelter.getAvailableDate();
            if (moveInDate.isBefore(shelterAvailableDate)) {
                redirectAttributes.addFlashAttribute("error",
                        "Check-in date must be on or after " + shelterAvailableDate);
                return "redirect:/book/" + shelterId;
            }

            // ✅ UPDATED: Enhanced booking creation with new fields
            Booking booking = new Booking();
            booking.setShelterId(shelterId);
            booking.setShelterName(shelter.getName());
            booking.setShelterLocation(shelter.getLocation());
            booking.setFirstName(firstName.trim());
            booking.setLastName(lastName.trim());
            booking.setEmail(email.trim().toLowerCase());
            booking.setPhone(phone.trim());
            booking.setStudentId(studentId != null ? studentId.trim() : null);
            booking.setCheckInDate(moveInDate);
            booking.setDuration(duration);
            booking.setRoomType(roomType);
            booking.setSpecialRequests(specialRequests != null && !specialRequests.trim().isEmpty() ? specialRequests.trim() : null);

            // ✅ NEW: Handle emergency contact fields properly
            booking.setEmergencyContactName(emergencyName != null && !emergencyName.trim().isEmpty() ? emergencyName.trim() : null);
            booking.setEmergencyContactPhone(emergencyPhone != null && !emergencyPhone.trim().isEmpty() ? emergencyPhone.trim() : null);

            // ✅ NEW: Set payment method and other new fields
            booking.setPaymentMethod(paymentMethod.trim());
            booking.setBookingDate(LocalDate.now());
            booking.setStatus("PENDING");
            booking.setAgreeTerms(true); // Since validation ensures agreeTerms is not null

            // ✅ NEW: Set original rent and calculate DIU discount
            booking.setOriginalRentPerMonth(shelter.getRent());
            booking.calculateDiuDiscount(); // This method handles all discount logic

            // ✅ UPDATED: Total cost is now calculated in calculateDiuDiscount() method
            // No need to manually set totalCost here as it's handled in the method

            // Save booking
            Booking savedBooking = bookingService.saveBooking(booking);

            // ✅ UPDATED: Enhanced success message
            String successMessage = "Booking confirmed successfully! Booking ID: " + savedBooking.getId();
            if (savedBooking.hasDiuDiscount()) {
                successMessage += " (DIU Student Discount Applied: " + savedBooking.getDiscountPercentage() + "% off)";
            }

            redirectAttributes.addFlashAttribute("success", successMessage);
            redirectAttributes.addFlashAttribute("bookingId", savedBooking.getId());

            // Redirect to booking confirmation page
            return "redirect:/booking-confirmation/" + savedBooking.getId();

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error",
                    "Error processing booking: " + e.getMessage());
            return "redirect:/book/" + shelterId;
        }
    }

    @GetMapping("/booking-confirmation/{bookingId}")
    public String showBookingConfirmation(@PathVariable Long bookingId, Model model, RedirectAttributes redirectAttributes) {
        try {
            Booking booking = bookingService.findById(bookingId);
            if (booking == null) {
                redirectAttributes.addFlashAttribute("error", "Booking not found!");
                return "redirect:/index";
            }

            Optional<Shelter> shelterOpt = shelterService.findById(booking.getShelterId());
            if (shelterOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Associated shelter not found!");
                return "redirect:/index";
            }

            model.addAttribute("booking", booking);
            model.addAttribute("shelter", shelterOpt.get());

            // Calculate check-out date for display
            LocalDate checkOutDate = bookingService.calculateCheckOutDate(booking.getCheckInDate(), booking.getDuration());
            model.addAttribute("checkOutDate", checkOutDate);

            return "booking-confirmation"; // Returns booking-confirmation.html template

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error loading booking confirmation: " + e.getMessage());
            return "redirect:/index";
        }
    }

    @GetMapping("/my-bookings")
    public String showMyBookings(@RequestParam(value = "email", required = false) String email,
                                 @RequestParam(value = "status", required = false) String status,
                                 Model model, RedirectAttributes redirectAttributes) {
        try {
            if (email == null || email.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Please provide your email to view bookings.");
                return "redirect:/index";
            }

            String cleanEmail = email.trim().toLowerCase();

            // Get bookings based on status filter
            var bookings = (status != null && !status.trim().isEmpty())
                    ? bookingService.findBookingsByEmailAndStatus(cleanEmail, status.trim())
                    : bookingService.findBookingsByEmail(cleanEmail);

            model.addAttribute("bookings", bookings);
            model.addAttribute("userEmail", cleanEmail);
            model.addAttribute("selectedStatus", status);

            // Add summary statistics
            boolean hasActiveBooking = bookingService.hasActiveBooking(cleanEmail);
            model.addAttribute("hasActiveBooking", hasActiveBooking);

            return "my-bookings"; // Returns my-bookings.html template

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error loading your bookings: " + e.getMessage());
            return "redirect:/index";
        }
    }

    @PostMapping("/cancel-booking/{bookingId}")
    public String cancelBooking(@PathVariable Long bookingId,
                                RedirectAttributes redirectAttributes) {
        try {
            Booking booking = bookingService.findById(bookingId);
            if (booking == null) {
                redirectAttributes.addFlashAttribute("error", "Booking not found!");
                return "redirect:/index";
            }

            boolean cancelled = bookingService.cancelBooking(bookingId);

            if (cancelled) {
                redirectAttributes.addFlashAttribute("success",
                        "Booking cancelled successfully. Booking ID: " + bookingId);
            } else {
                redirectAttributes.addFlashAttribute("error",
                        "This booking cannot be cancelled as it's already " + booking.getStatus().toLowerCase());
            }

            return "redirect:/my-bookings?email=" + booking.getEmail();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error cancelling booking: " + e.getMessage());
            return "redirect:/index";
        }
    }

    @PostMapping("/update-booking-status/{bookingId}")
    public String updateBookingStatus(@PathVariable Long bookingId,
                                      @RequestParam("status") String status,
                                      RedirectAttributes redirectAttributes) {
        try {
            if (!bookingService.isValidStatus(status)) {
                redirectAttributes.addFlashAttribute("error", "Invalid booking status!");
                return "redirect:/admin";
            }

            Booking updatedBooking = bookingService.updateBookingStatus(bookingId, status);

            if (updatedBooking != null) {
                redirectAttributes.addFlashAttribute("success",
                        "Booking status updated to " + status + " for Booking ID: " + bookingId);
            } else {
                redirectAttributes.addFlashAttribute("error", "Booking not found!");
            }

            return "redirect:/admin";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error updating booking status: " + e.getMessage());
            return "redirect:/admin";
        }
    }

    @GetMapping("/search-bookings")
    public String searchBookings(@RequestParam(value = "q", required = false) String searchTerm,
                                 @RequestParam(value = "status", required = false) String status,
                                 @RequestParam(value = "shelterId", required = false) Long shelterId,
                                 Model model) {
        try {
            var bookings = bookingService.getAllBookings();

            // Apply filters
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                bookings = bookingService.searchBookings(searchTerm.trim());
            }

            if (status != null && !status.trim().isEmpty()) {
                bookings = bookings.stream()
                        .filter(booking -> status.equals(booking.getStatus()))
                        .collect(java.util.stream.Collectors.toList());
            }

            if (shelterId != null) {
                bookings = bookings.stream()
                        .filter(booking -> shelterId.equals(booking.getShelterId()))
                        .collect(java.util.stream.Collectors.toList());
            }

            model.addAttribute("bookings", bookings);
            model.addAttribute("searchTerm", searchTerm);
            model.addAttribute("selectedStatus", status);
            model.addAttribute("selectedShelterId", shelterId);

            return "search-bookings"; // Returns search-bookings.html template

        } catch (Exception e) {
            model.addAttribute("error", "Error searching bookings: " + e.getMessage());
            return "search-bookings";
        }
    }

    @GetMapping("/check-availability/{shelterId}")
    @ResponseBody
    public AvailabilityResponse checkAvailability(@PathVariable Long shelterId,
                                                  @RequestParam("checkInDate") String checkInDate,
                                                  @RequestParam("duration") Integer duration) {
        try {
            LocalDate moveInDate = LocalDate.parse(checkInDate);
            boolean hasConflicts = bookingService.hasConflictingBookings(shelterId, moveInDate, duration);

            return new AvailabilityResponse(!hasConflicts, hasConflicts ? "Dates conflict with existing bookings" : "Available");

        } catch (Exception e) {
            return new AvailabilityResponse(false, "Error checking availability: " + e.getMessage());
        }
    }

    public static class AvailabilityResponse {
        private final boolean available;
        private final String message;

        public AvailabilityResponse(boolean available, String message) {
            this.available = available;
            this.message = message;
        }

        public boolean isAvailable() { return available; }
        public String getMessage() { return message; }
    }
}