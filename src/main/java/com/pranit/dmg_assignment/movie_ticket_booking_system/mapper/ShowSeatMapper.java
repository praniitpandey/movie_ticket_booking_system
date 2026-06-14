package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.ShowSeat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ShowSeatMapper {
    ShowSeat selectById(@Param("id") Long id);
    List<ShowSeat> selectByShowId(@Param("showId") Long showId);
    int insert(ShowSeat showSeat);
    int update(ShowSeat showSeat);
}
