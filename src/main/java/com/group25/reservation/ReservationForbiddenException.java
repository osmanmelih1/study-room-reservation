package com.group25.reservation;

public class ReservationForbiddenException extends RuntimeException {
    public ReservationForbiddenException(String message) {
        super(message);
    }
}
