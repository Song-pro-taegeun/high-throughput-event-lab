package com.eventscale.notification.dto;

import com.eventscale.notification.entity.Notification;
import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long memberId,
        String eventType,
        String message,
        LocalDateTime createdAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getMemberId(),
                notification.getEventType(),
                notification.getMessage(),
                notification.getCreatedAt()
        );
    }
}
