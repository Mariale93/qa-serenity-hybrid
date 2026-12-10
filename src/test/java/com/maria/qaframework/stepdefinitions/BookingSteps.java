package com.maria.qaframework.stepdefinitions;

import com.maria.qaframework.domain.RegisteredBooking;
import com.maria.qaframework.screenplay.questions.NewBookingMessageExistsInApi;
import com.maria.qaframework.screenplay.tasks.AuthenticateAsAdmin;
import com.maria.qaframework.screenplay.tasks.CreateBookingViaApi;
import com.maria.qaframework.support.TestContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import net.serenitybdd.screenplay.actors.OnStage;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** API-layer steps, shared by the hybrid scenarios and the API-only ones. */
public class BookingSteps {

    @Given("María crea una reserva para la habitación {int} mediante la API")
    public void createBookingThroughTheApi(int roomId) {
        OnStage.theActorCalled("María").attemptsTo(CreateBookingViaApi.forRoom(roomId));
    }

    @And("María obtiene un token de administradora válido")
    public void obtainAdminToken() {
        OnStage.theActorInTheSpotlight().attemptsTo(AuthenticateAsAdmin.viaApi());
    }

    @Then("la plataforma debería haberle asignado un identificador de reserva")
    public void platformShouldHaveAssignedAnId() {
        RegisteredBooking registered = TestContext.get(TestContext.REGISTERED_BOOKING);
        assertTrue(registered.bookingId() > 0, "bookingId must be positive, got " + registered.bookingId());
    }

    @Then("la API de mensajes debería listar {string} para esa reserva")
    public void messagesApiShouldList(String subject) {
        boolean listed = OnStage.theActorInTheSpotlight().asksFor(NewBookingMessageExistsInApi.withSubject(subject));
        assertTrue(listed, "GET /api/message did not list '" + subject + "' for booking "
                + TestContext.<RegisteredBooking>get(TestContext.REGISTERED_BOOKING));
    }
}
