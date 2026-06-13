package com.pranit.dmg_assignment.movie_ticket_booking_system.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Screen {

    private Long id;
    private Long theaterId;
    private String name;
    private Integer totalRows;
    private Integer totalColumns;
    private Integer totalSeats;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
