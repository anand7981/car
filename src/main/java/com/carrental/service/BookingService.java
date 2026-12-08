package com.carrental.service;

import com.carrental.dto.*;
import com.carrental.model.*;
import com.carrental.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private VehicleRepository vehicleRepository;
    
    @Autowired
    private PricingService pricingService;
    
    @Autowired
    private VehicleService vehicleService;
    
    /**
     * Create a new booking with concurrent slot protection
     * This method checks if the vehicle is already booked for the same time slot
     * before creating a booking
     */
    public BookingResponseDTO createBooking(BookingRequestDTO request) {
        if (request == null) {
            throw new RuntimeException("Booking details are required");
        }
        if (request.getVehicleId() == null) {
            throw new RuntimeException("Vehicle is required");
        }
        if (request.getPickupDateTime() == null || request.getDropDateTime() == null) {
            throw new RuntimeException("Pickup and drop dates are required");
        }
        if (!request.getPickupDateTime().isBefore(request.getDropDateTime())) {
            throw new RuntimeException("Drop date must be after the pickup date");
        }
        if (request.getPickupDateTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Pickup date cannot be in the past");
        }

        String bookingType = request.getBookingType();
        if (bookingType == null || !("SELF_DRIVE".equalsIgnoreCase(bookingType) || "WITH_DRIVER".equalsIgnoreCase(bookingType))) {
            throw new RuntimeException("Invalid booking type");
        }
        if ("WITH_DRIVER".equalsIgnoreCase(bookingType) && (request.getTotalKm() == null || request.getTotalKm() <= 0)) {
            throw new RuntimeException("Total kilometers are required for a with-driver booking");
        }
        if ("BIKE".equalsIgnoreCase(request.getDepositType())) {
            if (request.getOwnerRcNumber() == null || request.getOwnerRcNumber().isBlank()
                    || request.getOwnerAadharNumber() == null || request.getOwnerAadharNumber().isBlank()) {
                throw new RuntimeException("RC number and Aadhar number are required for a bike deposit");
            }
        }

        // Validate vehicle exists and is available
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found or not available"));
        
        if (!vehicle.getAvailable()) {
            throw new RuntimeException("Vehicle is not available for booking");
        }
        
        // Check for overlapping bookings (concurrent booking protection)
        List<Booking> existingBookings = bookingRepository.countOverlappingBookings(
                request.getVehicleId(),
                request.getPickupDateTime(),
                request.getDropDateTime()) > 0 ? 
                bookingRepository.findOverlappingBookingsForVehicle(
                        request.getVehicleId(),
                        request.getPickupDateTime(),
                        request.getDropDateTime()) : 
                java.util.Collections.emptyList();
        
        if (!existingBookings.isEmpty()) {
            throw new RuntimeException("Selected time slot is already booked. Please select different time.");
        }
        
        // Calculate pricing
        PricingService.BookingPriceResult priceResult;
        if ("SELF_DRIVE".equalsIgnoreCase(request.getBookingType())) {
            long durationHours = java.time.Duration.between(
                    request.getPickupDateTime(), 
                    request.getDropDateTime()).toHours();
            
            // Validate duration for self-drive
            if (durationHours < 12) {
                throw new RuntimeException("Self-drive bookings require minimum 12 hours");
            }
            
            priceResult = pricingService.calculateSelfDrivePrice(
                    vehicle,
                    request.getPickupDateTime(),
                    request.getDropDateTime(),
                    request.getTotalKm()
            );
        } else {
            priceResult = pricingService.calculateWithDriverPrice(request.getTotalKm());
        }
        
        // Create booking entity
        Booking booking = Booking.builder()
                .vehicle(vehicle)
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .bookingType(request.getBookingType())
                .pickupDateTime(request.getPickupDateTime())
                .dropDateTime(request.getDropDateTime())
                .durationHours(request.getDurationHours() != null ? request.getDurationHours()
                        : (int) java.time.Duration.between(request.getPickupDateTime(), request.getDropDateTime()).toHours())
                .totalKm(request.getTotalKm())
                .kmRange(request.getTotalKm())
                .basePrice(priceResult.getBasePrice())
                .tollCharges(priceResult.getTollCharges())
                .totalAmount(priceResult.getTotalAmount())
                .depositAmount(priceResult.getDepositAmount())
                .depositType(request.getDepositType())
                .ownerRcNumber(request.getOwnerRcNumber())
                .ownerAadharNumber(request.getOwnerAadharNumber())
                .bookingStatus("PENDING")
                .build();
        
        booking = bookingRepository.save(booking);
        return convertToResponseDTO(booking);
    }
    
    public Optional<BookingResponseDTO> getBookingById(Long id) {
        return bookingRepository.findById(id)
                .map(this::convertToResponseDTO);
    }
    
    public List<BookingResponseDTO> getBookingsByEmail(String email) {
        return bookingRepository.findByCustomerEmailOrderByCreatedAtDesc(email)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    public List<BookingResponseDTO> getAllBookingsByStatus(String status) {
        return bookingRepository.findByBookingStatus(status)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Confirm booking - changes status from PENDING to CONFIRMED
     */
    public BookingResponseDTO confirmBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (!"PENDING".equalsIgnoreCase(booking.getBookingStatus())) {
            throw new RuntimeException("Only pending bookings can be confirmed");
        }
        
        booking.setBookingStatus("CONFIRMED");
        booking = bookingRepository.save(booking);
        return convertToResponseDTO(booking);
    }
    
    /**
     * Cancel booking
     */
    public BookingResponseDTO cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if ("COMPLETED".equalsIgnoreCase(booking.getBookingStatus())) {
            throw new RuntimeException("Cannot cancel completed booking");
        }
        
        booking.setBookingStatus("CANCELLED");
        booking = bookingRepository.save(booking);
        return convertToResponseDTO(booking);
    }
    
    /**
     * Check if a specific time slot is available for a vehicle
     */
    public boolean isSlotAvailable(Long vehicleId, LocalDateTime pickup, LocalDateTime drop) {
        List<Booking> overlapping = bookingRepository.findOverlappingBookingsForVehicle(
                vehicleId, pickup, drop);
        return overlapping.isEmpty();
    }
    
    /**
     * Get active bookings for a specific time period (useful for checking availability)
     */
    public List<BookingResponseDTO> getActiveBookingsForPeriod(LocalDateTime start, LocalDateTime end) {
        List<Booking> bookings = bookingRepository.findAllOverlappingBookings(start, end);
        return bookings.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    private BookingResponseDTO convertToResponseDTO(Booking booking) {
        return BookingResponseDTO.builder()
                .id(booking.getId())
                .vehicle(vehicleService.getVehicleById(booking.getVehicle().getId()).orElse(null))
                .customerName(booking.getCustomerName())
                .customerEmail(booking.getCustomerEmail())
                .customerPhone(booking.getCustomerPhone())
                .bookingType(booking.getBookingType())
                .pickupDateTime(booking.getPickupDateTime())
                .dropDateTime(booking.getDropDateTime())
                .durationHours(booking.getDurationHours())
                .totalKm(booking.getTotalKm())
                .kmRange(booking.getKmRange())
                .basePrice(booking.getBasePrice())
                .tollCharges(booking.getTollCharges())
                .totalAmount(booking.getTotalAmount())
                .depositAmount(booking.getDepositAmount())
                .depositType(booking.getDepositType())
                .ownerRcNumber(booking.getOwnerRcNumber())
                .ownerAadharNumber(booking.getOwnerAadharNumber())
                .bookingStatus(booking.getBookingStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
