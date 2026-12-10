package com.maria.qaframework.domain;

import java.time.LocalDate;

/** Stay range. Business invariant: check-out is after check-in. */
public record BookingDates(LocalDate checkin, LocalDate checkout) {

    public BookingDates {
        if (checkin == null || checkout == null) {
            throw new IllegalArgumentException("checkin and checkout are required");
        }
        if (!checkout.isAfter(checkin)) {
            throw new IllegalArgumentException("checkout (" + checkout + ") must be after checkin (" + checkin + ")");
        }
    }
}
