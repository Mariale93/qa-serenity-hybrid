package com.maria.qaframework.screenplay.interactions;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;

/** Reloads the current page. Interactions are one of the only two places allowed to touch the browser driver. */
public class ReloadPage implements Interaction {

    public ReloadPage() {
    }

    public static ReloadPage now() {
        return new ReloadPage();
    }

    @Override
    @Step("{0} reloads the page")
    public <T extends Actor> void performAs(T actor) {
        BrowseTheWeb.as(actor).getDriver().navigate().refresh();
    }
}
