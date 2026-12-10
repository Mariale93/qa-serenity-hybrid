package com.maria.qaframework.screenplay.questions;

import com.maria.qaframework.domain.AdminSession;
import com.maria.qaframework.domain.RegisteredBooking;
import com.maria.qaframework.screenplay.abilities.CallTheBackend;
import com.maria.qaframework.support.Eventually;
import com.maria.qaframework.support.TestContext;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;

import java.time.Duration;

/** Data-layer question: does the messages API already list this booking's message? Polls for up to 10 s. */
public class NewBookingMessageExistsInApi implements Question<Boolean> {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final Duration INTERVAL = Duration.ofSeconds(1);

    private final String subject;

    private NewBookingMessageExistsInApi(String subject) {
        this.subject = subject;
    }

    public static NewBookingMessageExistsInApi withSubject(String subject) {
        return new NewBookingMessageExistsInApi(subject);
    }

    @Override
    public Boolean answeredBy(Actor actor) {
        RegisteredBooking registered = TestContext.get(TestContext.REGISTERED_BOOKING);
        AdminSession session = TestContext.get(TestContext.ADMIN_SESSION);
        CallTheBackend backend = CallTheBackend.as(actor);

        return Eventually.isTrue(TIMEOUT, INTERVAL,
                () -> backend.messages().existsMessageFrom(session, registered.booking().guestFullName(), subject));
    }
}
