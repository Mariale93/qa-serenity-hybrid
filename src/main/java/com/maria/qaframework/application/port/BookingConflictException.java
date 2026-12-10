package com.maria.qaframework.application.port;

/** The room already has a booking overlapping those dates. Recoverable: retry with other dates. */
public class BookingConflictException extends RuntimeException {

    public BookingConflictException(String message) {
        super(message);
    }
}
