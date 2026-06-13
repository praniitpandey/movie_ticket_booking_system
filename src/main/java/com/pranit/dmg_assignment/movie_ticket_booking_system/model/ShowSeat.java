package com.pranit.dmg_assignment.movie_ticket_booking_system.model;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowSeat {

    private Long id;
    private Long showId;
    private Long seatId;
    private SeatType seatType;
    private SeatStatus status;
    private BigDecimal price;
    private Long currentHoldId;
    private Long bookingId;
    private LocalDateTime holdExpiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
