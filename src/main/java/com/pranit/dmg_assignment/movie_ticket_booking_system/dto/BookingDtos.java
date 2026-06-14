package com.pranit.dmg_assignment.movie_ticket_booking_system.dto;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Booking;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.BookingSeat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.util.List;

public final class BookingDtos {

    private BookingDtos() {
    }

    public record ConfirmBookingRequest(
            Long holdId,
            PaymentMethod paymentMethod,
            BigDecimal payableAmount,
            String paymentReference
    ) {
    }

    public record CancelBookingRequest(String reason) {
    }

    public record BookingResponse(Booking booking, List<BookingSeat> seats) {
    }
}
