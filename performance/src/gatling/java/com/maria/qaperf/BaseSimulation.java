package com.maria.qaperf;

import io.gatling.javaapi.core.Assertion;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.util.List;

import static io.gatling.javaapi.core.CoreDsl.details;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.http.HttpDsl.http;

/**
 * Base of all simulations. The constructor applies the ETHICAL GUARD before the subclass calls
 * setUp(...): if the target is not in ALLOWED_LOAD_TARGETS, it aborts without sending any traffic.
 */
public abstract class BaseSimulation extends Simulation {

    protected final HttpProtocolBuilder protocol;

    protected BaseSimulation() {
        String baseUrl = PerfConfig.baseUrl();
        AllowedTargets.assertAllowed(baseUrl);
        this.protocol = http.baseUrl(baseUrl)
                .acceptHeader("application/json")
                .userAgentHeader("qa-serenity-hybrid-perf/1.0");
    }

    /** SLOs that fail the build: p95/p99 latency, error rate and the requirement that some traffic succeeded. */
    protected List<Assertion> sloAssertions() {
        return List.of(
                global().responseTime().percentile(95).lt(PerfConfig.p95Ms()),
                global().responseTime().percentile(99).lt(PerfConfig.p99Ms()),
                global().failedRequests().percent().lte(PerfConfig.maxErrorPct()),
                global().successfulRequests().count().gt(0L),
                details(Scenarios.ROOM_REQUEST).responseTime().percentile(95).lt(PerfConfig.p95Ms()),
                details(Scenarios.BRANDING_REQUEST).responseTime().percentile(95).lt(PerfConfig.p95Ms()));
    }
}
