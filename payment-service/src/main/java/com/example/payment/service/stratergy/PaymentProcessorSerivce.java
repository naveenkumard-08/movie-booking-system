package com.example.payment.service.stratergy;

import org.springframework.stereotype.Service;

import com.example.payment.service.PaymentProcessor;
import com.movie.booking.common.enums.PaymentMethod;

@Service
public class PaymentProcessorSerivce {
    public PaymentProcessor getPaymentProcessor(PaymentMethod paymentMethod) {
        return switch (paymentMethod) {
            case CreditCard -> new CreditCardProcessor();
            default -> throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod);
        };
    }
}
