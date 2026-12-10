package com.maria.qaperf;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * ETHICAL GUARD: load tests may only target hosts on an allow-list.
 * Default: localhost and 127.0.0.1 (your SUT in Docker). If the target URL is not on the list,
 * an exception is thrown BEFORE the simulation is created, i.e. before a single packet is sent.
 *
 * Extend the list (only with permission for that target): -DALLOWED_LOAD_TARGETS=localhost,my-sut.internal
 */
public final class AllowedTargets {

    public static final String PROPERTY = "ALLOWED_LOAD_TARGETS";
    private static final String DEFAULT = "localhost,127.0.0.1";

    private AllowedTargets() {
    }

    public static void assertAllowed(String url) {
        String host = hostOf(url);
        List<String> allowed = allowedHosts();
        if (host == null || !allowed.contains(host)) {
            throw new IllegalStateException("ETHICAL GUARD: '" + url + "' (host: " + host + ") is not in "
                    + PROPERTY + " " + allowed + ". No traffic is sent. Load tests run only against your own SUT.");
        }
    }

    static List<String> allowedHosts() {
        String raw = System.getProperty(PROPERTY);
        if (raw == null || raw.isBlank()) {
            raw = System.getenv(PROPERTY);
        }
        if (raw == null || raw.isBlank()) {
            raw = DEFAULT;
        }
        return Arrays.stream(raw.split(",")).map(s -> s.trim().toLowerCase(Locale.ROOT)).filter(s -> !s.isEmpty()).toList();
    }

    static String hostOf(String url) {
        try {
            String host = URI.create(url.trim()).getHost();
            if (host == null) {
                return null;
            }
            host = host.toLowerCase(Locale.ROOT);
            return host.startsWith("[") && host.endsWith("]") ? host.substring(1, host.length() - 1) : host;
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }
}
