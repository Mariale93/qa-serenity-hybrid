package com.maria.qaperf;

import io.gatling.javaapi.core.ScenarioBuilder;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.pause;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

/** Reusable scenarios. First round: public reads (GET /api/room and /api/branding). */
public final class Scenarios {

    public static final String ROOM_REQUEST = "GET /api/room";
    public static final String BRANDING_REQUEST = "GET /api/branding";

    private Scenarios() {
    }

    /** No pauses: smoke, stress and spike measure the system without "think time". */
    public static ScenarioBuilder publicReads() {
        return scenario("Public reads")
                .exec(http(ROOM_REQUEST).get("/api/room").check(status().is(200)))
                .exec(http(BRANDING_REQUEST).get("/api/branding").check(status().is(200)));
    }

    /** With random pauses between requests, like a person browsing (load profile). */
    public static ScenarioBuilder publicReadsWithThinkTime() {
        return scenario("Public reads (with think time)")
                .exec(http(ROOM_REQUEST).get("/api/room").check(status().is(200)))
                .pause(Duration.ofMillis(200), Duration.ofMillis(800))
                .exec(http(BRANDING_REQUEST).get("/api/branding").check(status().is(200)))
                .pause(Duration.ofMillis(200), Duration.ofMillis(800));
    }
}
