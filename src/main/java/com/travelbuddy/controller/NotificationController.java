package com.travelbuddy.controller;

import com.travelbuddy.dto.CommonDtos.MessageResponse;
import com.travelbuddy.dto.NotificationDtos.NotificationResponse;
import com.travelbuddy.dto.NotificationDtos.UnreadCountResponse;
import com.travelbuddy.security.SecurityUtil;
import com.travelbuddy.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationResponse> list(@RequestParam(defaultValue = "50") int limit) {
        return notificationService.list(SecurityUtil.requireUserId(), limit);
    }

    /** Number shown on the bell icon. */
    @GetMapping("/unread-count")
    public UnreadCountResponse unreadCount() {
        return notificationService.unreadCount(SecurityUtil.requireUserId());
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) {
        return notificationService.markRead(id, SecurityUtil.requireUserId());
    }

    @PostMapping("/read-all")
    public MessageResponse markAllRead() {
        notificationService.markAllRead(SecurityUtil.requireUserId());
        return new MessageResponse("All notifications marked as read");
    }
}
