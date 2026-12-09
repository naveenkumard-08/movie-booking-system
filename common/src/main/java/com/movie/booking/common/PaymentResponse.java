package com.movie.booking.common;

import com.movie.booking.common.enums.PaymentStatus;

public record PaymentResponse(String id,
        PaymentStatus status,
        String message,
        Transaction transaction) {
}
