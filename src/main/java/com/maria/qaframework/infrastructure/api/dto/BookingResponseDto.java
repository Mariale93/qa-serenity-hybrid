package com.maria.qaframework.infrastructure.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response of POST /api/booking: it comes flattened; we only care about the id. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingResponseDto {

    public Integer bookingid;
}
