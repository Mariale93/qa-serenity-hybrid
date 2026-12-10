package com.maria.qaframework.application.port;

import com.maria.qaframework.domain.AdminSession;

/** Port: the admin panel inbox (the platform generates one message per booking). */
public interface MessageApi {

    /** Is there a message from {@code guestName} with that subject? Requires an admin session. */
    boolean existsMessageFrom(AdminSession session, String guestName, String subject);
}
