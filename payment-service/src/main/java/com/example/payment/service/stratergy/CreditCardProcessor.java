package com.example.payment.service.stratergy;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.payment.service.PaymentProcessor;
import com.movie.booking.common.PaymentRequest;
import com.movie.booking.common.PaymentResponse;
import com.movie.booking.common.Transaction;
import com.movie.booking.common.enums.PaymentStatus;

@Service
public class CreditCardProcessor extends PaymentProcessor {
    private final Logger log = LoggerFactory.getLogger(CreditCardProcessor.class);

    @Override
    protected PaymentResponse doProcess(PaymentRequest request) {
        log.info("Processing credit card payment of amount " + request.amount() + " " + request.currency()
                + " for booking id " + request.bookingId());
        
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            return new PaymentResponse(UUID.randomUUID().toString(), PaymentStatus.Failed, "Some error has occured", null);
        }

        Transaction transaction = new Transaction(UUID.randomUUID().toString(), request, LocalDateTime.now());
        return new PaymentResponse(UUID.randomUUID().toString(), PaymentStatus.Success, "", transaction);
    }
}
