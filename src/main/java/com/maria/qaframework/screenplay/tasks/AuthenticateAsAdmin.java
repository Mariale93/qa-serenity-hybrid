package com.maria.qaframework.screenplay.tasks;

import com.maria.qaframework.config.FrameworkConfig;
import com.maria.qaframework.domain.AdminSession;
import com.maria.qaframework.screenplay.abilities.CallTheBackend;
import com.maria.qaframework.support.TestContext;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

/** Gets the admin session through the API and stores it in TestContext (prerequisite for the login bypass and the messages API). */
public class AuthenticateAsAdmin implements Task {

    public AuthenticateAsAdmin() {
    }

    public static AuthenticateAsAdmin viaApi() {
        return new AuthenticateAsAdmin();
    }

    @Override
    @Step("{0} gets an administrator session through the API")
    public <T extends Actor> void performAs(T actor) {
        AdminSession session = CallTheBackend.as(actor).auth()
                .login(FrameworkConfig.adminUsername(), FrameworkConfig.adminPassword());
        TestContext.set(TestContext.ADMIN_SESSION, session);
    }
}
