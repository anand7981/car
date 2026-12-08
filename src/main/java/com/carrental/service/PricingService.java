package com.carrental.service;

import com.carrental.model.Vehicle;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class PricingService {
    
    private static final BigDecimal TWELVE_HOUR_RATE = new BigDecimal("1200");
    private static final BigDecimal TWENTY_FOUR_HOUR_RATE = new BigDecimal("2500");
    private static final BigDecimal PER_DAY_RATE = new BigDecimal("3400");
    private static final BigDecimal DRIVER_PER_KM_RATE = new BigDecimal("18");
    private static final BigDecimal DEPOSIT_AMOUNT = new BigDecimal("3000");
    private static final BigDecimal TOLL_RATE_PER_KM = new BigDecimal("5");
    
    /**
     * Calculate price for self-drive booking
     * @param vehicle The vehicle being booked
     * @param pickupDateTime Pick-up date and time
     * @param dropDateTime Drop date and time
     * @param totalKm Total kilometers to be driven
     * @return BookingPriceResult with pricing breakdown
     */
    public BookingPriceResult calculateSelfDrivePrice(Vehicle vehicle, 
                                                         LocalDateTime pickupDateTime, 
                                                         LocalDateTime dropDateTime, 
                                                         Integer totalKm) {
        
        long durationHours = Duration.between(pickupDateTime, dropDateTime).toHours();
        BigDecimal basePrice = BigDecimal.ZERO;
        BigDecimal tollCharges = BigDecimal.ZERO;
        
        // Calculate toll charges (5 Rs per km for national highway)
        if (totalKm != null && totalKm > 0) {
            tollCharges = TOLL_RATE_PER_KM.multiply(BigDecimal.valueOf(totalKm));
        }
        
        // Calculate base price based on duration
        if (durationHours <= 12) {
            // 12 hours minimum with 250 km range
            basePrice = TWELVE_HOUR_RATE;
        } else if (durationHours <= 24) {
            // 24 hours with 500 km range
            basePrice = TWENTY_FOUR_HOUR_RATE;
        } else {
            // Per day unlimited km
            long days = (durationHours + 23) / 24; // Round up to full days
            basePrice = PER_DAY_RATE.multiply(BigDecimal.valueOf(days));
        }
        
        BigDecimal totalAmount = basePrice.add(tollCharges);
        
        return  new BookingPriceResult(basePrice,tollCharges,totalAmount,DEPOSIT_AMOUNT);
    }
    
    /**
     * Calculate price for with-driver booking
     * @param totalKm Total kilometers to be driven
     * @return BookingPriceResult with pricing breakdown
     */
    public BookingPriceResult calculateWithDriverPrice(Integer totalKm) {
        BigDecimal basePrice = BigDecimal.ZERO;
        BigDecimal tollCharges = BigDecimal.ZERO;
        
        // Per km charge with driver: 18 Rs regardless of distance
        if (totalKm != null && totalKm > 0) {
            basePrice = DRIVER_PER_KM_RATE.multiply(BigDecimal.valueOf(totalKm));
            // Toll charges for national highway
            tollCharges = TOLL_RATE_PER_KM.multiply(BigDecimal.valueOf(totalKm));
        }
        
        BigDecimal totalAmount = basePrice.add(tollCharges);
        
        return new BookingPriceResult(basePrice,tollCharges,totalAmount,DEPOSIT_AMOUNT);

    }
    
    public BigDecimal getDefaultDeposit() {
        return DEPOSIT_AMOUNT;
    }

    public static class BookingPriceResult {
        private BigDecimal basePrice;
        private BigDecimal tollCharges;
        private BigDecimal totalAmount;
        private BigDecimal depositAmount;

        public BookingPriceResult(BigDecimal basePrice, BigDecimal tollCharges, BigDecimal totalAmount, BigDecimal depositAmount) {
            this.basePrice = basePrice;
            this.tollCharges = tollCharges;
            this.totalAmount = totalAmount;
            this.depositAmount = depositAmount;
        }

        // Getters and setters
        public BigDecimal getBasePrice() { return basePrice; }
        public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

        public BigDecimal getTollCharges() { return tollCharges; }
        public void setTollCharges(BigDecimal tollCharges) { this.tollCharges = tollCharges; }

        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

        public BigDecimal getDepositAmount() { return depositAmount; }
        public void setDepositAmount(BigDecimal depositAmount) { this.depositAmount = depositAmount; }
    }
}
