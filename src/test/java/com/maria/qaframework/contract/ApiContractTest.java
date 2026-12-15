package com.maria.qaframework.contract;

import com.maria.qaframework.config.FrameworkConfig;
import com.maria.qaframework.data.BookingDataFactory;
import com.maria.qaframework.domain.Booking;
import com.maria.qaframework.infrastructure.api.ApiEndpoints;
import com.maria.qaframework.infrastructure.api.HttpClient;
import com.maria.qaframework.infrastructure.api.dto.BookingRequestDto;
import com.maria.qaframework.infrastructure.api.dto.LoginRequestDto;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CONTRACT TESTS (phase 1: JSON Schema) against the real SUT. Each test checks status code,
 * content type and that the body matches the schema in src/test/resources/contracts.
 *
 * The schemas are deliberately tolerant to ADDED fields (a provider may add data without breaking
 * consumers) but strict about required fields, types and formats: those are what the framework relies on.
 *
 * Needs the SUT: run with ./gradlew contract (it is excluded from ./gradlew test).
 */
@Tag("contract")
class ApiContractTest {

    private static final String SCHEMAS = "contracts/";
    private static HttpClient http;

    @BeforeAll
    static void createClient() {
        http = HttpClient.atDefaultUrl();
    }

    @Test
    void rooms_list_matches_contract() {
        Response response = http.get(ApiEndpoints.ROOM, null);
        assertJson(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(SCHEMAS + "room-list.schema.json"));
        assertTrue(response.jsonPath().getList("rooms").size() > 0, "the platform ships with at least one room");
    }

    @Test
    void branding_matches_contract() {
        Response response = http.get(ApiEndpoints.BRANDING, null);
        assertJson(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(SCHEMAS + "branding.schema.json"));
    }

    @Test
    void login_matches_contract() {
        Response response = http.post(ApiEndpoints.LOGIN,
                new LoginRequestDto(FrameworkConfig.adminUsername(), FrameworkConfig.adminPassword()));
        assertJson(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(SCHEMAS + "login-response.schema.json"));
    }

    @Test
    void created_booking_matches_contract() {
        Response response = http.post(ApiEndpoints.BOOKING, requestFor(BookingDataFactory.randomBookingForRoom(1)));
        assertJson(response, 201);
        response.then().body(matchesJsonSchemaInClasspath(SCHEMAS + "booking-created.schema.json"));
    }

    @Test
    void booking_conflict_matches_error_contract() {
        BookingRequestDto booking = requestFor(BookingDataFactory.randomBookingForRoom(1));
        assertEquals(201, http.post(ApiEndpoints.BOOKING, booking).statusCode(), "first booking must be accepted");

        Response second = http.post(ApiEndpoints.BOOKING, booking);
        assertJson(second, 409);
        second.then().body(matchesJsonSchemaInClasspath(SCHEMAS + "error-conflict.schema.json"));
    }

    @Test
    void invalid_booking_matches_validation_error_contract() {
        BookingRequestDto booking = requestFor(BookingDataFactory.randomBookingForRoom(1));
        booking.firstname = "Al"; // the platform requires 3-18 characters

        Response response = http.post(ApiEndpoints.BOOKING, booking);
        assertJson(response, 400);
        response.then().body(matchesJsonSchemaInClasspath(SCHEMAS + "error-validation.schema.json"));
    }

    @Test
    void messages_list_matches_contract() {
        Response login = http.post(ApiEndpoints.LOGIN,
                new LoginRequestDto(FrameworkConfig.adminUsername(), FrameworkConfig.adminPassword()));
        String token = login.jsonPath().getString("token");

        Response response = http.get(ApiEndpoints.MESSAGE, token);
        assertJson(response, 200);
        response.then().body(matchesJsonSchemaInClasspath(SCHEMAS + "message-list.schema.json"));
    }

    private static void assertJson(Response response, int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode(), "unexpected status. Body: " + response.asString());
        assertTrue(response.contentType().startsWith("application/json"),
                "unexpected content type: " + response.contentType());
    }

    private static BookingRequestDto requestFor(Booking booking) {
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
