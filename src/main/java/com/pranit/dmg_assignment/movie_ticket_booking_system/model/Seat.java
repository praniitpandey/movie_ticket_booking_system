package com.pranit.dmg_assignment.movie_ticket_booking_system.model;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    private Long id;
    private Long screenId;
    private String rowLabel;
    private Integer seatNumber;
    private SeatType seatType;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
