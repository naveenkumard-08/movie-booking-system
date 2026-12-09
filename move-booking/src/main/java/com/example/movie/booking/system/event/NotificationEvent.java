package com.example.movie.booking.system.event;

import com.movie.booking.common.PaymentResponse;

public record NotificationEvent(PaymentResponse response) {
}