package com.aws.notification.service;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

public abstract class SqsConsumer<T> {
    private final Logger log = LoggerFactory.getLogger(SqsConsumer.class);

    private final String sqsUrl;
    private final ExecutorService executorService;
    private SqsClient sqsClient;
    private Class<T> dataType;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final int maxConcurrency = 20;
    private final Semaphore availableSlots = new Semaphore(maxConcurrency);
    private Thread pollingThread;

    private final AtomicBoolean running = new AtomicBoolean(false);

    public SqsConsumer(String sqsUrl, Class<T> dataType) {
        this.sqsUrl = sqsUrl;
        this.dataType = dataType;
        this.executorService = Executors.newFixedThreadPool(maxConcurrency);
        this.sqsClient = SqsClient.builder()
                .region(Region.US_EAST_1)
                .build();
    }

    protected abstract void process(String receiptHandle, com.aws.notification.service.model.Message<T> data);

    public void start() {
        if (running.compareAndSet(false, true)) {
            this.pollingThread = new Thread(() -> {
                pollMessages();
            }, "sqs-poller");

            this.pollingThread.start();
        }
    }

    public void stop() {
        running.set(false);
        executorService.shutdown();
    }

    private void pollMessages() {
        while (running.get() && !Thread.currentThread().isInterrupted()) {
            int acquiredSlots = 0;

            try {
                availableSlots.acquire();
                acquiredSlots = 1;

                while (acquiredSlots < 10 && availableSlots.tryAcquire()) {
                    acquiredSlots++;
                }

                ReceiveMessageRequest receiveMessageRequest = ReceiveMessageRequest.builder()
                        .queueUrl(this.sqsUrl)
                        .maxNumberOfMessages(acquiredSlots)
                        .waitTimeSeconds(10)
                        .build();

                List<Message> messages = sqsClient.receiveMessage(receiveMessageRequest).messages();
                int unUsedSlots = acquiredSlots - messages.size();

                if (unUsedSlots > 0) {
                    availableSlots.release(unUsedSlots);
                }
                acquiredSlots = 0;
                JavaType type = objectMapper.getTypeFactory()
                        .constructParametricType(com.aws.notification.service.model.Message.class, this.dataType);

                for (Message message : messages) {
                    executorService.submit(() -> {
                        try {
                            com.aws.notification.service.model.Message<T> record = objectMapper.readValue(
                                    message.body(),
                                    type);
                            process(message.receiptHandle(), record);
                        } catch (Exception e) {
                            log.error("Error processing message " + message.messageId() + ": " + e.getMessage());
                        } finally {
                            availableSlots.release();
                        }
                    });
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("Error polling SQS: {}", e.getMessage());
                throw e;

            } finally {
                if (acquiredSlots > 0) {
                    availableSlots.release(acquiredSlots);
                }
            }
        }
    }

    protected void deleteMessage(String receiptHandle) {
        try {
            DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
                    .queueUrl(this.sqsUrl)
                    .receiptHandle(receiptHandle)
                    .build();
            sqsClient.deleteMessage(deleteRequest);
            log.info("Message deleted from SQS successfully {}", receiptHandle);
        } catch (Exception e) {
            System.err.println("Failed to delete message from SQS: " + e.getMessage());
        }
    }
}
