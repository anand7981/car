package com.carrental.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleDTO {
    
    private Long id;
    
    @NotBlank(message = "Vehicle name is required")
    private String vehicleName;
    
    @NotBlank(message = "Brand is required")
    private String brand;
    
    @NotBlank(message = "Model is required")
    private String model;
    
    private Integer year;
    
    private Boolean isBrandNew = false;
    
    @NotBlank(message = "Vehicle type is required")
    private String vehicleType;
    
    private Integer seatingCapacity;
    
    private String fuelType;
    
    private String transmission;
    
    private BigDecimal dailyRate;
    
    private BigDecimal twelveHourRate;
    
    private BigDecimal twentyFourHourRate;
    
    private BigDecimal driverPerKmRate;
    
    private BigDecimal depositAmount;
    
    private Boolean available = true;
    
    private String imageUrl;
    
    private String description;
    
    // Calculated field
    public String getDisplayTitle() {
        StringBuilder sb = new StringBuilder();
        sb.append(brand).append(" ").append(vehicleName);
        if (model != null && !model.isEmpty()) {
            sb.append(" (").append(model).append(")");
        }
        if (year != null) {
            sb.append(" ").append(year);
        }
        if (isBrandNew != null && isBrandNew) {
            sb.append(" - Brand New");
        }
        return sb.toString();
    }
}
