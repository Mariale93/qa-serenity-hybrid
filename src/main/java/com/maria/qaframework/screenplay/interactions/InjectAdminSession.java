package com.maria.qaframework.screenplay.interactions;

import com.maria.qaframework.domain.AdminSession;
import com.maria.qaframework.support.TestContext;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * Interaction (atomic step): copies into the browser the admin session obtained through the API to
 * skip the login form. The app keeps its session in the "token" cookie (path "/"); as a safeguard it
 * is also stored in localStorage. Cookies and localStorage are per origin: this only works if the
 * browser is ALREADY on the domain (the Task opens the URL first).
 */
public class InjectAdminSession implements Interaction {

    public InjectAdminSession() {
    }

    public static InjectAdminSession fromStoredLogin() {
        return new InjectAdminSession();
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        AdminSession session = TestContext.get(TestContext.ADMIN_SESSION);
        WebDriver driver = BrowseTheWeb.as(actor).getDriver();

        driver.manage().addCookie(new Cookie.Builder("token", session.token()).path("/").build());
        ((JavascriptExecutor) driver).executeScript("window.localStorage.setItem('token', arguments[0]);", session.token());
    }
}
