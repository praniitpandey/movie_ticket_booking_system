package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Seat;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SeatMapper {

    @Select("SELECT * FROM seats WHERE id = #{id}")
    Seat selectById(Long id);

    @Select("SELECT * FROM seats WHERE screen_id = #{screenId} ORDER BY id")
    List<Seat> selectByScreenId(Long screenId);

    @Insert("INSERT INTO seats (screen_id, row_label, seat_number, seat_type, active, created_at, updated_at) VALUES (#{screenId}, #{rowLabel}, #{seatNumber}, #{seatType}, #{active}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Seat seat);
}
