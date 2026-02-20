package com.cts.service;

import com.cts.dto.NotificationResponse;
import com.cts.model.Notification;
import com.cts.model.NotificationStatus;
import com.cts.repository.NotificationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /** Create and persist a NEW notification for a user. */
    @Transactional
    public Notification create(Long userId, String message) {
        Notification n = Notification.builder()
                .userId(userId)
                .message(message)
                .status(NotificationStatus.NEW)
                .createdAt(LocalDateTime.now())
                .build();
        return notificationRepository.save(n);
    }

    /** List notifications for a user ordered by newest first. */
    public List<Notification> listForUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /** Get unread count for a user. */
    public long unreadCount(Long userId) {
        return notificationRepository.countByUserIdAndStatus(userId, NotificationStatus.NEW);
    }

    /** Mark as READ (id must exist) */
    @Transactional
    public Notification markRead(Long notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));
        if (n.getStatus() != NotificationStatus.READ) {
            n.setStatus(NotificationStatus.READ);
            n.setReadAt(LocalDateTime.now());
        }
        return notificationRepository.save(n);
    }

    public NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .userId(n.getUserId())
                .message(n.getMessage())
                .status(n.getStatus())
                .createdAt(n.getCreatedAt())
                .readAt(n.getReadAt())
                .build();
    }
}
