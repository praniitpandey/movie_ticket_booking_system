package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.exception.ApiException;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.NotificationMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Notification;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.NotificationStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.NotificationType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationMapper notificationMapper;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void shouldQueueNotification() {
        Notification notification = notificationService.queue(5L, 10L, NotificationType.BOOKING_CONFIRMATION, "Subject", "Body");

        assertThat(notification).isNotNull();
        assertThat(notification.getUserId()).isEqualTo(5L);
        assertThat(notification.getBookingId()).isEqualTo(10L);
        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(notification.getType()).isEqualTo(NotificationType.BOOKING_CONFIRMATION);
        assertThat(notification.getRecipient()).isEqualTo("5");
        assertThat(notification.getSubject()).isEqualTo("Subject");
        assertThat(notification.getBody()).isEqualTo("Body");
        assertThat(notification.getCreatedAt()).isNotNull();
        assertThat(notification.getUpdatedAt()).isNotNull();

        verify(notificationMapper).insert(any(Notification.class));
    }

    @Test
    void shouldSortNotificationsByCreatedAtDesc() {
        Notification older = Notification.builder()
                .id(1L)
                .userId(7L)
                .status(NotificationStatus.SENT)
                .type(NotificationType.SHOW_REMINDER)
                .recipient("7")
                .subject("Old")
                .body("Old body")
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .build();
        Notification newer = Notification.builder()
                .id(2L)
                .userId(7L)
                .status(NotificationStatus.SENT)
                .type(NotificationType.SHOW_REMINDER)
                .recipient("7")
                .subject("New")
                .body("New body")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(notificationMapper.selectByUserId(7L)).thenReturn(List.of(older, newer));

        var notifications = notificationService.listNotifications(7L);

        assertThat(notifications).hasSize(2);
        assertThat(notifications.get(0).getId()).isEqualTo(2L);
        assertThat(notifications.get(1).getId()).isEqualTo(1L);
    }

    @Test
    void shouldRejectUnauthorizedNotificationAccess() {
        Notification record = Notification.builder()
                .id(11L)
                .userId(5L)
                .status(NotificationStatus.PENDING)
                .type(NotificationType.BOOKING_CONFIRMATION)
                .recipient("5")
                .subject("Subject")
                .body("Body")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(notificationMapper.selectById(11L)).thenReturn(record);

        assertThatThrownBy(() -> notificationService.getNotification(7L, 11L))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("status", org.springframework.http.HttpStatus.FORBIDDEN)
                .hasMessageContaining("Notification does not belong to user");
    }
}
