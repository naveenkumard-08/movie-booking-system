package com.example.payment.service;

import com.movie.booking.common.PaymentRequest;
import com.movie.booking.common.PaymentResponse;
import com.movie.booking.common.enums.PaymentStatus;

public abstract class PaymentProcessor {
    private static final int MAX_RETRIES = 3;

    public PaymentResponse processPayment(PaymentRequest request) {
        int attempts = 0;
        PaymentResponse response = null;

        do {
            try {
                response = doProcess(request);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            attempts++;
        } while (response != null && response.status() == PaymentStatus.Failed && attempts < MAX_RETRIES);

        return response;
    }

    protected abstract PaymentResponse doProcess(PaymentRequest request) throws InterruptedException;
}
