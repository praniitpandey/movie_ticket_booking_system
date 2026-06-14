package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.SeatHoldDtos.CreateSeatHoldRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.SeatHoldDtos.SeatHoldResponse;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.SeatHold;
import com.pranit.dmg_assignment.movie_ticket_booking_system.service.SeatHoldService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1/seat-holds")
public class SeatHoldController {

    private final SeatHoldService seatHoldService;

    private static final Logger log = LoggerFactory.getLogger(SeatHoldController.class);

    public SeatHoldController(SeatHoldService seatHoldService) {
        this.seatHoldService = seatHoldService;
    }

    @PostMapping
    public ResponseEntity<SeatHoldResponse> createSeatHold(
            @RequestHeader("X-User-Id") Long customerId,
            @RequestBody CreateSeatHoldRequest request
    ) {
        log.info("createSeatHold: customerId={} showId={} seats={}", customerId, request.showId(), request.showSeatIds());
        SeatHold hold = seatHoldService.createSeatHold(customerId, request);
        log.info("created SeatHold id={} expiresAt={}", hold.getId(), hold.getExpiresAt());
        return ResponseEntity.created(URI.create("/api/v1/seat-holds/" + hold.getId()))
                .body(new SeatHoldResponse(hold));
    }

    @GetMapping("/{holdId}")
    public ResponseEntity<SeatHoldResponse> getSeatHold(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long holdId
    ) {
        return ResponseEntity.ok(new SeatHoldResponse(seatHoldService.getSeatHold(customerId, holdId)));
    }

    @DeleteMapping("/{holdId}")
    public ResponseEntity<Void> releaseSeatHold(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long holdId
    ) {
        log.info("releaseSeatHold: customerId={} holdId={}", customerId, holdId);
        seatHoldService.releaseSeatHold(customerId, holdId);
        return ResponseEntity.noContent().build();
    }
}
