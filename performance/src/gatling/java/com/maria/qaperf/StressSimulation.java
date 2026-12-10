package com.maria.qaperf;

import io.gatling.javaapi.core.Assertion;

import java.util.List;

import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.incrementUsersPerSec;

/**
 * LEVEL 3 — STRESS: raises the rate in steps until the breaking point is found. DISABLED by default
 * (-Dperf.stress.enabled=true). It is not a pass/fail by SLO: it looks for the level where the system degrades, so
 * it only requires the service to keep answering something (>50 % success) and leaves the report for analysis.
 */
public class StressSimulation extends BaseSimulation {
    {
        PerfConfig.requireStressEnabled("stress");
        List<Assertion> lenient = List.of(global().successfulRequests().percent().gt(50.0));
        setUp(Scenarios.publicReads().injectOpen(
                incrementUsersPerSec(PerfConfig.stressIncrement())
                        .times(PerfConfig.stressLevels())
                        .eachLevelLasting(PerfConfig.stressLevelSeconds())
                        .separatedByRampsLasting(10)
                        .startingFrom(PerfConfig.stressStartRate())))
                .protocols(protocol)
                .assertions(lenient);
    }
}
