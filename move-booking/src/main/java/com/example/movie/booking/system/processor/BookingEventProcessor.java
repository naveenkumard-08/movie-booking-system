package com.example.movie.booking.system.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.movie.booking.system.event.BookingEvent;
import com.example.movie.booking.system.service.PaymentRequestPublishService;
import com.movie.booking.common.PaymentRequest;

import tools.jackson.databind.ObjectMapper;

@Service
public class BookingEventProcessor {
    private final Logger log = LoggerFactory.getLogger(BookingEventProcessor.class);

    private final PaymentRequestPublishService paymentRequestPublishService;
    private final ObjectMapper objectMapper;

    public BookingEventProcessor(PaymentRequestPublishService paymentRequestPublishService, ObjectMapper objectMapper) {
        this.paymentRequestPublishService = paymentRequestPublishService;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void processEvent(BookingEvent event) {
        log.info("Received booking event: {}", event);
        PaymentRequest paymentRequest = objectMapper.readValue(event.request().payload(), PaymentRequest.class);

        paymentRequestPublishService.publish(paymentRequest);
    }
}
