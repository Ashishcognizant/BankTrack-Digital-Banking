package com.cts.controller;

import com.cts.dto.NotificationResponse;
import com.cts.dto.SendNotificationRequest;
import com.cts.model.User;
import com.cts.repository.NotificationRepository;
import com.cts.repository.UserRepository;
import com.cts.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    /** Logged-in user's notifications */
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> myNotifications(Principal principal) {
        Long me = userRepository.findByEmail(principal.getName())
                .map(User::getId).orElseThrow();
        var list = notificationService.listForUser(me).stream()
                .map(notificationService::toResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    /** Unread count for logged-in user */
    @GetMapping("/unread-count")
    public ResponseEntity<Long> unreadCount(Principal principal) {
        Long me = userRepository.findByEmail(principal.getName())
                .map(User::getId).orElseThrow();
        return ResponseEntity.ok(notificationService.unreadCount(me));
    }

    /** Mark a notification as READ (owner OR ADMIN/OFFICER) */
    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markRead(
            @PathVariable Long id, Principal principal) {

        var current = userRepository.findByEmail(principal.getName()).orElseThrow();
        var notif = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + id));

        // Allow if owner OR has ADMIN/OFFICER role
        boolean isOwner = notif.getUserId().equals(current.getId());
        boolean elevated = current.getRole().name().equals("ADMIN") || current.getRole().name().equals("OFFICER");

        if (!isOwner && !elevated) {
            return ResponseEntity.status(403).build();
        }

        var saved = notificationService.markRead(id);
        return ResponseEntity.ok(notificationService.toResponse(saved));
    }

    /** ADMIN/OFFICER: Send manual notification to any user */
    @PostMapping("/admin/send")
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER')")
    public ResponseEntity<NotificationResponse> send(@Valid @RequestBody SendNotificationRequest req) {
        // Validate target user exists
        userRepository.findById(req.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Target user not found: " + req.getUserId()));

        var saved = notificationService.create(req.getUserId(), req.getMessage());
        return ResponseEntity.ok(notificationService.toResponse(saved));
    }

    /** ADMIN/OFFICER: View notifications for a specific user */
    @GetMapping("/admin/users/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','OFFICER')")
    public ResponseEntity<List<NotificationResponse>> listForUser(@PathVariable Long userId) {
        var list = notificationService.listForUser(userId).stream()
                .map(notificationService::toResponse)
                .toList();
        return ResponseEntity.ok(list);
    }
}