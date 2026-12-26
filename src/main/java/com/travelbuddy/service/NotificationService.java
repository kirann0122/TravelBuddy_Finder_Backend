package com.travelbuddy.service;

import com.travelbuddy.dto.NotificationDtos.NotificationResponse;
import com.travelbuddy.dto.NotificationDtos.UnreadCountResponse;
import com.travelbuddy.entity.Notification;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.NotificationType;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.mapper.NotificationMapper;
import com.travelbuddy.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    /** Creates a notification for a user. Joins the caller's transaction. */
    @Transactional
    public void send(User user, NotificationType type, String message, String link) {
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setMessage(message.length() > 300 ? message.substring(0, 297) + "..." : message);
        n.setLink(link);
        notificationRepository.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> list(Long userId, int limit) {
        int size = Math.min(Math.max(limit, 1), 100);
        return notificationRepository.findByUserIdOrderByCreatedAtDescIdDesc(userId, PageRequest.of(0, size))
                .stream().map(notificationMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse unreadCount(Long userId) {
        return new UnreadCountResponse(notificationRepository.countByUserIdAndSeenFalse(userId));
    }

    @Transactional
    public NotificationResponse markRead(Long id, Long userId) {
        Notification n = notificationRepository.findById(id)
                .filter(x -> x.getUser().getId().equals(userId))
                .orElseThrow(() -> ApiException.notFound("Notification not found"));
        n.setSeen(true);
        return notificationMapper.toResponse(n);
    }

    @Transactional
    public void markAllRead(Long userId) {
        notificationRepository.markAllSeen(userId);
    }
}
