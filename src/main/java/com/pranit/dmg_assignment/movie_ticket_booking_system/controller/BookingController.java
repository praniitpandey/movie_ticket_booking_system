package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.PaymentMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    @PostMapping
    public ResponseEntity<Map<String, Object>> confirmBooking(
            @RequestHeader("X-User-Id") Long customerId,
            @RequestBody ConfirmBookingRequest request
    ) {
        return ApiResponseFactory.created("/api/v1/bookings/{bookingId}", "booking", "confirm");
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listCustomerBookings(@RequestHeader("X-User-Id") Long customerId) {
        return ApiResponseFactory.ok("booking", "list-by-customer");
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<Map<String, Object>> getBooking(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long bookingId
    ) {
        return ApiResponseFactory.ok("booking", "get");
    }

    @PostMapping("/{bookingId}/cancellations")
    public ResponseEntity<Map<String, Object>> cancelBooking(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long bookingId,
            @RequestBody CancelBookingRequest request
    ) {
        return ApiResponseFactory.accepted("booking", "cancel");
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
}
