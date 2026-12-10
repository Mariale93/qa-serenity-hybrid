package com.maria.qaframework.stepdefinitions;

import com.maria.qaframework.domain.RegisteredBooking;
import com.maria.qaframework.screenplay.questions.NewBookingMessageIsListed;
import com.maria.qaframework.screenplay.tasks.BypassLoginAndOpenAdminPanel;
import com.maria.qaframework.screenplay.tasks.OpenMessagesSection;
import com.maria.qaframework.support.TestContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.serenitybdd.screenplay.actors.OnStage;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** UI-layer steps of the hybrid scenario. They only translate Gherkin into attemptsTo / asksFor. */
public class HybridUiSteps {

    @When("María abre el panel admin inyectando su token de sesión")
    public void openAdminPanelInjectingSessionToken() {
        OnStage.theActorInTheSpotlight().attemptsTo(BypassLoginAndOpenAdminPanel.usingStoredSession());
    }

    @And("María navega a la sección de reservas")
    public void navigateToBookingsSection() {
        // A booking has no menu of its own: its evidence lives in Admin -> Messages
        OnStage.theActorInTheSpotlight().attemptsTo(OpenMessagesSection.fromAdminMenu());
    }

    @Then("la reserva creada debería verse en el panel admin")
    public void createdBookingShouldBeVisibleInAdminPanel() {
        boolean listed = OnStage.theActorInTheSpotlight()
                .asksFor(NewBookingMessageIsListed.withSubject("You have a new booking!"));
        assertTrue(listed, "The message 'You have a new booking!' did not appear in Admin -> Messages for booking "
                + TestContext.<RegisteredBooking>get(TestContext.REGISTERED_BOOKING));
    }
}
