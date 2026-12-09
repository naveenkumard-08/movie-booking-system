package com.example.movie.booking.system.strategy;

public class RegularSeatPricingStrategy extends SeatPricingStrategy {
    public RegularSeatPricingStrategy(double basePrice) {
        super(basePrice);
    }

    @Override
    public double calculatePrice() {
        return this.basePrice * 1;
    }
}
