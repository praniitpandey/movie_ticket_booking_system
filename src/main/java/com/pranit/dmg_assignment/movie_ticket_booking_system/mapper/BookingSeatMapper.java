package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.BookingSeat;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookingSeatMapper {

    @Select("SELECT * FROM booking_seats WHERE id = #{id}")
    BookingSeat selectById(Long id);

    @Select("SELECT * FROM booking_seats WHERE booking_id = #{bookingId} ORDER BY id")
    List<BookingSeat> selectByBookingId(Long bookingId);

    @Insert("INSERT INTO booking_seats (booking_id, show_seat_id, row_label, seat_number, seat_type, price, created_at) VALUES (#{bookingId}, #{showSeatId}, #{rowLabel}, #{seatNumber}, #{seatType}, #{price}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BookingSeat bookingSeat);
}
