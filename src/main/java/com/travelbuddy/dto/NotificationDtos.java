package com.travelbuddy.dto;

import com.travelbuddy.entity.enums.NotificationType;

import java.time.Instant;

public final class NotificationDtos {

    private NotificationDtos() {
    }

    public record NotificationResponse(Long id, NotificationType type, String message, String link, boolean read,
                                       Instant createdAt) {
    }

    public record UnreadCountResponse(long count) {
    }
}
