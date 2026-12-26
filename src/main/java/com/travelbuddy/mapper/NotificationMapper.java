package com.travelbuddy.mapper;

import com.travelbuddy.dto.NotificationDtos.NotificationResponse;
import com.travelbuddy.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getType(), n.getMessage(), n.getLink(), n.isSeen(),
                n.getCreatedAt());
    }
}
