package com.example.movie.booking.system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.movie.booking.system.PaymentResponseConsumer;
import com.example.movie.booking.system.service.BookingService;

@Configuration
public class SqsConsumerConfig {
    @Bean
    public PaymentResponseConsumer paymentResponseConsumer(
            @Value("${aws.sqs.payment-response.url}") String sqsUrl,
            BookingService bookingService) {
                
        return new PaymentResponseConsumer(sqsUrl, bookingService);
    }
}
