package com.example.payment.service;

import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.aws.notification.service.SqsConsumer;
import com.aws.notification.service.model.Message;
import com.movie.booking.common.PaymentRequest;
import com.movie.booking.common.PaymentResponse;

import jakarta.annotation.PreDestroy;

@Component
public class PaymentRequestConsumer extends SqsConsumer<PaymentRequest> {
    private final Logger log = LoggerFactory.getLogger(PaymentRequestConsumer.class);
    private final PaymentGatewayService paymentGatewayService;
    private final PaymentService paymentService;

    public PaymentRequestConsumer(String sqsUrl,
            PaymentGatewayService paymentGatewayService,
            PaymentService paymentService) {
        super(sqsUrl, PaymentRequest.class);
        this.paymentGatewayService = paymentGatewayService;
        this.paymentService = paymentService;

        super.start();
    }

    @PreDestroy
    public void stop() {
        super.stop();
    }

    @Override
    protected void process(String receiptHandle, Message<PaymentRequest> data) {
        if (!data.eventType().equals("PaymentRequest")) {
            return;
        }
        log.info("Payment Request Received : {} with receiptHandle: {}", data, receiptHandle);

        PaymentResponse paymentResponse = paymentGatewayService.processPayment(data.payload());
        log.info("Received payment response", paymentResponse);
       
        boolean result = paymentService.updatePaymentDetails(paymentResponse);
        if (result) {
            super.deleteMessage(receiptHandle);
        }
    }
}
