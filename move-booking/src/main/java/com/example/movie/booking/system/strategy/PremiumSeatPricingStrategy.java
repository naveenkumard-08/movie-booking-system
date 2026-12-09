package com.example.movie.booking.system.strategy;

public class PremiumSeatPricingStrategy extends SeatPricingStrategy {
    public PremiumSeatPricingStrategy(double basePrice) {
        super(basePrice);
    }

    @Override
    public double calculatePrice() {
        return this.basePrice * 2;
    }
}
