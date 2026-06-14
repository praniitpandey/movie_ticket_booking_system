package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Screen;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ScreenMapper {

    @Select("SELECT * FROM screens WHERE id = #{id}")
    Screen selectById(Long id);

    @Select("SELECT * FROM screens WHERE theater_id = #{theaterId} ORDER BY id")
    List<Screen> selectByTheaterId(Long theaterId);

    @Insert("INSERT INTO screens (theater_id, name, total_rows, total_columns, total_seats, active, created_at, updated_at) VALUES (#{theaterId}, #{name}, #{totalRows}, #{totalColumns}, #{totalSeats}, #{active}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Screen screen);

    @Update("UPDATE screens SET theater_id = #{theaterId}, name = #{name}, total_rows = #{totalRows}, total_columns = #{totalColumns}, total_seats = #{totalSeats}, active = #{active}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(Screen screen);
}
