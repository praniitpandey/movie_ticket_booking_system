package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.BookingDtos.BookingResponse;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.BookingDtos.CancelBookingRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.BookingDtos.ConfirmBookingRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.BookingMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.BookingSeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.DiscountCodeMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.PaymentMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.RefundPolicyMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.SeatHoldMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.SeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowSeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Booking;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.BookingSeat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.DiscountCode;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Payment;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.RefundPolicy;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Seat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.SeatHold;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Show;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.ShowSeat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.BookingStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.HoldStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.NotificationType;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.PaymentStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.RefundPolicyType;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingMapper bookingMapper;
    private final BookingSeatMapper bookingSeatMapper;
    private final PaymentMapper paymentMapper;
    private final SeatHoldMapper seatHoldMapper;
    private final ShowSeatMapper showSeatMapper;
    private final ShowMapper showMapper;
    private final SeatMapper seatMapper;
    private final DiscountCodeMapper discountCodeMapper;
    private final RefundPolicyMapper refundPolicyMapper;
    private final SeatHoldService seatHoldService;
    private final NotificationService notificationService;

    public BookingService(
            BookingMapper bookingMapper,
            BookingSeatMapper bookingSeatMapper,
            PaymentMapper paymentMapper,
            SeatHoldMapper seatHoldMapper,
            ShowSeatMapper showSeatMapper,
            ShowMapper showMapper,
            SeatMapper seatMapper,
            DiscountCodeMapper discountCodeMapper,
            RefundPolicyMapper refundPolicyMapper,
            SeatHoldService seatHoldService,
            NotificationService notificationService) {
        this.bookingMapper = bookingMapper;
        this.bookingSeatMapper = bookingSeatMapper;
        this.paymentMapper = paymentMapper;
        this.seatHoldMapper = seatHoldMapper;
        this.showSeatMapper = showSeatMapper;
        this.showMapper = showMapper;
        this.seatMapper = seatMapper;
        this.discountCodeMapper = discountCodeMapper;
        this.refundPolicyMapper = refundPolicyMapper;
        this.seatHoldService = seatHoldService;
        this.notificationService = notificationService;
    }

    @Transactional
    public synchronized BookingResponse confirmBooking(Long customerId, ConfirmBookingRequest request) {
        log.info("confirmBooking: customerId={} holdId={}", customerId, request.holdId());
        ValidationSupport.require(request.paymentMethod() != null, HttpStatus.BAD_REQUEST, "paymentMethod is required");
        SeatHold hold = seatHoldService.activeHoldForBooking(customerId, request.holdId());
        BigDecimal payableAmount = hold.getQuotedAmount();
        if (request.payableAmount() != null) {
            ValidationSupport.require(request.payableAmount().compareTo(payableAmount) == 0, HttpStatus.CONFLICT, "Payable amount does not match current quote");
        }

        List<ShowSeat> seats = hold.getShowSeatIds().stream()
                .map(showSeatMapper::selectById)
                .peek(seat -> ValidationSupport.require(seat != null, HttpStatus.NOT_FOUND, "Held seat not found"))
                .peek(seat -> ValidationSupport.require(seat.getStatus() == SeatStatus.HELD && Objects.equals(seat.getCurrentHoldId(), hold.getId()), HttpStatus.CONFLICT, "Held seat is no longer reserved"))
                .toList();

        BigDecimal subtotal = seats.stream()
                .map(ShowSeat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = subtotal.subtract(payableAmount);
        LocalDateTime now = LocalDateTime.now();
        Booking booking = Booking.builder()
                .bookingReference("BK-" + System.currentTimeMillis() + "-" + hold.getId())
                .customerId(customerId)
                .showId(hold.getShowId())
                .holdId(hold.getId())
                .status(BookingStatus.CONFIRMED)
                .showSeatIds(hold.getShowSeatIds())
                .subtotalAmount(subtotal)
                .discountAmount(discount)
                .totalAmount(payableAmount)
                .refundAmount(BigDecimal.ZERO)
                .discountCode(hold.getDiscountCode())
                .bookedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();
        bookingMapper.insert(booking);

        List<BookingSeat> bookingSeats = seats.stream()
                .map(showSeat -> {
                    Seat seat = seatMapper.selectById(showSeat.getSeatId());
                    ValidationSupport.require(seat != null, HttpStatus.NOT_FOUND, "Seat data not found for held show seat");
                    BookingSeat bookingSeat = BookingSeat.builder()
                            .bookingId(booking.getId())
                            .showSeatId(showSeat.getId())
                            .rowLabel(seat.getRowLabel())
                            .seatNumber(seat.getSeatNumber())
                            .seatType(showSeat.getSeatType())
                            .price(showSeat.getPrice())
                            .createdAt(now)
                            .build();
                    bookingSeatMapper.insert(bookingSeat);
                    return bookingSeat;
                })
                .toList();

        Payment payment = Payment.builder()
                .bookingId(booking.getId())
                .amount(payableAmount)
                .refundedAmount(BigDecimal.ZERO)
                .paymentMethod(request.paymentMethod())
                .status(PaymentStatus.SUCCESS)
                .providerReference(request.paymentReference())
                .paidAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();
        paymentMapper.insert(payment);

        seats.forEach(seat -> {
            seat.setStatus(SeatStatus.BOOKED);
            seat.setBookingId(booking.getId());
            seat.setCurrentHoldId(null);
            seat.setHoldExpiresAt(null);
            seat.setUpdatedAt(now);
            showSeatMapper.update(seat);
        });
        seatHoldMapper.updateStatus(hold.getId(), HoldStatus.CONFIRMED.name(), now);
        if (hold.getDiscountCode() != null) {
            DiscountCode discountCode = discountCodeMapper.selectByCode(hold.getDiscountCode());
            if (discountCode != null) {
                discountCode.setUsedCount(discountCode.getUsedCount() + 1);
                discountCodeMapper.updateUsage(discountCode);
            }
        }

        notificationService.queue(customerId, booking.getId(), NotificationType.BOOKING_CONFIRMATION, "Booking confirmed", "Your booking is confirmed.");
        log.info("booking confirmed: id={} customerId={} total={}", booking.getId(), customerId, booking.getTotalAmount());
        return new BookingResponse(booking, bookingSeats);
    }

    public List<BookingResponse> listCustomerBookings(Long customerId) {
        ValidationSupport.requireId(customerId, "customerId");
        return bookingMapper.selectByCustomerId(customerId).stream()
                .map(this::toResponse)
                .toList();
    }

    public BookingResponse getBooking(Long customerId, Long bookingId) {
        Booking booking = booking(customerId, bookingId);
        return toResponse(booking);
    }

    @Transactional
    public synchronized BookingResponse cancelBooking(Long customerId, Long bookingId, CancelBookingRequest request) {
        log.info("cancelBooking: customerId={} bookingId={}", customerId, bookingId);
        Booking booking = booking(customerId, bookingId);
        ValidationSupport.require(booking.getStatus() == BookingStatus.CONFIRMED, HttpStatus.CONFLICT, "Only confirmed bookings can be cancelled");
        Show show = showMapper.selectById(booking.getShowId());
        ValidationSupport.require(show != null, HttpStatus.NOT_FOUND, "Show not found");
        ValidationSupport.require(show.getStartsAt().isAfter(LocalDateTime.now()), HttpStatus.CONFLICT, "Cannot cancel after show start");

        BigDecimal refund = refundAmount(booking, show);
        LocalDateTime now = LocalDateTime.now();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setRefundAmount(refund);
        booking.setCancelledAt(now);
        booking.setUpdatedAt(now);
        bookingMapper.updateStatus(booking);

        bookingSeatMapper.selectByBookingId(booking.getId()).forEach(bookingSeat -> {
            ShowSeat showSeat = showSeatMapper.selectById(bookingSeat.getShowSeatId());
            if (showSeat != null && Objects.equals(showSeat.getBookingId(), booking.getId())) {
                showSeat.setStatus(SeatStatus.AVAILABLE);
                showSeat.setBookingId(null);
                showSeat.setUpdatedAt(now);
                showSeatMapper.update(showSeat);
            }
        });

        paymentMapper.selectByBookingId(booking.getId()).forEach(payment -> {
            payment.setStatus(refund.signum() > 0 ? PaymentStatus.REFUNDED : PaymentStatus.SUCCESS);
            payment.setRefundedAmount(refund);
            payment.setRefundedAt(refund.signum() > 0 ? now : null);
            payment.setUpdatedAt(now);
            paymentMapper.updateStatus(payment);
        });

        notificationService.queue(customerId, booking.getId(), NotificationType.BOOKING_CANCELLATION, "Booking cancelled", "Your booking cancellation has been processed.");
        if (refund.signum() > 0) {
            notificationService.queue(customerId, booking.getId(), NotificationType.REFUND_PROCESSED, "Refund processed", "Refund amount: " + refund);
        }
        log.info("booking cancelled: id={} refund={}", booking.getId(), refund);
        return toResponse(booking);
    }

    private Booking booking(Long customerId, Long bookingId) {
        ValidationSupport.requireId(customerId, "customerId");
        ValidationSupport.requireId(bookingId, "bookingId");
        Booking booking = bookingMapper.selectById(bookingId);
        ValidationSupport.require(booking != null, HttpStatus.NOT_FOUND, "Booking not found");
        ValidationSupport.require(Objects.equals(booking.getCustomerId(), customerId), HttpStatus.FORBIDDEN, "Booking does not belong to customer");
        return booking;
    }

    private BookingResponse toResponse(Booking booking) {
        List<BookingSeat> seats = bookingSeatMapper.selectByBookingId(booking.getId());
        return new BookingResponse(booking, seats);
    }

    private BigDecimal refundAmount(Booking booking, Show show) {
        long minutesBeforeShow = Duration.between(LocalDateTime.now(), show.getStartsAt()).toMinutes();
        List<RefundPolicy> policies = refundPolicyMapper.selectActive().stream()
                .filter(candidate -> candidate.getMinMinutesBeforeShow() == null || minutesBeforeShow >= candidate.getMinMinutesBeforeShow())
                .filter(candidate -> candidate.getMaxMinutesBeforeShow() == null || minutesBeforeShow <= candidate.getMaxMinutesBeforeShow())
                .toList();
        RefundPolicy policy = policies.isEmpty() ? null : policies.get(0);

        if (policy == null) {
            return minutesBeforeShow >= 120
                    ? booking.getTotalAmount()
                    : booking.getTotalAmount().multiply(BigDecimal.valueOf(50)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        if (policy.getPolicyType() == RefundPolicyType.NONE) {
            return BigDecimal.ZERO;
        }
        if (policy.getPolicyType() == RefundPolicyType.FULL) {
            return booking.getTotalAmount();
        }
        BigDecimal percentage = policy.getRefundPercentage() == null ? BigDecimal.ZERO : policy.getRefundPercentage();
        BigDecimal refund = booking.getTotalAmount().multiply(percentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        if (policy.getFlatCancellationFee() != null) {
            refund = refund.subtract(policy.getFlatCancellationFee());
        }
        return refund.max(BigDecimal.ZERO);
    }
}
