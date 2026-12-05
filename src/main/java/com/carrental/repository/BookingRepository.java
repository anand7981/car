package com.carrental.repository;

import com.carrental.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);
    
    List<Booking> findByBookingStatus(String bookingStatus);
    
    List<Booking> findByVehicleId(Long vehicleId);
    
    @Query("SELECT b FROM Booking b WHERE " +
           "b.pickupDateTime < :dropDateTime AND b.dropDateTime > :pickupDateTime " +
           "AND b.bookingStatus IN ('PENDING', 'CONFIRMED') " +
           "AND b.vehicle.id = :vehicleId")
    List<Booking> findOverlappingBookingsForVehicle(@Param("vehicleId") Long vehicleId,
                                                     @Param("pickupDateTime") LocalDateTime pickupDateTime,
                                                     @Param("dropDateTime") LocalDateTime dropDateTime);
    
    @Query("SELECT b FROM Booking b WHERE " +
           "b.pickupDateTime < :dropDateTime AND b.dropDateTime > :pickupDateTime " +
           "AND b.bookingStatus IN ('PENDING', 'CONFIRMED')")
    List<Booking> findAllOverlappingBookings(@Param("pickupDateTime") LocalDateTime pickupDateTime,
                                              @Param("dropDateTime") LocalDateTime dropDateTime);
    
    @Query("SELECT b FROM Booking b WHERE b.customerEmail = :email " +
           "AND b.bookingStatus = 'CONFIRMED' " +
           "AND b.pickupDateTime <= :now AND b.dropDateTime >= :now")
    List<Booking> findActiveBookingsForUser(@Param("email") String email, @Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.vehicle.id = :vehicleId " +
           "AND b.pickupDateTime <= :dropDateTime AND b.dropDateTime >= :pickupDateTime " +
           "AND b.bookingStatus IN ('PENDING', 'CONFIRMED')")
    long countOverlappingBookings(@Param("vehicleId") Long vehicleId,
                                   @Param("pickupDateTime") LocalDateTime pickupDateTime,
                                   @Param("dropDateTime") LocalDateTime dropDateTime);
}
