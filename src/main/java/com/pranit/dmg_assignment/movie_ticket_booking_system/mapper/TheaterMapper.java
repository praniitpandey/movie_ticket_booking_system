package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Theater;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface TheaterMapper {

    @Select("SELECT * FROM theaters ORDER BY id")
    List<Theater> selectAll();

    @Select("SELECT * FROM theaters WHERE id = #{id}")
    Theater selectById(Long id);

    @Select("SELECT * FROM theaters WHERE city_id = #{cityId} ORDER BY name")
    List<Theater> selectByCityId(Long cityId);

    @Insert("INSERT INTO theaters (city_id, name, address, status, created_at, updated_at) VALUES (#{cityId}, #{name}, #{address}, #{status}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Theater theater);

    @Update("UPDATE theaters SET city_id = #{cityId}, name = #{name}, address = #{address}, status = #{status}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(Theater theater);
}
