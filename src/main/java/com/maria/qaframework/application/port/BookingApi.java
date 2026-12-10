package com.maria.qaframework.application.port;

import com.maria.qaframework.domain.Booking;
import com.maria.qaframework.domain.RegisteredBooking;

/** Port: what the framework needs from the bookings API (REST, gRPC or a mock: it does not matter). */
public interface BookingApi {

    /** @throws BookingConflictException if the room is already booked for those dates (HTTP 409). */
    RegisteredBooking create(Booking booking);
}
