package com.example.movie.booking.system.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.aws.notification.service.SqsPublisher;
import com.aws.notification.service.model.Message;
import com.movie.booking.common.PaymentRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

@Service
public class PaymentRequestPublishService extends SqsPublisher<PaymentRequest> {

    private final Logger log = LoggerFactory.getLogger(PaymentRequestPublishService.class);

    public PaymentRequestPublishService(@Value("${aws.sqs.payment-request.url}") String sqsUrl) {
        super(sqsUrl);
    }

    public boolean publish(PaymentRequest request) {
        log.info("Publishing payment request : {}", request);
        try {
            Message<PaymentRequest> message = new Message<>(UUID.randomUUID().toString(), "PaymentRequest",
                    LocalDateTime.now(), request);
            String response = super.publish(message);
            return response != null || response != "";
        } catch (Exception e) {
            log.error("unable to publish the message " + e.getMessage());
            return false;
        }
    }
}
