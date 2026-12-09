package com.example.payment.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.payment.service.events.PaymentResponseEvent;
import com.movie.booking.common.PaymentResponse;

@Service
public class PaymentService {
    private final ApplicationEventPublisher applicationEventPublisher;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    private final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private static final String INSERT_PAYMENT_SQL = """
            INSERT INTO payment  (id,transaction_id,created_at, updated_at, status, amount, booking_id, comment)
            VALUES (:id, :transactionId, :createdAt, :updatedAt, :status, :amount, :bookingId, :comment)
            """;

    public PaymentService(ApplicationEventPublisher applicationEventPublisher,
            NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.applicationEventPublisher = applicationEventPublisher;
        this.jdbcTemplate = namedParameterJdbcTemplate;
    }

    @Transactional
    public boolean updatePaymentDetails(PaymentResponse paymentResponse) {
        String id = paymentResponse.id();
        String transactionId = paymentResponse.transaction().transactionId();
        String status = paymentResponse.status().name();
        Double amount = paymentResponse.transaction().request().amount();
        String bookingId = paymentResponse.transaction().request().bookingId();
        String comment = paymentResponse.message();

        try {
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("id", id)
                    .addValue("transactionId", transactionId)
                    .addValue("status", status)
                    .addValue("amount", amount)
                    .addValue("bookingId", bookingId)
                    .addValue("createdAt", Instant.now())
                    .addValue("comment", comment)
                    .addValue("updatedAt", Instant.now());

            int count = jdbcTemplate.update(INSERT_PAYMENT_SQL, params);
            if (count < 0) {
                log.info("Unable to update payment details for booking id: {}", bookingId);
                return false;
            }
        } catch (Exception e) {
            String message = String.format("Unable to update payment details for booking id: {}", bookingId);
            log.info(message);
            throw new RuntimeException(message);
        }
        log.info("Payment is updated succesfully : {}", bookingId);

        applicationEventPublisher.publishEvent(new PaymentResponseEvent(paymentResponse));

        return true;
    }
}
