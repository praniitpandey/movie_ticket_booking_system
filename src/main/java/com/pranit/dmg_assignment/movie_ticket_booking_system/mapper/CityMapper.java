package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.City;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CityMapper {

    @Select("SELECT * FROM cities ORDER BY id")
    List<City> selectAll();

    @Select("SELECT * FROM cities WHERE id = #{id}")
    City selectById(Long id);

    @Select("SELECT * FROM cities WHERE active = true ORDER BY name")
    List<City> selectActive();

    @Insert("INSERT INTO cities (name, state, country, active, created_at, updated_at) VALUES (#{name}, #{state}, #{country}, #{active}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(City city);

    @Update("UPDATE cities SET name = #{name}, state = #{state}, country = #{country}, active = #{active}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(City city);
}
