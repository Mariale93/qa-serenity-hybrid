package com.maria.qaframework.domain;

/** Admin session. The platform returns it as {"token":"..."} in the login response body. */
public record AdminSession(String token) {

    public AdminSession {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("The session token must not be empty");
        }
    }
}
