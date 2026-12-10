package com.maria.qaperf;

import io.gatling.javaapi.core.Assertion;

import java.util.List;

import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.nothingFor;
import static io.gatling.javaapi.core.CoreDsl.stressPeakUsers;

/**
 * LEVEL 3 — SPIKE: a sudden flood of users. DISABLED by default (-Dperf.stress.enabled=true).
 * Question it answers: does the system withstand the hit and recover? It requires most requests to succeed.
 */
public class SpikeSimulation extends BaseSimulation {
    {
        PerfConfig.requireStressEnabled("spike");
        List<Assertion> lenient = List.of(global().successfulRequests().percent().gt(50.0));
        setUp(Scenarios.publicReads().injectOpen(
                nothingFor(5),
                stressPeakUsers(PerfConfig.spikeUsers()).during(PerfConfig.spikeSeconds())))
                .protocols(protocol)
                .assertions(lenient);
    }
}
