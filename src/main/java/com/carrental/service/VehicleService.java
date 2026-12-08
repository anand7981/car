package com.carrental.service;

import com.carrental.dto.VehicleDTO;
import com.carrental.model.Vehicle;
import com.carrental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class VehicleService {
    
    @Autowired
    private VehicleRepository vehicleRepository;
    
    public List<VehicleDTO> getAllAvailableVehicles() {
        return vehicleRepository.findByAvailableTrueOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<VehicleDTO> getAvailableVehiclesForBooking(LocalDateTime pickup, LocalDateTime drop) {
        return vehicleRepository.findAvailableVehiclesForBooking(pickup, drop)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<VehicleDTO> getVehicleById(Long id) {
        return vehicleRepository.findById(id)
                .filter(Vehicle::getAvailable)
                .map(this::convertToDTO);
    }
    
    public List<VehicleDTO> searchVehicles(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllAvailableVehicles();
        }
        return vehicleRepository.findByBrandContainingIgnoreCase(keyword)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<VehicleDTO> getVehiclesByType(String vehicleType) {
        return vehicleRepository.findByVehicleType(vehicleType)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public VehicleDTO createVehicle(VehicleDTO vehicleDTO) {
        Vehicle vehicle = Vehicle.builder()
                .vehicleName(vehicleDTO.getVehicleName())
                .brand(vehicleDTO.getBrand())
                .model(vehicleDTO.getModel())
                .year(vehicleDTO.getYear())
                .isBrandNew(vehicleDTO.getIsBrandNew())
                .vehicleType(vehicleDTO.getVehicleType())
                .seatingCapacity(vehicleDTO.getSeatingCapacity())
                .fuelType(vehicleDTO.getFuelType())
                .transmission(vehicleDTO.getTransmission())
                .dailyRate(vehicleDTO.getDailyRate())
                .twelveHourRate(vehicleDTO.getTwelveHourRate())
                .twentyFourHourRate(vehicleDTO.getTwentyFourHourRate())
                .driverPerKmRate(vehicleDTO.getDriverPerKmRate())
                .depositAmount(vehicleDTO.getDepositAmount())
                .available(vehicleDTO.getAvailable())
                .imageUrl(vehicleDTO.getImageUrl())
                .description(vehicleDTO.getDescription())
                .build();
        
        vehicle = vehicleRepository.save(vehicle);
        return convertToDTO(vehicle);
    }
    
    public VehicleDTO updateVehicle(Long id, VehicleDTO vehicleDTO) {
        Vehicle existing = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));
        
        existing.setVehicleName(vehicleDTO.getVehicleName());
        existing.setBrand(vehicleDTO.getBrand());
        existing.setModel(vehicleDTO.getModel());
        existing.setYear(vehicleDTO.getYear());
        existing.setIsBrandNew(vehicleDTO.getIsBrandNew());
        existing.setVehicleType(vehicleDTO.getVehicleType());
        existing.setSeatingCapacity(vehicleDTO.getSeatingCapacity());
        existing.setFuelType(vehicleDTO.getFuelType());
        existing.setTransmission(vehicleDTO.getTransmission());
        existing.setDailyRate(vehicleDTO.getDailyRate());
        existing.setTwelveHourRate(vehicleDTO.getTwelveHourRate());
        existing.setTwentyFourHourRate(vehicleDTO.getTwentyFourHourRate());
        existing.setDriverPerKmRate(vehicleDTO.getDriverPerKmRate());
        existing.setDepositAmount(vehicleDTO.getDepositAmount());
        existing.setAvailable(vehicleDTO.getAvailable());
        existing.setImageUrl(vehicleDTO.getImageUrl());
        existing.setDescription(vehicleDTO.getDescription());
        
        existing = vehicleRepository.save(existing);
        return convertToDTO(existing);
    }
    
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));
        vehicle.setAvailable(false);
        vehicleRepository.save(vehicle);
    }
    
    public boolean isVehicleAvailableForBooking(Long vehicleId, LocalDateTime pickup, LocalDateTime drop) {
        return vehicleRepository.countOverlappingBookings(vehicleId, pickup, drop) == 0;
    }
    
    private VehicleDTO convertToDTO(Vehicle vehicle) {
        return VehicleDTO.builder()
                .id(vehicle.getId())
                .vehicleName(vehicle.getVehicleName())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .isBrandNew(vehicle.getIsBrandNew())
                .vehicleType(vehicle.getVehicleType())
                .seatingCapacity(vehicle.getSeatingCapacity())
                .fuelType(vehicle.getFuelType())
                .transmission(vehicle.getTransmission())
                .dailyRate(vehicle.getDailyRate())
                .twelveHourRate(vehicle.getTwelveHourRate())
                .twentyFourHourRate(vehicle.getTwentyFourHourRate())
                .driverPerKmRate(vehicle.getDriverPerKmRate())
                .depositAmount(vehicle.getDepositAmount())
                .available(vehicle.getAvailable())
                .imageUrl(vehicle.getImageUrl())
                .description(vehicle.getDescription())
                .build();
    }
}
