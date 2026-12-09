package com.aws.notification.service;

import org.springframework.stereotype.Service;

import com.aws.notification.service.model.Message;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;
import tools.jackson.databind.ObjectMapper;

@Service
public abstract class SqsPublisher<T> {
    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String sqsUrl;
    //private final Consumer<String> consumer;

    public SqsPublisher(String sqsUrl) {
        this.sqsClient = SqsClient.builder()
                .region(Region.US_EAST_1)
                .build();

        this.sqsUrl = sqsUrl;
       // this.consumer = consumer;
    }

    protected String publish(Message<T> message) {
        try {
            String messageBody = objectMapper.writeValueAsString(message);

            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(sqsUrl)
                    .messageBody(messageBody)
                    .build();

            SendMessageResponse response = sqsClient.sendMessage(request);
           // consumer.accept(response.messageId());
            return response.messageId();
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize notification payload", e);
        }
    }
}
