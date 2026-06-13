package com.pranit.dmg_assignment.movie_ticket_booking_system.model;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.BookingStatus;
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
public class Booking {

    private Long id;
    private String bookingReference;
    private Long customerId;
    private Long showId;
    private Long holdId;
    private BookingStatus status;
    private List<Long> showSeatIds;
    private BigDecimal subtotalAmount;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private BigDecimal refundAmount;
    private String discountCode;
    private LocalDateTime bookedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
