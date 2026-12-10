package com.maria.qaframework.support;

import java.time.Duration;
import java.util.function.BooleanSupplier;

/**
 * Polling with a maximum time (not a fixed sleep): repeats the check every {@code interval} until it
 * holds or {@code timeout} runs out. Useful for asynchronous effects between microservices
 * (a booking generates its message a moment later).
 */
public final class Eventually {

    private Eventually() {
    }

    public static boolean isTrue(Duration timeout, Duration interval, BooleanSupplier condition) {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (true) {
            if (condition.getAsBoolean()) {
                return true;
            }
            if (System.nanoTime() >= deadline) {
                return false;
            }
            try {
                Thread.sleep(interval.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
    }
}
