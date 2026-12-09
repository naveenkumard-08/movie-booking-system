package com.example.payment.service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.payment.service.PaymentGatewayService;
import com.example.payment.service.PaymentRequestConsumer;
import com.example.payment.service.PaymentService;

@Configuration
public class SqsConsumerConfig {
    @Bean
    public PaymentRequestConsumer paymentRequestConsumer(
            @Value("${aws.sqs.payment-request.url}") String sqsUrl,
            PaymentGatewayService bookingService,
            PaymentService paymentService) {
        return new PaymentRequestConsumer(sqsUrl, bookingService, paymentService);
    }
}
