package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.NotificationMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Notification;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.NotificationStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.NotificationType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationMapper notificationMapper;

    public NotificationService(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    public Notification queue(Long userId, Long bookingId, NotificationType type, String subject, String body) {
        LocalDateTime now = LocalDateTime.now();
        Notification notification = Notification.builder()
                .userId(userId)
                .bookingId(bookingId)
                .type(type)
                .status(NotificationStatus.PENDING)
                .recipient(String.valueOf(userId))
                .subject(subject)
                .body(body)
                .scheduledAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();
        notificationMapper.insert(notification);
        log.info("notification queued: id={} userId={} type={}", notification.getId(), userId, type);
        return notification;
    }

    public List<Notification> listNotifications(Long userId) {
        ValidationSupport.requireId(userId, "userId");
        return notificationMapper.selectByUserId(userId).stream()
                .sorted(Comparator.comparing(Notification::getCreatedAt).reversed())
                .toList();
    }

    public Notification getNotification(Long userId, Long notificationId) {
        ValidationSupport.requireId(userId, "userId");
        ValidationSupport.requireId(notificationId, "notificationId");
        Notification notification = notificationMapper.selectById(notificationId);
        ValidationSupport.require(notification != null, HttpStatus.NOT_FOUND, "Notification not found");
        ValidationSupport.require(Objects.equals(notification.getUserId(), userId), HttpStatus.FORBIDDEN, "Notification does not belong to user");
        log.debug("getNotification: id={} userId={} status={}", notificationId, userId, notification.getStatus());
        return notification;
    }
}
