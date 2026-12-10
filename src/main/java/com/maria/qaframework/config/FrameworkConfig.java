package com.maria.qaframework.config;

/**
 * Single place where configuration is read. Priority: -Dproperty → environment variable → default.
 * Nobody else calls System.getProperty / System.getenv.
 *
 * Defaults to the local Restful-Booker-Platform (see sut/): http://localhost:3003.
 */
public final class FrameworkConfig {

    private FrameworkConfig() {
    }

    public static String baseUrl() {
        return strip(read("baseUrl", "BASE_URL", "http://localhost:3003"));
    }

    /** The platform exposes every service under the same origin: /api/room, /api/booking... */
    public static String apiBaseUrl() {
        return baseUrl();
    }

    public static String adminPath() {
        return read("adminPath", "ADMIN_PATH", "/admin");
    }

    public static String adminUrl() {
        return baseUrl() + adminPath();
    }

    public static String adminUsername() {
        return read("adminUsername", "ADMIN_USERNAME", "admin");
    }

    public static String adminPassword() {
        return read("adminPassword", "ADMIN_PASSWORD", "password");
    }

    static String read(String property, String envName, String defaultValue) {
        String fromProperty = System.getProperty(property);
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty;
        }
        String fromEnv = System.getenv(envName);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        return defaultValue;
    }

    private static String strip(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
