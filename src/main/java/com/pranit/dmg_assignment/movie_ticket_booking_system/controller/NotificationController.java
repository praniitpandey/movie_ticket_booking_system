package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Notification;
import com.pranit.dmg_assignment.movie_ticket_booking_system.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<Notification>> listNotifications(@RequestHeader("X-User-Id") Long userId) {
        log.info("listNotifications: userId={}", userId);
        return ResponseEntity.ok(notificationService.listNotifications(userId));
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<Notification> getNotification(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long notificationId
    ) {
        log.info("getNotification: userId={} notificationId={}", userId, notificationId);
        return ResponseEntity.ok(notificationService.getNotification(userId, notificationId));
    }
}
