package com.example.movie.booking.system.model;

import java.time.LocalDateTime;

import com.movie.booking.common.enums.BookingEventStatus;

public record BookingEventRequest(String eventId,
                String bookingId,
                String eventType,
                LocalDateTime eventDateTime,
                BookingEventStatus bookingEventStatus,
                String payload) {
}
