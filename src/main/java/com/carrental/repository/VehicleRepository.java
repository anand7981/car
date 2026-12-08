package com.carrental.repository;

import com.carrental.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    
    List<Vehicle> findByAvailableTrueOrderByCreatedAtDesc();
    
    List<Vehicle> findByBrandContainingIgnoreCase(String brand);
    
    List<Vehicle> findByVehicleNameContainingIgnoreCase(String vehicleName);
    
    List<Vehicle> findByVehicleType(String vehicleType);
    
    @Query("SELECT v FROM Vehicle v WHERE v.available = true AND v.id NOT IN " +
           "(SELECT b.vehicle.id FROM Booking b WHERE " +
           "b.pickupDateTime < :dropDateTime AND b.dropDateTime > :pickupDateTime " +
           "AND b.bookingStatus IN ('PENDING', 'CONFIRMED'))")
    List<Vehicle> findAvailableVehiclesForBooking(@Param("pickupDateTime") LocalDateTime pickupDateTime, 
                                                   @Param("dropDateTime") LocalDateTime dropDateTime);
    
    Optional<Vehicle> findByIdAndAvailableTrue(Long id);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.vehicle.id = :vehicleId " +
           "AND b.bookingStatus IN ('PENDING', 'CONFIRMED') " +
           "AND b.pickupDateTime < :dropDateTime AND b.dropDateTime > :pickupDateTime")
    long countActiveBookingsForVehicle(@Param("vehicleId") Long vehicleId,
                                        @Param("pickupDateTime") LocalDateTime pickupDateTime,
                                        @Param("dropDateTime") LocalDateTime dropDateTime);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.vehicle.id = :vehicleId " +
           "AND b.bookingStatus IN ('PENDING', 'CONFIRMED') " +
           "AND b.pickupDateTime < :dropDateTime AND b.dropDateTime > :pickupDateTime")
    long countOverlappingBookings(@Param("vehicleId") Long vehicleId,
                                  @Param("pickupDateTime") LocalDateTime pickupDateTime,
                                  @Param("dropDateTime") LocalDateTime dropDateTime);
}
