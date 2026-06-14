package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.exception.ApiException;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.BookingMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.PaymentMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Booking;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Payment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private BookingMapper bookingMapper;

    @Mock
    private PaymentMapper paymentMapper;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void shouldReturnPaymentWhenBookingBelongsToCustomer() {
        Payment payment = Payment.builder()
                .id(1L)
                .bookingId(11L)
                .amount(BigDecimal.valueOf(120))
                .paidAt(LocalDateTime.now())
                .build();
        Booking booking = Booking.builder()
                .id(11L)
                .customerId(99L)
                .build();

        when(paymentMapper.selectById(1L)).thenReturn(payment);
        when(bookingMapper.selectById(11L)).thenReturn(booking);

        Payment result = paymentService.getPayment(99L, 1L);

        assertThat(result).isSameAs(payment);
        assertThat(result.getBookingId()).isEqualTo(11L);
        assertThat(result.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(120));
    }

    @Test
    void shouldRejectPaymentWhenBookingDoesNotBelongToCustomer() {
        Payment payment = Payment.builder()
                .id(1L)
                .bookingId(11L)
                .build();
        Booking booking = Booking.builder()
                .id(11L)
                .customerId(55L)
                .build();

        when(paymentMapper.selectById(1L)).thenReturn(payment);
        when(bookingMapper.selectById(11L)).thenReturn(booking);

        assertThatThrownBy(() -> paymentService.getPayment(99L, 1L))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("status", org.springframework.http.HttpStatus.FORBIDDEN)
                .hasMessageContaining("Booking does not belong to customer");
    }

    @Test
    void shouldThrowWhenNoPaymentFoundForBooking() {
        Booking booking = Booking.builder()
                .id(11L)
                .customerId(99L)
                .build();

        when(bookingMapper.selectById(11L)).thenReturn(booking);
        when(paymentMapper.selectByBookingId(11L)).thenReturn(java.util.Collections.emptyList());

        assertThatThrownBy(() -> paymentService.getPaymentByBooking(99L, 11L))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("status", org.springframework.http.HttpStatus.NOT_FOUND)
                .hasMessageContaining("Payment not found");
    }
}
