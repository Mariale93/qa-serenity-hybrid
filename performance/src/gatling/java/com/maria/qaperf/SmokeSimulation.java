package com.maria.qaperf;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;

/** LEVEL 1 — SMOKE: few users, ~30 s. Runs on every PR. If it degrades the SLO, the build fails. */
public class SmokeSimulation extends BaseSimulation {
    {
        setUp(Scenarios.publicReads()
                .injectOpen(constantUsersPerSec(PerfConfig.smokeRate()).during(PerfConfig.smokeSeconds())))
                .protocols(protocol)
                .assertions(sloAssertions());
    }
}
