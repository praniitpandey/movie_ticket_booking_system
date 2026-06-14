package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Payment;
import com.pranit.dmg_assignment.movie_ticket_booking_system.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PaymentController.class);

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPayment(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long paymentId
    ) {
        log.info("getPayment: customerId={} paymentId={}", customerId, paymentId);
        return ResponseEntity.ok(paymentService.getPayment(customerId, paymentId));
    }

    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<Payment> getPaymentByBooking(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long bookingId
    ) {
        log.info("getPaymentByBooking: customerId={} bookingId={}", customerId, bookingId);
        return ResponseEntity.ok(paymentService.getPaymentByBooking(customerId, bookingId));
    }
}
