package com.carrental.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRequestDTO {
    
    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;
    
    @NotBlank(message = "Customer name is required")
    private String customerName;
    
    @NotBlank(message = "Customer email is required")
    @Email
    private String customerEmail;
    
    @NotBlank(message = "Customer phone is required")
    private String customerPhone;
    
    @NotBlank(message = "Booking type is required")
    private String bookingType; // SELF_DRIVE or WITH_DRIVER
    
    @NotNull(message = "Pick-up date and time is required")
    private LocalDateTime pickupDateTime;
    
    @NotNull(message = "Drop date and time is required")
    private LocalDateTime dropDateTime;
    
    // For self-drive: 12, 24, or special
    private Integer durationHours;
    
    // For with-driver bookings
    private Integer totalKm;
    
    // Deposit info
    @NotBlank(message = "Deposit type is required")
    private String depositType; // CASH or BIKE
    
    // Required if depositType is BIKE
    private String ownerRcNumber;
    private String ownerAadharNumber;

}
