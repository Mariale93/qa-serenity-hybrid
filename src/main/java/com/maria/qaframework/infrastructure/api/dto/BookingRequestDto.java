package com.maria.qaframework.infrastructure.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Body of POST /api/booking (schema captured with DevTools). */
public class BookingRequestDto {

    public int roomid;
    public String firstname;
    public String lastname;
    public String email;
    public String phone;
    public boolean depositpaid;

    @JsonProperty("bookingdates")
    public Dates bookingdates;

    public static class Dates {
        public String checkin;
        public String checkout;
    }
}
