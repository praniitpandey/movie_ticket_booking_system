package com.pranit.dmg_assignment.movie_ticket_booking_system.dto;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.DiscountType;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.RefundPolicyType;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class CatalogDtos {

    private CatalogDtos() {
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
            DiscountType discountType,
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
            RefundPolicyType policyType,
            Integer minMinutesBeforeShow,
            Integer maxMinutesBeforeShow,
            BigDecimal refundPercentage,
            BigDecimal flatCancellationFee
    ) {
    }
}
