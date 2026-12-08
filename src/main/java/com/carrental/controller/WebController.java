package com.carrental.controller;

import com.carrental.dto.*;
import com.carrental.service.BookingService;
import com.carrental.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/")
public class WebController {
    
    @Autowired
    private VehicleService vehicleService;
    
    @Autowired
    private BookingService bookingService;
    
    @GetMapping
    public String home(Model model) {
        List<VehicleDTO> vehicles = vehicleService.getAllAvailableVehicles();
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("bookingRequest", new BookingRequestDTO());
        model.addAttribute("search", null);
        model.addAttribute("type", null);
        return "vehicles/list";
    }
    
    @GetMapping("/vehicles")
    public String listVehicles(Model model, 
                                @RequestParam(required = false) String search,
                                @RequestParam(required = false) String type) {
        List<VehicleDTO> vehicles;
        if (type != null && !type.isEmpty()) {
            vehicles = vehicleService.getVehiclesByType(type);
        } else if (search != null && !search.isEmpty()) {
            vehicles = vehicleService.searchVehicles(search);
        } else {
            vehicles = vehicleService.getAllAvailableVehicles();
        }
        model.addAttribute("vehicles", vehicles);
        model.addAttribute("vehiclesList", vehicles);
        model.addAttribute("search", search);
        model.addAttribute("type", type);
        return "vehicles/list";
    }
    
    @GetMapping("/vehicles/{id}")
    public String viewVehicle(@PathVariable Long id, Model model) {
        return vehicleService.getVehicleById(id)
                .map(vehicle -> {
                    model.addAttribute("vehicle", vehicle);
                    model.addAttribute("bookingRequest", new BookingRequestDTO());
                    return "vehicles/view";
                })
                .orElse("error/404");
    }
    
    @GetMapping("/booking/new")
    public String showBookingForm(@RequestParam Long vehicleId, Model model) {
        return vehicleService.getVehicleById(vehicleId)
                .map(vehicle -> {
                    BookingRequestDTO bookingRequest = new BookingRequestDTO();
                    bookingRequest.setVehicleId(vehicleId);
                    model.addAttribute("vehicle", vehicle);
                    model.addAttribute("bookingRequest", bookingRequest);
                    model.addAttribute("bookingTypes",
                            List.of("SELF_DRIVE", "WITH_DRIVER"));
                    model.addAttribute("depositTypes", 
                            List.of("CASH", "BIKE"));
                    return "bookings/form";
                })
                .orElse("error/404");
    }
    
    @PostMapping("/booking/new")
    public String createBooking(@Valid @ModelAttribute("bookingRequest") BookingRequestDTO request,
                                 BindingResult result, Model model) {

        Long vehicleId = request.getVehicleId();
        if (vehicleId != null && !vehicleService.getVehicleById(vehicleId).isPresent()) {
            return "error/404";
        }

        if (result.hasErrors()) {
            return vehicleService.getVehicleById(vehicleId)
                    .map(v -> {
                        model.addAttribute("vehicle", v);
                        model.addAttribute("bookingTypes", List.of("SELF_DRIVE", "WITH_DRIVER"));
                        model.addAttribute("depositTypes", List.of("CASH", "BIKE"));
                        return "bookings/form";
                    })
                    .orElse("error/404");
        }

        try {
            BookingResponseDTO booking = bookingService.createBooking(request);
            model.addAttribute("booking", booking);
            model.addAttribute("pricingBreakdown", createPricingBreakdown(booking));
            return "bookings/success";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("bookingRequest", request);
            model.addAttribute("bookingTypes", List.of("SELF_DRIVE", "WITH_DRIVER"));
            model.addAttribute("depositTypes", List.of("CASH", "BIKE"));
            return vehicleService.getVehicleById(vehicleId)
                    .map(v -> {
                        model.addAttribute("vehicle", v);
                        return "bookings/form";
                    })
                    .orElse("error/404");
        }
    }
    
    @GetMapping("/bookings")
    public String listBookings(Model model,
                                @RequestParam(required = false) String email) {
        if (email != null && !email.isEmpty()) {
            List<BookingResponseDTO> bookings = bookingService.getBookingsByEmail(email);
            model.addAttribute("bookings", bookings);
        } else {
            model.addAttribute("bookings", List.of());
        }
        return "bookings/list";
    }
    
    @GetMapping("/bookings/{id}")
    public String viewBooking(@PathVariable Long id, Model model) {
        return bookingService.getBookingById(id)
                .map(booking -> {
                    model.addAttribute("booking", booking);
                    model.addAttribute("pricingBreakdown", createPricingBreakdown(booking));
                    return "bookings/view";
                })
                .orElse("error/404");
    }
    
    private Object createPricingBreakdown(BookingResponseDTO booking) {
        return List.of(
                new PricingItem("Base Price", booking.getBasePrice()),
                new PricingItem("Toll Charges", booking.getTollCharges()),
                new PricingItem("Deposit", booking.getDepositAmount()),
                new PricingItem("Total Amount", booking.getTotalAmount())
        );
    }
    
    // Helper class for pricing display
    private static class PricingItem {
        private String label;
        private BigDecimal amount;
        
        public PricingItem(String label, BigDecimal amount) {
            this.label = label;
            this.amount = amount;
        }
        
        public String getLabel() { return label; }
        public BigDecimal getAmount() { return amount; }
    }
}
