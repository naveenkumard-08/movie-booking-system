package com.example.movie.booking.system.strategy;

public abstract class SeatPricingStrategy {
    protected final double basePrice;
    public SeatPricingStrategy(double basePrice) {
        this.basePrice = basePrice;
    }
    
    public abstract double calculatePrice();
}
