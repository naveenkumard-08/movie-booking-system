package com.example.movie.booking.system.strategy;

public class ReclinerSeatPricingStrategy extends SeatPricingStrategy {

    public ReclinerSeatPricingStrategy(double basePrice) {
        super(basePrice);
    }

    @Override
    public double calculatePrice() {
        return this.basePrice * 3;
    }
}
