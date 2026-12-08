package com.carrental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Vehicle name is required")
    @Column(name = "vehicle_name", nullable = false)
    private String vehicleName;
    
    @NotBlank(message = "Brand is required")
    @Column(name = "brand", nullable = false)
    private String brand;
    
    @NotBlank(message = "Model is required")
    @Column(name = "model", nullable = false)
    private String model;
    
    @Column(name = "vehicle_year")
    private Integer year;
    
    @Column(name = "is_brand_new")
    private Boolean isBrandNew = false;
    
    @NotBlank(message = "Vehicle type is required")
    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType; // SEDAN, SUV, HATCHBACK, etc.
    
    @Column(name = "seating_capacity")
    private Integer seatingCapacity;
    
    @Column(name = "fuel_type")
    private String fuelType; // PETROL, DIESEL, CNG, ELECTRIC
    
    @Column(name = "transmission")
    private String transmission; // MANUAL, AUTOMATIC
    
    @Column(name = "daily_rate")
    private BigDecimal dailyRate;
    
    @Column(name = "twelve_hour_rate")
    private BigDecimal twelveHourRate;
    
    @Column(name = "twenty_four_hour_rate")
    private BigDecimal twentyFourHourRate;
    
    @Column(name = "driver_per_km_rate")
    private BigDecimal driverPerKmRate;
    
    @Column(name = "deposit_amount")
    private BigDecimal depositAmount;
    
    @Column(name = "available")
    private Boolean available = true;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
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