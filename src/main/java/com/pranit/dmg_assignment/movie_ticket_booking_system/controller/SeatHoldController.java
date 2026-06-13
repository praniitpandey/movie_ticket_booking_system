package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/seat-holds")
public class SeatHoldController {

    @PostMapping
    public ResponseEntity<Map<String, Object>> createSeatHold(
            @RequestHeader("X-User-Id") Long customerId,
            @RequestBody CreateSeatHoldRequest request
    ) {
        return ApiResponseFactory.created("/api/v1/seat-holds/{holdId}", "seat-hold", "create");
    }

    @GetMapping("/{holdId}")
    public ResponseEntity<Map<String, Object>> getSeatHold(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long holdId
    ) {
        return ApiResponseFactory.ok("seat-hold", "get");
    }

    @DeleteMapping("/{holdId}")
    public ResponseEntity<Void> releaseSeatHold(
            @RequestHeader("X-User-Id") Long customerId,
            @PathVariable Long holdId
    ) {
        return ResponseEntity.noContent().build();
    }

    public record CreateSeatHoldRequest(Long showId, List<Long> showSeatIds, String discountCode) {
    }
}
