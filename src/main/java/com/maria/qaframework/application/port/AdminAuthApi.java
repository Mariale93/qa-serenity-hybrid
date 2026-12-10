package com.maria.qaframework.application.port;

import com.maria.qaframework.domain.AdminSession;

/** Port: administrator authentication. */
public interface AdminAuthApi {

    AdminSession login(String username, String password);
}
