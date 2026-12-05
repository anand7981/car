package com.carrental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;
    
    @NotBlank(message = "Customer name is required")
    @Column(name = "customer_name", nullable = false)
    private String customerName;
    
    @NotBlank(message = "Customer email is required")
    @Email
    @Column(name = "customer_email", nullable = false)
    private String customerEmail;
    
    @NotBlank(message = "Customer phone is required")
    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;
    
    @Column(name = "booking_type")
    private String bookingType; // SELF_DRIVE or WITH_DRIVER
    
    @NotNull(message = "Pick-up date and time is required")
    @Column(name = "pickup_datetime", nullable = false)
    private LocalDateTime pickupDateTime;
    
    @NotNull(message = "Drop date and time is required")
    @Column(name = "drop_datetime", nullable = false)
    private LocalDateTime dropDateTime;
    
    @Column(name = "km_range")
    private Integer kmRange;
    
    @Column(name = "duration_hours")
    private Integer durationHours;
    
    @Column(name = "total_km")
    private Integer totalKm;
    
    @Column(name = "base_price")
    private BigDecimal basePrice;
    
    @Column(name = "toll_charges")
    private BigDecimal tollCharges;
    
    @Column(name = "total_amount")
    private BigDecimal totalAmount;
    
    @Column(name = "deposit_amount")
    private BigDecimal depositAmount;
    
    @Column(name = "security Deposit_type")
    private String depositType; // CASH or BIKE
    
    @Column(name = "owner_rc_number")
    private String ownerRcNumber; // For bike deposit
    
    @Column(name = "owner_aadhar_number")
    private String ownerAadharNumber; // For bike deposit
    
    @Column(name = "booking_status")
    private String bookingStatus; // PENDING, CONFIRMED, CANCELLED, COMPLETED
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
