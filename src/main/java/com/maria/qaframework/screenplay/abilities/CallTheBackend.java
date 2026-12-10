package com.maria.qaframework.screenplay.abilities;

import com.maria.qaframework.application.port.AdminAuthApi;
import com.maria.qaframework.application.port.BookingApi;
import com.maria.qaframework.application.port.MessageApi;
import com.maria.qaframework.infrastructure.api.HttpClient;
import com.maria.qaframework.infrastructure.api.RestAdminAuthApi;
import com.maria.qaframework.infrastructure.api.RestBookingApi;
import com.maria.qaframework.infrastructure.api.RestMessageApi;
import net.serenitybdd.screenplay.Ability;
import net.serenitybdd.screenplay.Actor;

/**
 * Ability: "this actor can talk to the backend". It is the composition root: here (and only here,
 * inside screenplay) the REST implementation of each port is chosen. Tasks receive ports, not
 * REST Assured; to test with a double, {@link #using} is enough.
 */
public class CallTheBackend implements Ability {

    private final BookingApi bookings;
    private final AdminAuthApi auth;
    private final MessageApi messages;

    private CallTheBackend(BookingApi bookings, AdminAuthApi auth, MessageApi messages) {
        this.bookings = bookings;
        this.auth = auth;
        this.messages = messages;
    }

    public static CallTheBackend atDefaultUrl() {
        HttpClient http = HttpClient.atDefaultUrl();
        return new CallTheBackend(new RestBookingApi(http), new RestAdminAuthApi(http), new RestMessageApi(http));
    }

    public static CallTheBackend using(BookingApi bookings, AdminAuthApi auth, MessageApi messages) {
        return new CallTheBackend(bookings, auth, messages);
    }

    public static CallTheBackend as(Actor actor) {
        // Serenity returns null (it does not throw) when the actor lacks the ability.
        CallTheBackend ability = actor.abilityTo(CallTheBackend.class);
        if (ability == null) {
            throw new IllegalStateException(actor.getName() + " does not have the CallTheBackend ability. "
                    + "Assign it in the Cast (see stepdefinitions/Hooks).");
        }
        return ability;
    }

    public BookingApi bookings() {
        return bookings;
    }

    public AdminAuthApi auth() {
        return auth;
    }

    public MessageApi messages() {
        return messages;
    }
}
