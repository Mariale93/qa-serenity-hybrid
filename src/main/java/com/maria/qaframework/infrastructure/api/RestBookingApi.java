package com.maria.qaframework.infrastructure.api;

import com.maria.qaframework.application.port.BookingApi;
import com.maria.qaframework.application.port.BookingConflictException;
import com.maria.qaframework.domain.Booking;
import com.maria.qaframework.domain.RegisteredBooking;
import com.maria.qaframework.infrastructure.api.dto.BookingRequestDto;
import com.maria.qaframework.infrastructure.api.dto.BookingResponseDto;
import io.restassured.response.Response;

public class RestBookingApi implements BookingApi {

    private final HttpClient http;

    public RestBookingApi(HttpClient http) {
        this.http = http;
    }

    @Override
    public RegisteredBooking create(Booking booking) {
        Response response = http.post(ApiEndpoints.BOOKING, toDto(booking));

        if (response.statusCode() == 409) {
            throw new BookingConflictException("Room " + booking.roomId() + " is already booked for "
                    + booking.dates() + ". Body: " + response.asString());
        }
        if (response.statusCode() != 200 && response.statusCode() != 201) {
            throw new IllegalStateException("POST " + ApiEndpoints.BOOKING + " answered " + response.statusCode()
                    + " (201 expected). Sent: " + booking + " | Body: " + response.asString());
        }
        Integer id = http.parse(response, BookingResponseDto.class).bookingid;
        if (id == null) {
            throw new IllegalStateException("The response did not contain 'bookingid'. Body: " + response.asString());
        }
        return new RegisteredBooking(id, booking);
    }

    private static BookingRequestDto toDto(Booking booking) {
        BookingRequestDto dto = new BookingRequestDto();
        dto.roomid = booking.roomId();
        dto.firstname = booking.firstname();
        dto.lastname = booking.lastname();
        dto.email = booking.email();
        dto.phone = booking.phone();
        dto.depositpaid = booking.depositPaid();
        dto.bookingdates = new BookingRequestDto.Dates();
        dto.bookingdates.checkin = booking.dates().checkin().toString();
        dto.bookingdates.checkout = booking.dates().checkout().toString();
        return dto;
    }
}
