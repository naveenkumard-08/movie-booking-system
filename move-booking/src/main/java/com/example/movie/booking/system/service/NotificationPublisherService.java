package com.example.movie.booking.system.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.aws.notification.service.SqsPublisher;
import com.aws.notification.service.model.Message;
import com.example.movie.booking.system.model.NotificationRequest;

@Service
public class NotificationPublisherService extends SqsPublisher<NotificationRequest> {
    private final Logger log = LoggerFactory.getLogger(NotificationPublisherService.class);

    public NotificationPublisherService(@Value("${aws.sqs.notification.url}") String sqsUrl) {
        super(sqsUrl);
    }

    public boolean publish(NotificationRequest request) {
        try {
            Message<NotificationRequest> message = new Message<>(UUID.randomUUID().toString(), "Notification",
                    LocalDateTime.now(), request);
            String response = super.publish(message);
            log.info("Published notification response: {}", message);
            
            return response != null || response != "";
        } catch (Exception e) {
            log.error("Unable to publish notification response: {}", request);
            return false;
        }
    }
}
