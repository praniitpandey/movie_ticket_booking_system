package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    @GetMapping("/{paymentId}")
    public ResponseEntity<Map<String, Object>> getPayment(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long paymentId
    ) {
        return ApiResponseFactory.ok("payment", "get");
    }

    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<Map<String, Object>> getPaymentByBooking(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long bookingId
    ) {
        return ApiResponseFactory.ok("payment", "get-by-booking");
    }
}
