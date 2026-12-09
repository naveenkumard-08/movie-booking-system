package com.example.movie.booking.system.model;

import com.movie.booking.common.enums.BookingStatus;

public record CurrentBookingStatus(String bookingId, String showId, String user, BookingStatus status) {
    
}
