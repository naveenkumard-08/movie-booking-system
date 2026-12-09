package com.example.payment.service.processor;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.aws.notification.service.SqsPublisher;
import com.aws.notification.service.model.Message;
import com.example.payment.service.events.PaymentResponseEvent;
import com.movie.booking.common.PaymentResponse;

@Service
public class PaymentResponseProcessor extends SqsPublisher<PaymentResponse> {
    private final Logger log = LoggerFactory.getLogger(PaymentResponseProcessor.class);

    public PaymentResponseProcessor(@Value("${aws.sqs.payment-response.url}") String sqsUrl) {
        super(sqsUrl);
    }

    @EventListener 
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void processEvent(PaymentResponseEvent event) {
        log.info("Received PaymentResponseEvent: {}", event);

        try {
            super.publish(new Message<PaymentResponse>(UUID.randomUUID().toString(), "payment-response",
                    LocalDateTime.now(), event.response()));
            log.info("Succesfully published payment response: {}", event.response());
        } catch (RuntimeException e) {
            log.error("unable to publish payment response: {}", e.getMessage());
        }
    }
}
