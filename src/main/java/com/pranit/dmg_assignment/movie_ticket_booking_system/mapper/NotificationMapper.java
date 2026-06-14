package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Notification;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Select("SELECT * FROM notifications WHERE id = #{id}")
    Notification selectById(Long id);

    @Select("SELECT * FROM notifications WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Notification> selectByUserId(Long userId);

    @Insert("INSERT INTO notifications (user_id, booking_id, type, status, recipient, subject, body, failure_reason, scheduled_at, sent_at, created_at, updated_at) VALUES (#{userId}, #{bookingId}, #{type}, #{status}, #{recipient}, #{subject}, #{body}, #{failureReason}, #{scheduledAt}, #{sentAt}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);
}
