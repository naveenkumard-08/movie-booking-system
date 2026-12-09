package com.example.movie.booking.system.model;

import com.movie.booking.common.enums.SeatType;

public record Seat(String id, String name, Double basePrice, SeatType seatType) {
    
}
