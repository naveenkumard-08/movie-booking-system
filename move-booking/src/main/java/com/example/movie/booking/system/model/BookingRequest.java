package com.example.movie.booking.system.model;

import java.util.List;

public record BookingRequest(String id,
                List<Seat> seats,
                int showId) {
}
