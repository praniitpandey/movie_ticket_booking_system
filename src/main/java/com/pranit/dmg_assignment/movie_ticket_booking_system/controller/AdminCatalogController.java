package com.pranit.dmg_assignment.movie_ticket_booking_system.controller;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminCatalogController {

    @PostMapping("/cities")
    public ResponseEntity<Map<String, Object>> createCity(@RequestBody CityRequest request) {
        return ApiResponseFactory.created("/api/v1/admin/cities/{cityId}", "city", "create");
    }

    @GetMapping("/cities")
    public ResponseEntity<Map<String, Object>> listCities() {
        return ApiResponseFactory.ok("city", "list");
    }

    @PutMapping("/cities/{cityId}")
    public ResponseEntity<Map<String, Object>> updateCity(
            @PathVariable Long cityId,
            @RequestBody CityRequest request
    ) {
        return ApiResponseFactory.ok("city", "update");
    }

    @DeleteMapping("/cities/{cityId}")
    public ResponseEntity<Void> deactivateCity(@PathVariable Long cityId) {
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/theaters")
    public ResponseEntity<Map<String, Object>> createTheater(@RequestBody TheaterRequest request) {
        return ApiResponseFactory.created("/api/v1/admin/theaters/{theaterId}", "theater", "create");
    }

    @GetMapping("/theaters")
    public ResponseEntity<Map<String, Object>> listTheaters() {
        return ApiResponseFactory.ok("theater", "list");
    }

    @PutMapping("/theaters/{theaterId}")
    public ResponseEntity<Map<String, Object>> updateTheater(
            @PathVariable Long theaterId,
            @RequestBody TheaterRequest request
    ) {
        return ApiResponseFactory.ok("theater", "update");
    }

    @PostMapping("/screens")
    public ResponseEntity<Map<String, Object>> createScreen(@RequestBody ScreenRequest request) {
        return ApiResponseFactory.created("/api/v1/admin/screens/{screenId}", "screen", "create");
    }

    @PostMapping("/screens/{screenId}/seats")
    public ResponseEntity<Map<String, Object>> createSeat(
            @PathVariable Long screenId,
            @RequestBody SeatRequest request
    ) {
        return ApiResponseFactory.created("/api/v1/admin/screens/{screenId}/seats/{seatId}", "seat", "create");
    }

    @PostMapping("/movies")
    public ResponseEntity<Map<String, Object>> createMovie(@RequestBody MovieRequest request) {
        return ApiResponseFactory.created("/api/v1/admin/movies/{movieId}", "movie", "create");
    }

    @PutMapping("/movies/{movieId}")
    public ResponseEntity<Map<String, Object>> updateMovie(
            @PathVariable Long movieId,
            @RequestBody MovieRequest request
    ) {
        return ApiResponseFactory.ok("movie", "update");
    }

    @PostMapping("/shows")
    public ResponseEntity<Map<String, Object>> createShow(@RequestBody ShowRequest request) {
        return ApiResponseFactory.created("/api/v1/admin/shows/{showId}", "show", "create");
    }

    @PutMapping("/shows/{showId}")
    public ResponseEntity<Map<String, Object>> updateShow(
            @PathVariable Long showId,
            @RequestBody ShowRequest request
    ) {
        return ApiResponseFactory.ok("show", "update");
    }

    @DeleteMapping("/shows/{showId}")
    public ResponseEntity<Void> cancelShow(@PathVariable Long showId) {
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/pricing-tiers")
    public ResponseEntity<Map<String, Object>> createPricingTier(@RequestBody PricingTierRequest request) {
        return ApiResponseFactory.created("/api/v1/admin/pricing-tiers/{pricingTierId}", "pricing-tier", "create");
    }

    @PostMapping("/discount-codes")
    public ResponseEntity<Map<String, Object>> createDiscountCode(@RequestBody DiscountCodeRequest request) {
        return ApiResponseFactory.created("/api/v1/admin/discount-codes/{discountCodeId}", "discount-code", "create");
    }

    @PostMapping("/refund-policies")
    public ResponseEntity<Map<String, Object>> createRefundPolicy(@RequestBody RefundPolicyRequest request) {
        return ApiResponseFactory.created("/api/v1/admin/refund-policies/{refundPolicyId}", "refund-policy", "create");
    }

    public record CityRequest(String name, String state, String country) {
    }

    public record TheaterRequest(Long cityId, String name, String address) {
    }

    public record ScreenRequest(Long theaterId, String name, Integer totalRows, Integer totalColumns) {
    }

    public record SeatRequest(String rowLabel, Integer seatNumber, SeatType seatType) {
    }

    public record MovieRequest(
            String title,
            String description,
            String language,
            String genre,
            Integer durationMinutes,
            String certification,
            LocalDate releaseDate
    ) {
    }

    public record ShowRequest(Long movieId, Long screenId, LocalDateTime startsAt, LocalDateTime endsAt) {
    }

    public record PricingTierRequest(
            Long theaterId,
            Long screenId,
            SeatType seatType,
            BigDecimal basePrice,
            BigDecimal multiplier,
            LocalDateTime validFrom,
            LocalDateTime validUntil
    ) {
    }

    public record DiscountCodeRequest(
            String code,
            String description,
            String discountType,
            BigDecimal discountValue,
            BigDecimal maxDiscountAmount,
            BigDecimal minimumBookingAmount,
            Integer usageLimit,
            LocalDateTime validFrom,
            LocalDateTime validUntil
    ) {
    }

    public record RefundPolicyRequest(
            String name,
            String policyType,
            Integer minMinutesBeforeShow,
            Integer maxMinutesBeforeShow,
            BigDecimal refundPercentage,
            BigDecimal flatCancellationFee
    ) {
    }
}
