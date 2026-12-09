package com.example.payment.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.example.payment.service.stratergy.PaymentProcessorSerivce;
import com.movie.booking.common.PaymentRequest;
import com.movie.booking.common.PaymentResponse;

@Service
public class PaymentGatewayService {
    private final Logger log = LoggerFactory.getLogger(PaymentGatewayService.class);

    private final PaymentProcessorSerivce paymentProcessorSerivce;

    public PaymentGatewayService(PaymentProcessorSerivce paymentProcessorSerivce,
            ApplicationEventPublisher applicationEventPublisher) {
        this.paymentProcessorSerivce = paymentProcessorSerivce;
    }

    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Processing payment request for booking id: {} with payment request id :{} ", request.bookingId(),
                request.paymentId());
        PaymentProcessor processor = paymentProcessorSerivce.getPaymentProcessor(request.paymentMethod());

        return processor.processPayment(request);
    }
}
