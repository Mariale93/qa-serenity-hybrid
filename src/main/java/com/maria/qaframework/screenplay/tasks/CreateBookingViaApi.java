package com.maria.qaframework.screenplay.tasks;

import com.maria.qaframework.application.port.BookingConflictException;
import com.maria.qaframework.data.BookingDataFactory;
import com.maria.qaframework.domain.Booking;
import com.maria.qaframework.domain.RegisteredBooking;
import com.maria.qaframework.screenplay.abilities.CallTheBackend;
import com.maria.qaframework.support.TestContext;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

/**
 * STEP 1. Creates a public booking with Datafaker data and stores the registered booking (id + guest
 * name) in TestContext, which is what will be looked up later in the UI and in the API.
 * If the room was already booked (409) it retries with other dates.
 *
 * Public no-argument constructor: Serenity instruments Tasks and needs it.
 */
public class CreateBookingViaApi implements Task {

    private static final int MAX_ATTEMPTS = 5;

    private int roomId;

    public CreateBookingViaApi() {
    }

    public static CreateBookingViaApi forRoom(int roomId) {
        CreateBookingViaApi task = new CreateBookingViaApi();
        task.roomId = roomId;
        return task;
    }

    @Override
    @Step("{0} creates a booking through the API")
    public <T extends Actor> void performAs(T actor) {
        CallTheBackend backend = CallTheBackend.as(actor);

        BookingConflictException lastConflict = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            Booking booking = BookingDataFactory.randomBookingForRoom(roomId);
            try {
                RegisteredBooking registered = backend.bookings().create(booking);
                TestContext.set(TestContext.REGISTERED_BOOKING, registered);
                return;
            } catch (BookingConflictException conflict) {
                lastConflict = conflict;
            }
        }
        throw new IllegalStateException("Could not create the booking after " + MAX_ATTEMPTS
                + " attempts because of date conflicts.", lastConflict);
    }
}
