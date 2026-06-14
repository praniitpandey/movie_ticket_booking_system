package com.pranit.dmg_assignment.movie_ticket_booking_system.dto;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Show;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.ShowSeat;

import java.util.List;

public final class DiscoveryDtos {

    private DiscoveryDtos() {
    }

    public record ShowDetailsResponse(Show show, String movieTitle, String theaterName, String screenName) {
    }

    public record SeatAvailabilityResponse(Long showId, List<ShowSeat> seats) {
    }
}
