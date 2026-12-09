package com.movie.booking.common;

import java.time.LocalDateTime;

public record Transaction(String transactionId,
        PaymentRequest request,
        LocalDateTime timeStamp) {
}
