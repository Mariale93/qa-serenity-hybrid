package com.maria.qaframework.support;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TEST CONTEXT PATTERN: state shared between the steps of ONE scenario (the booking created through
 * the API, the admin session...). It uses ThreadLocal: if scenarios run in parallel, each thread sees
 * its own map, so a scenario never reads or overwrites another one's data. It is cleaned in the
 * @Before/@After hooks.
 */
public final class TestContext {

    public static final String REGISTERED_BOOKING = "registeredBooking";
    public static final String ADMIN_SESSION = "adminSession";

    private static final ThreadLocal<Map<String, Object>> CONTEXT = ThreadLocal.withInitial(ConcurrentHashMap::new);

    private TestContext() {
    }

    public static void set(String key, Object value) {
        CONTEXT.get().put(key, value);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(String key) {
        Object value = CONTEXT.get().get(key);
        if (value == null) {
            throw new IllegalStateException("Nothing is stored in TestContext under '" + key
                    + "'. Did the step that produces it run first?");
        }
        return (T) value;
    }

    @SuppressWarnings("unchecked")
    public static <T> Optional<T> find(String key) {
        return Optional.ofNullable((T) CONTEXT.get().get(key));
    }

    public static void clear() {
        CONTEXT.get().clear();
    }
}
