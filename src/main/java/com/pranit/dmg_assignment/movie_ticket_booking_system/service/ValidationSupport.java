package com.pranit.dmg_assignment.movie_ticket_booking_system.service;

import com.pranit.dmg_assignment.movie_ticket_booking_system.exception.ApiException;
import org.springframework.http.HttpStatus;

final class ValidationSupport {

    private ValidationSupport() {
    }

    static void require(boolean expression, HttpStatus status, String message) {
        if (!expression) {
            throw new ApiException(status, message);
        }
    }

    static void requireText(String value, String fieldName) {
        require(value != null && !value.isBlank(), HttpStatus.BAD_REQUEST, fieldName + " is required");
    }

    static void requireId(Long value, String fieldName) {
        require(value != null && value > 0, HttpStatus.BAD_REQUEST, fieldName + " must be a positive id");
    }
}
