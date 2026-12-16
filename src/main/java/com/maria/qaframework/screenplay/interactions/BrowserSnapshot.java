package com.maria.qaframework.screenplay.interactions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

import java.util.stream.Collectors;

/**
 * Diagnostic helper: describes what the browser is showing (URL, cookie names, start of the visible
 * text) so a failure message says WHERE the flow got stuck. It lives next to the interactions because
 * those, together with the Targets, are the only classes allowed to use the browser driver
 * (enforced by ArchitectureRulesTest).
 */
public final class BrowserSnapshot {

    private static final int MAX_TEXT = 300;

    private BrowserSnapshot() {
    }

    public static String of(Actor actor) {
        try {
            WebDriver driver = BrowseTheWeb.as(actor).getDriver();
            String cookies = driver.manage().getCookies().stream().map(Cookie::getName).collect(Collectors.joining(", "));
            String text = driver.findElement(By.tagName("body")).getText();
            String visible = text.length() > MAX_TEXT ? text.substring(0, MAX_TEXT) : text;
            return "Current URL: " + driver.getCurrentUrl() + " | browser cookies: [" + cookies
                    + "] | visible text: " + visible.replace('\n', ' ');
        } catch (RuntimeException e) {
            return "(could not read the browser state: " + e.getMessage() + ")";
        }
    }
}
