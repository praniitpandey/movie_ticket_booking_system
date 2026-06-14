package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.BookingDtos.CancelBookingRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.BookingDtos.ConfirmBookingRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.dto.SeatHoldDtos.CreateSeatHoldRequest;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.BookingMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.PaymentMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.SeatHoldMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.ShowSeatMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Booking;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Payment;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.SeatHold;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.ShowSeat;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.BookingStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.PaymentMethod;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.PaymentStatus;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.SeatStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BookingFlowIntegrationTest {

    @Autowired
    private SeatHoldService seatHoldService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ShowSeatMapper showSeatMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private SeatHoldMapper seatHoldMapper;

    @Test
    @Transactional
    void shouldCreateHoldConfirmBookingAndCancelWithRefund() {
        CreateSeatHoldRequest holdRequest = new CreateSeatHoldRequest(1L, List.of(1L, 2L), "NEWYEAR10");
        SeatHold hold = seatHoldService.createSeatHold(2L, holdRequest);

        assertThat(hold).isNotNull();
        assertThat(hold.getStatus()).isEqualTo(com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.HoldStatus.ACTIVE);
        assertThat(hold.getShowSeatIds()).containsExactly(1L, 2L);
        assertThat(hold.getQuotedAmount()).isGreaterThan(BigDecimal.ZERO);

        ShowSeat firstSeat = showSeatMapper.selectById(1L);
        ShowSeat secondSeat = showSeatMapper.selectById(2L);
        assertThat(firstSeat.getStatus()).isEqualTo(SeatStatus.HELD);
        assertThat(secondSeat.getStatus()).isEqualTo(SeatStatus.HELD);
        assertThat(firstSeat.getCurrentHoldId()).isEqualTo(hold.getId());

        ConfirmBookingRequest confirmRequest = new ConfirmBookingRequest(
                hold.getId(),
                PaymentMethod.CARD,
                hold.getQuotedAmount(),
                "TEST-PAYMENT-REF" 
        );
        var response = bookingService.confirmBooking(2L, confirmRequest);

        assertThat(response).isNotNull();

        Booking booking = response.booking();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(response.seats()).hasSize(2);
        assertThat(booking.getTotalAmount()).isEqualTo(hold.getQuotedAmount());

        List<Payment> payments = paymentMapper.selectByBookingId(booking.getId());
        assertThat(payments).hasSize(1);
        assertThat(payments.get(0).getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payments.get(0).getAmount()).isEqualTo(hold.getQuotedAmount());

        firstSeat = showSeatMapper.selectById(1L);
        secondSeat = showSeatMapper.selectById(2L);
        assertThat(firstSeat.getStatus()).isEqualTo(SeatStatus.BOOKED);
        assertThat(secondSeat.getStatus()).isEqualTo(SeatStatus.BOOKED);

        var canceled = bookingService.cancelBooking(2L, booking.getId(), new CancelBookingRequest("Change of plans"));
        assertThat(canceled.booking().getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(canceled.booking().getRefundAmount()).isEqualTo(booking.getTotalAmount());

        firstSeat = showSeatMapper.selectById(1L);
        secondSeat = showSeatMapper.selectById(2L);
        assertThat(firstSeat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(secondSeat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);

        payments = paymentMapper.selectByBookingId(booking.getId());
        assertThat(payments).hasSize(1);
        assertThat(payments.get(0).getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(payments.get(0).getRefundedAmount()).isEqualTo(booking.getTotalAmount());
    }
}
