package com.example.movie.booking.system;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.aws.notification.service.SqsConsumer;
import com.aws.notification.service.model.Message;
import com.example.movie.booking.system.service.BookingService;
import com.movie.booking.common.PaymentResponse;

import jakarta.annotation.PreDestroy;

@Component
public class PaymentResponseConsumer extends SqsConsumer<PaymentResponse> {
    private final Logger log = LoggerFactory.getLogger(PaymentResponseConsumer.class);

    private final BookingService bookingService;

    public PaymentResponseConsumer(@Value("${aws.sqs.payment-response.url}") String sqsUrl,
            BookingService bookingService) {
        super(sqsUrl, PaymentResponse.class);
        this.bookingService = bookingService;

        super.start();
    }

    @Override
    protected void process(String receiptHandle, Message<PaymentResponse> data) {
        if (!data.eventType().equals("payment-response")) {
            return;
        }
        log.info("Payment Response received : {} with receiptHandle: {}", data, receiptHandle);

        boolean result = bookingService.updateBookingStatus(data.payload());
        if (result) {
            super.deleteMessage(receiptHandle);
        }
    }

    @PreDestroy
    public void stop() {
        super.stop();
    }
}
