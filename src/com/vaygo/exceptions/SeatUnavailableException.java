package com.vaygo.exceptions;

public class SeatUnavailableException extends BookingException {
    public SeatUnavailableException(String message) {
        super(message);
    }
}
