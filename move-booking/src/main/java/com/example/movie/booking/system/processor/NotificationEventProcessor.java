package com.example.movie.booking.system.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.movie.booking.system.event.NotificationEvent;
import com.example.movie.booking.system.model.NotificationRequest;
import com.example.movie.booking.system.service.NotificationPublisherService;
import com.movie.booking.common.PaymentResponse;
import com.movie.booking.common.enums.PaymentStatus;

@Service
public class NotificationEventProcessor {
    private final Logger log = LoggerFactory.getLogger(NotificationEventProcessor.class);

    private final NotificationPublisherService notificationPublisherService;

    public NotificationEventProcessor(NotificationPublisherService notificationPublisherService) {
        this.notificationPublisherService = notificationPublisherService;
    }

    @EventListener
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(NotificationEvent event) {
        log.info("Received notfication event {}", event);
        PaymentResponse paymentResponse = event.response();
        if (paymentResponse == null || paymentResponse.status() != PaymentStatus.Success) {
            return;
        }

        NotificationRequest notification = new NotificationRequest(paymentResponse.transaction().request().bookingId(),
                0,
                paymentResponse.id(),
                paymentResponse.transaction().request().userId(),
                "naveendesaiaws@gmail.com");

        notificationPublisherService.publish(notification);
    }
}
