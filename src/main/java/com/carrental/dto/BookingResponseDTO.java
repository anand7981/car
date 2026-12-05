package com.carrental.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponseDTO {
    
    private Long id;
    
    private VehicleDTO vehicle;
    
    private String customerName;
    
    private String customerEmail;
    
    private String customerPhone;
    
    private String bookingType;
    private LocalDateTime pickupDateTime;
    private LocalDateTime dropDateTime;
    private Integer durationHours;
    private Integer totalKm;
    private Integer kmRange;
    
    // Pricing breakdown
    private BigDecimal basePrice;
    private BigDecimal tollCharges;
    private BigDecimal totalAmount;
    private BigDecimal depositAmount;
    
    private String depositType;
    private String ownerRcNumber;
    private String ownerAadharNumber;
    
    private String bookingStatus;
    private LocalDateTime createdAt;
    
    public boolean isSelfDrive() {
        return "SELF_DRIVE".equalsIgnoreCase(bookingType);
    }
    
    public boolean isWithDriver() {
        return "WITH_DRIVER".equalsIgnoreCase(bookingType);
    }
    
    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(bookingStatus);
    }
    
    public boolean isConfirmed() {
        return "CONFIRMED".equalsIgnoreCase(bookingStatus);
    }
}
