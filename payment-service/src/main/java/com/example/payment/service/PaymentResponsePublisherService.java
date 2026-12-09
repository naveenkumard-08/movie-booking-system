package com.example.payment.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.aws.notification.service.SqsPublisher;
import com.aws.notification.service.model.Message;
import com.movie.booking.common.PaymentResponse;

@Service
public class PaymentResponsePublisherService extends SqsPublisher<PaymentResponse> {
    private final Logger log = LoggerFactory.getLogger(PaymentGatewayService.class);

    public PaymentResponsePublisherService(@Value("${aws.sqs.payment-response.url}") String sqsUrl) {
        super(sqsUrl);
    }

    public boolean publish(PaymentResponse paymentResponse) {
        try {
            Message<PaymentResponse> message = new Message<>(UUID.randomUUID().toString(), "PaymentResponse",
                    LocalDateTime.now(), paymentResponse);
            String response = super.publish(message);
            log.info("Succesfully published payment response for the book Id : {}", paymentResponse);
            
            return response != null || response != "";
        } catch (Exception e) {
            log.error("unable to publish the message for book id " + paymentResponse.transaction().request().bookingId()
                    + e.getMessage());
            return false;
        }
    }
}
