package com.maria.qaframework.screenplay.tasks;

import com.maria.qaframework.config.FrameworkConfig;
import com.maria.qaframework.screenplay.interactions.BrowserSnapshot;
import com.maria.qaframework.screenplay.interactions.InjectAdminSession;
import com.maria.qaframework.screenplay.targets.AdminTargets;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Open;
import net.serenitybdd.screenplay.waits.WaitUntil;

import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible;

/**
 * STEP 2. Enters the admin panel WITHOUT the login form: opens the domain, injects the session
 * obtained through the API, reloads and waits for the "Messages" menu (it is only rendered with a
 * valid session; the Logout button is always rendered, so it proves nothing).
 *
 * Each phase fails with its own message (phase, URL, cookies, visible text) to tell
 * "the panel does not open" apart from "the bypass does not work".
 */
public class BypassLoginAndOpenAdminPanel implements Task {

    public BypassLoginAndOpenAdminPanel() {
    }

    public static BypassLoginAndOpenAdminPanel usingStoredSession() {
        return new BypassLoginAndOpenAdminPanel();
    }

    @Override
    @Step("{0} opens the admin panel injecting the session (no login form)")
    public <T extends Actor> void performAs(T actor) {
        phase(actor, "1) open the domain", Open.url(FrameworkConfig.adminUrl()));
        phase(actor, "2) inject the session", InjectAdminSession.fromStoredLogin());
        phase(actor, "3) reload the panel with the session", Open.url(FrameworkConfig.adminUrl()));
        phase(actor, "4) wait for the 'Messages' menu (only shown with a valid session)",
                WaitUntil.the(AdminTargets.MESSAGES_MENU_LINK, isVisible()).forNoMoreThan(15).seconds());
    }

    private static void phase(Actor actor, String name, Performable action) {
        try {
            actor.attemptsTo(action);
        } catch (RuntimeException | AssertionError e) {
            throw new IllegalStateException("Login bypass failed at phase " + name + ". Cause: " + e
                    + " | " + BrowserSnapshot.of(actor), e);
        }
    }
}
