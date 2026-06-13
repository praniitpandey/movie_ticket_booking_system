package com.pranit.dmg_assignment.movie_ticket_booking_system.model;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.ShowStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Show {

    private Long id;
    private Long movieId;
    private Long screenId;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private ShowStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
