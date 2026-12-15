package com.maria.qaframework.contract;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the SCHEMAS THEMSELVES, with no SUT: each schema accepts a real payload captured from the
 * platform (src/test/resources/contracts/samples) and rejects a deliberately broken variant.
 * It proves the contract can fail, so a green contract run means something.
 */
class ContractSchemasTest {

    private static void assertContract(String name, String breakFrom, String breakTo) throws IOException {
        String schema = "contracts/" + name + ".schema.json";
        String sample = read("contracts/samples/" + name + ".json");

        assertTrue(matchesJsonSchemaInClasspath(schema).matches(sample), name + ": the real sample must satisfy the schema");

        assertTrue(sample.contains(breakFrom), name + ": the sample must contain '" + breakFrom + "' for the mutation");
        String broken = sample.replace(breakFrom, breakTo);
        assertFalse(matchesJsonSchemaInClasspath(schema).matches(broken), name + ": the broken payload must be rejected");
    }

    private static String read(String resource) throws IOException {
        try (InputStream in = ContractSchemasTest.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Resource not found: " + resource);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void room_list() throws IOException {
        assertContract("room-list", "\"roomPrice\":100", "\"roomPrice\":\"100\"");
    }

    @Test
    void branding() throws IOException {
        assertContract("branding", "\"latitude\":52.6351204", "\"latitude\":\"north\"");
    }

    @Test
    void login_response() throws IOException {
        assertContract("login-response", "abcdef1234567890", "abc");
    }

    @Test
    void booking_created() throws IOException {
        assertContract("booking-created", "\"bookingid\":5,", "");
    }

    @Test
    void error_conflict() throws IOException {
        assertContract("error-conflict", "\"error\"", "\"err\"");
    }

    @Test
    void error_validation() throws IOException {
        assertContract("error-validation", "[\"size must be between 3 and 18\"]", "\"size must be between 3 and 18\"");
    }

    @Test
    void message_list() throws IOException {
        assertContract("message-list", "\"read\":false", "\"read\":\"no\"");
    }
}
