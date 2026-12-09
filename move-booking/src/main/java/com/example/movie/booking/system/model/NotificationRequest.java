package com.example.movie.booking.system.model;

public record NotificationRequest(String bookingId,
        int showId,
        String paymentId,
        String user,
        String email) {
}
