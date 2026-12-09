package com.example.movie.booking.system.strategy;

import java.util.Objects;

import org.springframework.stereotype.Service;

import com.movie.booking.common.enums.SeatType;

@Service 
public class PriceCalculationService {
    public SeatPricingStrategy getStrategy(SeatType seatType, double basePrice) {
        Objects.requireNonNull(seatType, "SeatType must not be null");

        return switch (seatType) {
            case Premium -> new PremiumSeatPricingStrategy(basePrice);
            case Recliner -> new ReclinerSeatPricingStrategy(basePrice);
            case Regular -> new RegularSeatPricingStrategy(basePrice);
        };
    }
}
