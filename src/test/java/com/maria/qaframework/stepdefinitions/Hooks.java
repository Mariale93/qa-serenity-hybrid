package com.maria.qaframework.stepdefinitions;

import com.maria.qaframework.screenplay.abilities.CallTheBackend;
import com.maria.qaframework.support.TestContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import net.serenitybdd.screenplay.actors.Cast;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;

/**
 * Lifecycle of each scenario. The Cast depends on the scenario type:
 *  - @hybrid / @ui → OnlineCast: each actor also gets a browser managed by Serenity
 *    (configured in serenity.conf; Serenity closes it and takes the screenshots).
 *  - everything else (@api) → Cast without a browser: Chrome is not opened to test only the API.
 * A WebDriver is never created by hand: Serenity manages it (so there is no ClassCastException with Targets).
 */
public class Hooks {

    @Before(order = 0)
    public void cleanContext() {
        TestContext.clear();
    }

    @Before(value = "@hybrid or @ui", order = 1)
    public void setStageWithBrowser() {
        OnStage.setTheStage(OnlineCast.whereEveryoneCan(CallTheBackend.atDefaultUrl()));
    }

    @Before(value = "not @hybrid and not @ui", order = 1)
    public void setStageWithoutBrowser() {
        OnStage.setTheStage(Cast.whereEveryoneCan(CallTheBackend.atDefaultUrl()));
    }

    @After
    public void drawTheCurtain() {
        try {
            OnStage.drawTheCurtain();
        } finally {
            TestContext.clear();
        }
    }
}
