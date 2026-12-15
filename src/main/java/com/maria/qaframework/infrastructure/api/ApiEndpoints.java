package com.maria.qaframework.infrastructure.api;

/**
 * Routes verified against the real RBP (Next.js rewrites /api/* to each microservice).
 * NO trailing slash: with "/" the server answers 308 (redirect).
 */
public final class ApiEndpoints {

    private ApiEndpoints() {
    }

    public static final String LOGIN = "/api/auth/login";
    public static final String BOOKING = "/api/booking";
    public static final String MESSAGE = "/api/message";
    public static final String ROOM = "/api/room";
    public static final String BRANDING = "/api/branding";
}
