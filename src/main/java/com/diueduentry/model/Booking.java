package com.diueduentry.model;

import jakarta.persistence.*;

import javax.validation.constraints.Email;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shelter_id", nullable = false)
    @NotNull(message = "Shelter ID is required")
    private Long shelterId;

    @Column(name = "shelter_name", nullable = false, length = 255)
    @NotBlank(message = "Shelter name is required")
    private String shelterName;

    @Column(name = "shelter_location", nullable = false, length = 100)
    @NotBlank(message = "Shelter location is required")
    private String shelterLocation;

    @Column(name = "first_name", nullable = false, length = 50)
    @NotBlank(message = "First name is required")
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    @NotBlank(message = "Last name is required")
    private String lastName;

    @Column(name = "email", nullable = false, length = 100)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @Column(name = "phone", nullable = false, length = 20)
    @NotBlank(message = "Phone number is required")
    private String phone;

    @Column(name = "student_id", length = 20)
    private String studentId;

    @Column(name = "check_in_date", nullable = false)
    @NotNull(message = "Check-in date is required")
    private LocalDate checkInDate;

    @Column(name = "duration", nullable = false)
    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 month")
    private Integer duration; // Duration in months

    @Column(name = "room_type", length = 50)
    private String roomType;

    @Column(name = "special_requests", columnDefinition = "TEXT")
    private String specialRequests;

    @Column(name = "emergency_contact_name", length = 100)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Column(name = "booking_date", nullable = false)
    @NotNull(message = "Booking date is required")
    private LocalDate bookingDate;

    @Column(name = "status", nullable = false, length = 20)
    @NotBlank(message = "Status is required")
    private String status; // PENDING, CONFIRMED, CHECKED_IN, COMPLETED, CANCELLED

    @Column(name = "total_cost", nullable = false)
    @NotNull(message = "Total cost is required")
    @Min(value = 0, message = "Total cost cannot be negative")
    private Double totalCost;

    @Column(name = "payment_method", length = 50)
    @NotBlank(message = "Payment method is required")
    private String paymentMethod;

    // Discount-related fields
    @Column(name = "original_rent_per_month")
    private Double originalRentPerMonth;

    @Column(name = "final_rent_per_month")
    private Double finalRentPerMonth;

    @Column(name = "is_diu_student")
    private Boolean isDiuStudent;

    @Column(name = "discount_amount")
    private Double discountAmount;

    @Column(name = "discount_percentage")
    private Double discountPercentage;

    @Column(name = "agree_terms")
    private Boolean agreeTerms;

    // Transient field for fullName (not persisted in DB)
    @Transient
    private String fullName;

    // Constructors
    public Booking() {}

    public Booking(Long shelterId, String shelterName, String shelterLocation,
                   String firstName, String lastName, String email, String phone,
                   LocalDate checkInDate, Integer duration, String paymentMethod) {
        this.shelterId = shelterId;
        this.shelterName = shelterName;
        this.shelterLocation = shelterLocation;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.checkInDate = checkInDate;
        this.duration = duration;
        this.bookingDate = LocalDate.now();
        this.status = "PENDING";
        this.paymentMethod = paymentMethod;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getShelterId() {
        return shelterId;
    }

    public void setShelterId(Long shelterId) {
        this.shelterId = shelterId;
    }

    public String getShelterName() {
        return shelterName;
    }

    public void setShelterName(String shelterName) {
        this.shelterName = shelterName;
    }

    public String getShelterLocation() {
        return shelterLocation;
    }

    public void setShelterLocation(String shelterLocation) {
        this.shelterLocation = shelterLocation;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }

    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Double getOriginalRentPerMonth() {
        return originalRentPerMonth;
    }

    public void setOriginalRentPerMonth(Double originalRentPerMonth) {
        this.originalRentPerMonth = originalRentPerMonth;
    }

    public Double getFinalRentPerMonth() {
        return finalRentPerMonth;
    }

    public void setFinalRentPerMonth(Double finalRentPerMonth) {
        this.finalRentPerMonth = finalRentPerMonth;
    }

    public Boolean getIsDiuStudent() {
        return isDiuStudent;
    }

    public void setIsDiuStudent(Boolean isDiuStudent) {
        this.isDiuStudent = isDiuStudent;
    }

    public Double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(Double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public Double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(Double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public Boolean getAgreeTerms() {
        return agreeTerms;
    }

    public void setAgreeTerms(Boolean agreeTerms) {
        this.agreeTerms = agreeTerms;
    }

    // Helper methods
    public LocalDate getCheckOutDate() {
        return checkInDate != null && duration != null ? checkInDate.plusMonths(duration) : null;
    }

    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public boolean isConfirmed() {
        return "CONFIRMED".equals(status);
    }

    public boolean isCancelled() {
        return "CANCELLED".equals(status);
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    public String getStatusBadgeClass() {
        switch (status) {
            case "PENDING":
                return "badge bg-warning";
            case "CONFIRMED":
                return "badge bg-success";
            case "CHECKED_IN":
                return "badge bg-info";
            case "COMPLETED":
                return "badge bg-secondary";
            case "CANCELLED":
                return "badge bg-danger";
            default:
                return "badge bg-light";
        }
    }

    public boolean hasDiuDiscount() {
        return isDiuStudent != null && isDiuStudent && discountAmount != null && discountAmount > 0;
    }

    public Double getMonthlyDiscount() {
        if (hasDiuDiscount() && originalRentPerMonth != null && finalRentPerMonth != null) {
            return originalRentPerMonth - finalRentPerMonth;
        }
        return 0.0;
    }

    public Double getTotalDiscountAmount() {
        return getMonthlyDiscount() * (duration != null ? duration : 0);
    }

    public void calculateDiuDiscount() {
        if (studentId != null && !studentId.trim().isEmpty() && originalRentPerMonth != null && originalRentPerMonth > 0) {
            this.isDiuStudent = true;
            this.discountPercentage = 20.0;
            this.discountAmount = originalRentPerMonth * 0.20;
            this.finalRentPerMonth = originalRentPerMonth - this.discountAmount;
            this.totalCost = this.finalRentPerMonth * (duration != null ? duration : 0);
        } else {
            this.isDiuStudent = false;
            this.discountPercentage = 0.0;
            this.discountAmount = 0.0;
            this.finalRentPerMonth = originalRentPerMonth;
            this.totalCost = originalRentPerMonth != null && duration != null ? originalRentPerMonth * duration : 0.0;
        }
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", shelterId=" + shelterId +
                ", shelterName='" + shelterName + '\'' +
                ", shelterLocation='" + shelterLocation + '\'' +
                ", fullName='" + getFullName() + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", studentId='" + studentId + '\'' +
                ", checkInDate=" + checkInDate +
                ", duration=" + duration +
                ", roomType='" + roomType + '\'' +
                ", specialRequests='" + specialRequests + '\'' +
                ", emergencyContactName='" + emergencyContactName + '\'' +
                ", emergencyContactPhone='" + emergencyContactPhone + '\'' +
                ", bookingDate=" + bookingDate +
                ", status='" + status + '\'' +
                ", totalCost=" + totalCost +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", originalRentPerMonth=" + originalRentPerMonth +
                ", finalRentPerMonth=" + finalRentPerMonth +
                ", isDiuStudent=" + isDiuStudent +
                ", discountAmount=" + discountAmount +
                ", discountPercentage=" + discountPercentage +
                ", agreeTerms=" + agreeTerms +
                '}';
    }
}