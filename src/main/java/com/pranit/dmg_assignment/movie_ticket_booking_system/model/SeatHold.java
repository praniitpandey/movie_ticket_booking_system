package com.pranit.dmg_assignment.movie_ticket_booking_system.model;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.HoldStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatHold {

    private Long id;
    private Long customerId;
    private Long showId;
    private List<Long> showSeatIds;
    private HoldStatus status;
    private BigDecimal quotedAmount;
    private String discountCode;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
