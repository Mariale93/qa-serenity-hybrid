package com.maria.qaframework.domain;

/** A booking as the business understands it. It knows nothing about JSON, HTTP or the browser. */
public record Booking(
        int roomId,
        String firstname,
        String lastname,
        String email,
        String phone,
        boolean depositPaid,
        BookingDates dates) {

    public String guestFullName() {
        return firstname + " " + lastname;
    }
}
