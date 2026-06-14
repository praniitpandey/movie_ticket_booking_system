package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Payment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface PaymentMapper {

    @Select("SELECT * FROM payments WHERE id = #{id}")
    Payment selectById(Long id);

    @Select("SELECT * FROM payments WHERE booking_id = #{bookingId} ORDER BY id")
    List<Payment> selectByBookingId(Long bookingId);

    @Insert("INSERT INTO payments (booking_id, amount, refunded_amount, payment_method, status, provider_reference, failure_reason, paid_at, refunded_at, created_at, updated_at) VALUES (#{bookingId}, #{amount}, #{refundedAmount}, #{paymentMethod}, #{status}, #{providerReference}, #{failureReason}, #{paidAt}, #{refundedAt}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Payment payment);

    @Update("UPDATE payments SET refunded_amount = #{refundedAmount}, status = #{status}, refunded_at = #{refundedAt}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateStatus(Payment payment);
}
