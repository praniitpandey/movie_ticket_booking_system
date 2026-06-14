package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.BookingDtos.BookingResponse;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.BookingDtos.CancelBookingRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.BookingDtos.ConfirmBookingRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService bookingService;

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> confirmBooking(
            @RequestHeader("X-User-Id") Long customerId,
            @RequestBody ConfirmBookingRequest request
    ) {
        log.info("confirmBooking request: customerId={} holdId={}", customerId, request.holdId());
        BookingResponse response = bookingService.confirmBooking(customerId, request);
        log.info("booking created: id={} reference={}", response.booking().getId(), response.booking().getBookingReference());
        return ResponseEntity.created(URI.create("/api/v1/bookings/" + response.booking().getId())).body(response);
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> listCustomerBookings(@RequestHeader("X-User-Id") Long customerId) {
        log.info("listCustomerBookings: customerId={}", customerId);
        return ResponseEntity.ok(bookingService.listCustomerBookings(customerId));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBooking(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long bookingId
    ) {
        log.info("getBooking: customerId={} bookingId={}", customerId, bookingId);
        return ResponseEntity.ok(bookingService.getBooking(customerId, bookingId));
    }

    @PostMapping("/{bookingId}/cancellations")
    public ResponseEntity<BookingResponse> cancelBooking(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long bookingId,
            @RequestBody CancelBookingRequest request
    ) {
        log.info("cancelBooking request: customerId={} bookingId={}", customerId, bookingId);
        return ResponseEntity.accepted().body(bookingService.cancelBooking(customerId, bookingId, request));
    }
}
