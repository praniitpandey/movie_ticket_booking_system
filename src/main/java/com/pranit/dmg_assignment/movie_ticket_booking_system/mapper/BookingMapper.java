package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Booking;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface BookingMapper {

    @Select("SELECT * FROM bookings WHERE id = #{id}")
    Booking selectById(Long id);

    @Select("SELECT * FROM bookings WHERE customer_id = #{customerId} ORDER BY created_at DESC")
    List<Booking> selectByCustomerId(Long customerId);

    @Insert("INSERT INTO bookings (booking_reference, customer_id, show_id, hold_id, status, subtotal_amount, discount_amount, total_amount, refund_amount, discount_code, booked_at, cancelled_at, created_at, updated_at) VALUES (#{bookingReference}, #{customerId}, #{showId}, #{holdId}, #{status}, #{subtotalAmount}, #{discountAmount}, #{totalAmount}, #{refundAmount}, #{discountCode}, #{bookedAt}, #{cancelledAt}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Booking booking);

    @Update("UPDATE bookings SET status = #{status}, refund_amount = #{refundAmount}, cancelled_at = #{cancelledAt}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateStatus(Booking booking);
}
