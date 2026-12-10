package com.maria.qaframework.screenplay.tasks;

import com.maria.qaframework.config.FrameworkConfig;
import com.maria.qaframework.screenplay.interactions.InjectAdminSession;
import com.maria.qaframework.screenplay.targets.AdminTargets;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.actions.Open;
import net.serenitybdd.screenplay.waits.WaitUntil;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

import java.util.stream.Collectors;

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
        WebDriver driver = BrowseTheWeb.as(actor).getDriver();

        phase(driver, "1) open the domain", () -> actor.attemptsTo(Open.url(FrameworkConfig.adminUrl())));
        phase(driver, "2) inject the session", () -> actor.attemptsTo(InjectAdminSession.fromStoredLogin()));
        phase(driver, "3) reload the panel with the session", () -> actor.attemptsTo(Open.url(FrameworkConfig.adminUrl())));
        phase(driver, "4) wait for the 'Messages' menu (only shown with a valid session)", () -> actor.attemptsTo(
                WaitUntil.the(AdminTargets.MESSAGES_MENU_LINK, isVisible()).forNoMoreThan(15).seconds()));
    }

    private static void phase(WebDriver driver, String name, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException | AssertionError e) {
            throw new IllegalStateException("Login bypass failed at phase " + name + ". Cause: " + e
                    + " | " + snapshot(driver), e);
        }
    }

    private static String snapshot(WebDriver driver) {
        try {
            String cookies = driver.manage().getCookies().stream().map(Cookie::getName).collect(Collectors.joining(", "));
            String text = driver.findElement(By.tagName("body")).getText();
            String visible = text.length() > 300 ? text.substring(0, 300) : text;
            return "Current URL: " + driver.getCurrentUrl() + " | browser cookies: [" + cookies
                    + "] | visible text: " + visible.replace('\n', ' ');
        } catch (RuntimeException e) {
            return "(could not read the browser state: " + e.getMessage() + ")";
        }
    }
}
