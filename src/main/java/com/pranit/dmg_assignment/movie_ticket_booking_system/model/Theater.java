package com.pranit.dmg_assignment.movie_ticket_booking_system.model;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.TheaterStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Theater {

    private Long id;
    private Long cityId;
    private String name;
    private String address;
    private TheaterStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
