package com.maria.qaframework.unit;

import com.maria.qaframework.config.FrameworkConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FrameworkConfigTest {

    @AfterEach
    void cleanProperties() {
        System.clearProperty("baseUrl");
        System.clearProperty("adminPath");
    }

    @Test
    void system_property_wins_and_trailing_slash_is_removed() {
        System.setProperty("baseUrl", "http://example.test:9999/");
        assertEquals("http://example.test:9999", FrameworkConfig.baseUrl());
    }

    @Test
    void adminUrl_joins_base_and_path() {
        System.setProperty("baseUrl", "http://localhost:3003");
        System.setProperty("adminPath", "/admin");
        assertEquals("http://localhost:3003/admin", FrameworkConfig.adminUrl());
    }
}
