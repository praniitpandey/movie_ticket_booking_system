package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.BookingMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.mapper.PaymentMapper;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Booking;
import com.pranit.dmg_assignment.movie_ticket_booking_system.model.Payment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PaymentService {

    private final BookingMapper bookingMapper;
    private final PaymentMapper paymentMapper;

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    public PaymentService(BookingMapper bookingMapper, PaymentMapper paymentMapper) {
        this.bookingMapper = bookingMapper;
        this.paymentMapper = paymentMapper;
    }

    public Payment getPayment(Long customerId, Long paymentId) {
        log.info("getPayment: customerId={} paymentId={}", customerId, paymentId);
        ValidationSupport.requireId(customerId, "customerId");
        ValidationSupport.requireId(paymentId, "paymentId");
        Payment payment = paymentMapper.selectById(paymentId);
        ValidationSupport.require(payment != null, HttpStatus.NOT_FOUND, "Payment not found");
        ensureBookingOwner(customerId, payment.getBookingId());
        log.debug("payment fetched: id={} bookingId={} status={}", payment.getId(), payment.getBookingId(), payment.getStatus());
        return payment;
    }

    public Payment getPaymentByBooking(Long customerId, Long bookingId) {
        ensureBookingOwner(customerId, bookingId);
        return paymentMapper.selectByBookingId(bookingId).stream()
                .findFirst()
                .orElseThrow(() -> new com.pranit.dmg_assignment.movie_ticket_booking_system.exception.ApiException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    private void ensureBookingOwner(Long customerId, Long bookingId) {
        ValidationSupport.requireId(customerId, "customerId");
        ValidationSupport.requireId(bookingId, "bookingId");
        Booking booking = bookingMapper.selectById(bookingId);
        ValidationSupport.require(booking != null, HttpStatus.NOT_FOUND, "Booking not found");
        ValidationSupport.require(Objects.equals(booking.getCustomerId(), customerId), HttpStatus.FORBIDDEN, "Booking does not belong to customer");
    }
}
