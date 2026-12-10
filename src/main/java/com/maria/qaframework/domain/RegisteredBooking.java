package com.maria.qaframework.domain;

/** A booking already accepted by the platform: it carries the assigned id. */
public record RegisteredBooking(int bookingId, Booking booking) {
}
