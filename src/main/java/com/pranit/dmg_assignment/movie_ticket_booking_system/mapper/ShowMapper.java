package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Show;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ShowMapper {

    @Select("SELECT * FROM shows WHERE id = #{id}")
    Show selectById(Long id);

    @Select("SELECT * FROM shows ORDER BY starts_at")
    List<Show> selectAll();

    @Select("SELECT * FROM shows WHERE movie_id = #{movieId} ORDER BY starts_at")
    List<Show> selectByMovieId(Long movieId);

    @Insert("INSERT INTO shows (movie_id, screen_id, starts_at, ends_at, status, created_at, updated_at) VALUES (#{movieId}, #{screenId}, #{startsAt}, #{endsAt}, #{status}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Show show);

    @Update("UPDATE shows SET movie_id = #{movieId}, screen_id = #{screenId}, starts_at = #{startsAt}, ends_at = #{endsAt}, status = #{status}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(Show show);
}
