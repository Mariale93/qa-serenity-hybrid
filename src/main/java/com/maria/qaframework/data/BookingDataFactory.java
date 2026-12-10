package com.maria.qaframework.data;

import com.maria.qaframework.domain.Booking;
import com.maria.qaframework.domain.BookingDates;
import net.datafaker.Faker;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * Dynamic and VALID data according to the platform's real rules:
 * firstname 3–18 characters, lastname 3–30, phone 11–21, valid email, checkout after checkin.
 *
 * Dates fall far in the future (30 days to ~50 years) so repeated runs on the same room almost
 * never collide (409). If they still collide, the Task retries.
 */
public final class BookingDataFactory {

    private static final Faker FAKER = new Faker();
    private static final int MAX_NAME_TRIES = 50;

    private BookingDataFactory() {
    }

    public static Booking randomBookingForRoom(int roomId) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        LocalDate checkin = LocalDate.now().plusDays(random.nextInt(30, 18_000));
        LocalDate checkout = checkin.plusDays(random.nextInt(1, 7));

        return new Booking(
                roomId,
                nameBetween(3, 18, () -> FAKER.name().firstName()),
                nameBetween(3, 30, () -> FAKER.name().lastName()),
                FAKER.internet().emailAddress(),
                FAKER.phoneNumber().subscriberNumber(11),
                FAKER.bool().bool(),
                new BookingDates(checkin, checkout));
    }

    static String nameBetween(int min, int max, Supplier<String> source) {
        for (int i = 0; i < MAX_NAME_TRIES; i++) {
            String candidate = source.get().trim();
            if (candidate.length() >= min && candidate.length() <= max) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not generate a name of " + min + "–" + max + " characters");
    }
}
