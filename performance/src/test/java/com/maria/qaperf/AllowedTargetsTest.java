package com.maria.qaperf;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AllowedTargetsTest {

    @AfterEach
    void reset() {
        System.clearProperty(AllowedTargets.PROPERTY);
        System.clearProperty("perf.stress.enabled");
    }

    @Test
    void allows_localhost_and_127_0_0_1() {
        assertDoesNotThrow(() -> AllowedTargets.assertAllowed("http://localhost:3003"));
        assertDoesNotThrow(() -> AllowedTargets.assertAllowed("http://127.0.0.1:3003/api"));
    }

    @Test
    void blocks_third_party_sites() {
        assertThrows(IllegalStateException.class, () -> AllowedTargets.assertAllowed("https://automationintesting.online"));
        assertThrows(IllegalStateException.class, () -> AllowedTargets.assertAllowed("https://restful-booker.herokuapp.com"));
    }

    @Test
    void blocks_malformed_urls_instead_of_letting_them_through() {
        assertThrows(IllegalStateException.class, () -> AllowedTargets.assertAllowed("not a url"));
        assertThrows(IllegalStateException.class, () -> AllowedTargets.assertAllowed(""));
    }

    @Test
    void cannot_be_fooled_by_a_lookalike_subdomain() {
        assertThrows(IllegalStateException.class, () -> AllowedTargets.assertAllowed("http://localhost.evil.com"));
    }

    @Test
    void the_list_can_be_extended_on_purpose() {
        System.setProperty(AllowedTargets.PROPERTY, "localhost,my-sut.internal");
        assertDoesNotThrow(() -> AllowedTargets.assertAllowed("http://my-sut.internal:8080"));
    }

    @Test
    void stress_and_spike_are_disabled_by_default() {
        assertThrows(IllegalStateException.class, () -> PerfConfig.requireStressEnabled("stress"));
        System.setProperty("perf.stress.enabled", "true");
        assertDoesNotThrow(() -> PerfConfig.requireStressEnabled("stress"));
    }
}
