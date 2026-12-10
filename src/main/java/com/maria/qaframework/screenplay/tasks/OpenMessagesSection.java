package com.maria.qaframework.screenplay.tasks;

import com.maria.qaframework.screenplay.targets.AdminTargets;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.waits.WaitUntil;

import static net.serenitybdd.screenplay.matchers.WebElementStateMatchers.isVisible;

/** A booking has no menu of its own in the panel: its evidence lives in Admin → Messages. */
public class OpenMessagesSection implements Task {

    public OpenMessagesSection() {
    }

    public static OpenMessagesSection fromAdminMenu() {
        return new OpenMessagesSection();
    }

    @Override
    @Step("{0} opens the Messages section of the admin panel")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                Click.on(AdminTargets.MESSAGES_MENU_LINK),
                WaitUntil.the(AdminTargets.MESSAGES_LIST_HEADER, isVisible()).forNoMoreThan(15).seconds());
    }
}
