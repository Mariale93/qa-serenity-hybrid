package com.maria.qaperf;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.rampUsersPerSec;

/** LEVEL 2 — LOAD: realistic profile (ramp + plateau with think time). Nightly or on demand; compared against the baseline. */
public class LoadSimulation extends BaseSimulation {
    {
        setUp(Scenarios.publicReadsWithThinkTime().injectOpen(
                rampUsersPerSec(1).to(PerfConfig.loadRate()).during(PerfConfig.loadRampSeconds()),
                constantUsersPerSec(PerfConfig.loadRate()).during(PerfConfig.loadSteadySeconds())))
                .protocols(protocol)
                .assertions(sloAssertions());
    }
}
