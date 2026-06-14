package com.pranit.dmg_assignment.movie_ticket_booking_system.dto;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.SeatHold;

import java.util.List;

public final class SeatHoldDtos {

    private SeatHoldDtos() {
    }

    public record CreateSeatHoldRequest(Long showId, List<Long> showSeatIds, String discountCode) {
    }

    public record SeatHoldResponse(SeatHold hold) {
    }
}
