package com.movie.booking.common;

import java.util.Map;

import com.movie.booking.common.enums.PaymentMethod;

public record PaymentRequest(String paymentId,
        double amount,
        String bookingId,
        String userId,
        String currency,
        PaymentMethod paymentMethod,
        Map<PaymentMethod, String> paymentDetails) {
}
