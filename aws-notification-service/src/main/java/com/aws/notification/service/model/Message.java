package com.aws.notification.service.model;

import java.time.LocalDateTime;

public record Message<T>(String messageId, String eventType, LocalDateTime time, T payload) {
}