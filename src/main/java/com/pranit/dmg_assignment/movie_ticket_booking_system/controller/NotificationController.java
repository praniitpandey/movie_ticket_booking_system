package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> listNotifications(@RequestHeader("X-User-Id") Long userId) {
        return ApiResponseFactory.ok("notification", "list-by-user");
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<Map<String, Object>> getNotification(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long notificationId
    ) {
        return ApiResponseFactory.ok("notification", "get");
    }
}
