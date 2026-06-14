package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.SeatHoldDtos.CreateSeatHoldRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.DiscountCodeMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.SeatHoldMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowSeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.DiscountCode;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.SeatHold;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Show;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.ShowSeat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.DiscountType;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.HoldStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.ShowStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class SeatHoldService {

    private static final Logger log = LoggerFactory.getLogger(SeatHoldService.class);

    private static final int HOLD_MINUTES = 10;

    private final SeatHoldMapper seatHoldMapper;
    private final ShowMapper showMapper;
    private final ShowSeatMapper showSeatMapper;
    private final DiscountCodeMapper discountCodeMapper;

    public SeatHoldService(
            SeatHoldMapper seatHoldMapper,
            ShowMapper showMapper,
            ShowSeatMapper showSeatMapper,
            DiscountCodeMapper discountCodeMapper) {
        this.seatHoldMapper = seatHoldMapper;
        this.showMapper = showMapper;
        this.showSeatMapper = showSeatMapper;
        this.discountCodeMapper = discountCodeMapper;
    }

    @Transactional
    public synchronized SeatHold createSeatHold(Long customerId, CreateSeatHoldRequest request) {
        log.info("createSeatHold: customerId={} showId={} seatIds={}", customerId, request.showId(), request.showSeatIds());
        ValidationSupport.requireId(customerId, "customerId");
        ValidationSupport.requireId(request.showId(), "showId");
        ValidationSupport.require(request.showSeatIds() != null && !request.showSeatIds().isEmpty(), HttpStatus.BAD_REQUEST, "showSeatIds are required");
        expireHolds();

        Show show = showMapper.selectById(request.showId());
        ValidationSupport.require(show != null, HttpStatus.NOT_FOUND, "Show not found");
        ValidationSupport.require(show.getStatus() == ShowStatus.SCHEDULED, HttpStatus.CONFLICT, "Show is not open for booking");
        ValidationSupport.require(show.getStartsAt().isAfter(LocalDateTime.now()), HttpStatus.CONFLICT, "Cannot hold seats for a started show");

        List<ShowSeat> seats = request.showSeatIds().stream()
                .distinct()
                .map(showSeatMapper::selectById)
                .peek(seat -> ValidationSupport.require(seat != null, HttpStatus.NOT_FOUND, "Show seat not found: " + seat))
                .peek(seat -> ValidationSupport.require(Objects.equals(seat.getShowId(), request.showId()), HttpStatus.BAD_REQUEST, "Seat does not belong to show: " + seat.getId()))
                .peek(seat -> ValidationSupport.require(seat.getStatus() == SeatStatus.AVAILABLE, HttpStatus.CONFLICT, "Seat is not available: " + seat.getId()))
                .toList();

        BigDecimal subtotal = seats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = discountAmount(request.discountCode(), subtotal);
        LocalDateTime now = LocalDateTime.now();
        SeatHold hold = SeatHold.builder()
                .customerId(customerId)
                .showId(request.showId())
                .showSeatIds(seats.stream().map(ShowSeat::getId).toList())
                .status(HoldStatus.ACTIVE)
                .quotedAmount(subtotal.subtract(discount))
                .discountCode(normalizedCode(request.discountCode()))
                .expiresAt(now.plusMinutes(HOLD_MINUTES))
                .createdAt(now)
                .updatedAt(now)
                .build();
        seatHoldMapper.insert(hold);
        log.info("seatHold inserted id={} expiresAt={}", hold.getId(), hold.getExpiresAt());
        seats.forEach(seat -> {
            seat.setStatus(SeatStatus.HELD);
            seat.setCurrentHoldId(hold.getId());
            seat.setHoldExpiresAt(hold.getExpiresAt());
            seat.setUpdatedAt(now);
            showSeatMapper.update(seat);
            seatHoldMapper.insertSeatHoldSeat(hold.getId(), seat.getId());
        });
        return hold;
    }

    public SeatHold getSeatHold(Long customerId, Long holdId) {
        log.debug("getSeatHold: customerId={} holdId={}", customerId, holdId);
        expireHolds();
        SeatHold hold = hold(customerId, holdId);
        if (hold.getStatus() == HoldStatus.ACTIVE && hold.getExpiresAt().isBefore(LocalDateTime.now())) {
            hold.setStatus(HoldStatus.EXPIRED);
        }
        return hold;
    }

    @Transactional
    public synchronized void releaseSeatHold(Long customerId, Long holdId) {
        log.info("releaseSeatHold: customerId={} holdId={}", customerId, holdId);
        SeatHold hold = hold(customerId, holdId);
        ValidationSupport.require(hold.getStatus() == HoldStatus.ACTIVE, HttpStatus.CONFLICT, "Only active holds can be released");
        release(hold, HoldStatus.RELEASED);
    }

    @Transactional
    public synchronized void expireHolds() {
        log.debug("expireHolds: checking for expired holds");
        LocalDateTime now = LocalDateTime.now();
        seatHoldMapper.selectActiveHolds().stream()
                .filter(hold -> hold.getExpiresAt().isBefore(now))
                .sorted(Comparator.comparing(SeatHold::getExpiresAt))
                .forEach(hold -> release(hold, HoldStatus.EXPIRED));
    }

    SeatHold activeHoldForBooking(Long customerId, Long holdId) {
        expireHolds();
        SeatHold hold = hold(customerId, holdId);
        ValidationSupport.require(hold.getStatus() == HoldStatus.ACTIVE, HttpStatus.CONFLICT, "Seat hold is not active");
        ValidationSupport.require(hold.getExpiresAt().isAfter(LocalDateTime.now()), HttpStatus.CONFLICT, "Seat hold has expired");
        return hold;
    }

    private SeatHold hold(Long customerId, Long holdId) {
        ValidationSupport.requireId(customerId, "customerId");
        ValidationSupport.requireId(holdId, "holdId");
        SeatHold hold = seatHoldMapper.selectById(holdId);
        ValidationSupport.require(hold != null, HttpStatus.NOT_FOUND, "Seat hold not found");
        ValidationSupport.require(Objects.equals(hold.getCustomerId(), customerId), HttpStatus.FORBIDDEN, "Seat hold does not belong to customer");
        return hold;
    }

    private void release(SeatHold hold, HoldStatus status) {
        LocalDateTime now = LocalDateTime.now();
        hold.setStatus(status);
        hold.setUpdatedAt(now);
        seatHoldMapper.updateStatus(hold.getId(), hold.getStatus().name(), hold.getUpdatedAt());
        hold.getShowSeatIds().forEach(showSeatId -> {
            ShowSeat seat = showSeatMapper.selectById(showSeatId);
            if (seat != null && Objects.equals(seat.getCurrentHoldId(), hold.getId()) && seat.getStatus() == SeatStatus.HELD) {
                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setCurrentHoldId(null);
                seat.setHoldExpiresAt(null);
                seat.setUpdatedAt(now);
                showSeatMapper.update(seat);
            }
        });
    }

    private BigDecimal discountAmount(String code, BigDecimal subtotal) {
        String normalizedCode = normalizedCode(code);
        if (normalizedCode == null) {
            return BigDecimal.ZERO;
        }
        DiscountCode discountCode = discountCodeMapper.selectByCode(normalizedCode);
        ValidationSupport.require(discountCode != null, HttpStatus.BAD_REQUEST, "Invalid discount code");

        LocalDateTime now = LocalDateTime.now();
        ValidationSupport.require(Boolean.TRUE.equals(discountCode.getActive()), HttpStatus.BAD_REQUEST, "Discount code is inactive");
        ValidationSupport.require(discountCode.getValidFrom() == null || !discountCode.getValidFrom().isAfter(now), HttpStatus.BAD_REQUEST, "Discount code is not yet valid");
        ValidationSupport.require(discountCode.getValidUntil() == null || !discountCode.getValidUntil().isBefore(now), HttpStatus.BAD_REQUEST, "Discount code has expired");
        ValidationSupport.require(discountCode.getMinimumBookingAmount() == null || subtotal.compareTo(discountCode.getMinimumBookingAmount()) >= 0, HttpStatus.BAD_REQUEST, "Minimum booking amount not met");
        ValidationSupport.require(discountCode.getUsageLimit() == null || discountCode.getUsedCount() < discountCode.getUsageLimit(), HttpStatus.BAD_REQUEST, "Discount code usage limit reached");

        BigDecimal amount = discountCode.getDiscountType() == DiscountType.PERCENTAGE
                ? subtotal.multiply(discountCode.getDiscountValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : discountCode.getDiscountValue();
        if (discountCode.getMaxDiscountAmount() != null) {
            amount = amount.min(discountCode.getMaxDiscountAmount());
        }
        return amount.min(subtotal);
    }

    private String normalizedCode(String code) {
        return code == null || code.isBlank() ? null : code.trim().toUpperCase();
    }
}
