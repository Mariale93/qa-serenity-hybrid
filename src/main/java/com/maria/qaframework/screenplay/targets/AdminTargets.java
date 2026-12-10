package com.maria.qaframework.screenplay.targets;

import com.maria.qaframework.support.XPathText;
import net.serenitybdd.screenplay.targets.Target;
import org.openqa.selenium.By;

/**
 * The only place that knows the admin panel selectors. They are Serenity Targets: they are resolved
 * when used and never hold a WebElement, so they do not go stale when Next.js re-renders.
 *
 * Confirmed against the real panel (/admin/message): menu Rooms · Report · Branding · Messages (with
 * a counter) · Front Page · Logout; the Messages list has "Name" and "Subject" columns.
 * If an XPath fails, the error names the Target: adjust only that line.
 */
public final class AdminTargets {

    private AdminTargets() {
    }

    /** The link text includes the counter ("Messages 2"), hence contains and not equality. */
    public static final Target MESSAGES_MENU_LINK = Target.the("'Messages' menu of the admin panel")
            .located(By.xpath("//*[self::a or self::button][contains(normalize-space(.), 'Messages')]"));

    /** List header: confirms the section finished loading. */
    public static final Target MESSAGES_LIST_HEADER = Target.the("'Subject' header of the messages list")
            .located(By.xpath("//*[normalize-space(text())='Subject']"));

    /** Visual login (only used by the form-login Task). */
    public static final Target LOGIN_USERNAME_INPUT = Target.the("'username' field of the admin login")
            .located(By.xpath("//input[@id='username' or @name='username']"));

    public static final Target LOGIN_PASSWORD_INPUT = Target.the("'password' field of the admin login")
            .located(By.xpath("//input[@id='password' or @name='password' or @type='password']"));

    public static final Target LOGIN_BUTTON = Target.the("'Login' button of the admin login")
            .located(By.xpath("//button[@id='doLogin' or normalize-space(.)='Login']"));

    /**
     * The row the platform generates when a booking is created: the Name column holds the guest's
     * "first last" name and, next in document order, the subject "You have a new booking!".
     */
    public static Target newBookingMessageFor(String guestFullName, String subject) {
        String xpath = "//*[normalize-space(text())=" + XPathText.literal(guestFullName) + "]"
                + "/following::*[normalize-space(text())=" + XPathText.literal(subject) + "][1]";
        return Target.the("message '" + subject + "' from " + guestFullName).located(By.xpath(xpath));
    }
}
