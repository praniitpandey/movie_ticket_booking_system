package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Movie;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MovieMapper {

    @Select("SELECT * FROM movies ORDER BY id")
    List<Movie> selectAll();

    @Select("SELECT * FROM movies WHERE id = #{id}")
    Movie selectById(Long id);

    @Insert("INSERT INTO movies (title, description, language, genre, duration_minutes, certification, release_date, active, created_at, updated_at) VALUES (#{title}, #{description}, #{language}, #{genre}, #{durationMinutes}, #{certification}, #{releaseDate}, #{active}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Movie movie);

    @Update("UPDATE movies SET title = #{title}, description = #{description}, language = #{language}, genre = #{genre}, duration_minutes = #{durationMinutes}, certification = #{certification}, release_date = #{releaseDate}, active = #{active}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(Movie movie);
}
