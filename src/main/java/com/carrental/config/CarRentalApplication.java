package com.carrental.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import com.carrental.model.Vehicle;
import com.carrental.repository.VehicleRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import java.math.BigDecimal;

@SpringBootApplication(scanBasePackages = "com.carrental")
@EntityScan(basePackages = "com.carrental.model")
@EnableJpaRepositories(basePackages = "com.carrental.repository")
public class CarRentalApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarRentalApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedVehicles(VehicleRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(Vehicle.builder().vehicleName("Altroze").brand("Tata").model("Altroze").year(2026).isBrandNew(true).vehicleType("SEDAN").seatingCapacity(5).fuelType("Petrol").transmission("Manual").dailyRate(new BigDecimal("3400")).twelveHourRate(new BigDecimal("1200")).twentyFourHourRate(new BigDecimal("2500")).driverPerKmRate(new BigDecimal("18")).depositAmount(new BigDecimal("3000")).available(true).imageUrl("/images/vehicle-placeholder.jpg").description("Premium sedan with modern features.").build());
                repository.save(Vehicle.builder().vehicleName("Punch").brand("Tata").model("Punch").year(2026).isBrandNew(true).vehicleType("HATCHBACK").seatingCapacity(5).fuelType("Petrol").transmission("Manual").dailyRate(new BigDecimal("3400")).twelveHourRate(new BigDecimal("1200")).twentyFourHourRate(new BigDecimal("2500")).driverPerKmRate(new BigDecimal("18")).depositAmount(new BigDecimal("3000")).available(true).imageUrl("/images/vehicle-placeholder.jpg").description("Compact hatchback with sporty design.").build());
                repository.save(Vehicle.builder().vehicleName("XUV").brand("Mahindra").model("XUV700").year(2026).isBrandNew(true).vehicleType("SUV").seatingCapacity(7).fuelType("Petrol/Diesel").transmission("Manual").dailyRate(new BigDecimal("3400")).twelveHourRate(new BigDecimal("1200")).twentyFourHourRate(new BigDecimal("2500")).driverPerKmRate(new BigDecimal("18")).depositAmount(new BigDecimal("3000")).available(true).imageUrl("/images/vehicle-placeholder.jpg").description("Feature-rich premium SUV.").build());
            }
        };
    }
}
