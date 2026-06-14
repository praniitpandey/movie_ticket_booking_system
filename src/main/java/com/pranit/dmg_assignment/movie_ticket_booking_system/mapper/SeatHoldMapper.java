package com.pranit.dmg_assignment.movie_ticket_booking_system.mapper;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.SeatHold;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SeatHoldMapper {
    SeatHold selectById(@Param("id") Long id);
    List<SeatHold> selectByCustomerId(@Param("customerId") Long customerId);
    List<SeatHold> selectActiveHolds();
    int insert(SeatHold seatHold);
    int insertSeatHoldSeat(@Param("holdId") Long holdId, @Param("showSeatId") Long showSeatId);
    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("updatedAt") LocalDateTime updatedAt);
}
