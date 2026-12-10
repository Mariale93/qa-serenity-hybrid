package com.maria.qaframework.unit;

import com.maria.qaframework.domain.AdminSession;
import com.maria.qaframework.domain.Booking;
import com.maria.qaframework.domain.BookingDates;
import com.maria.qaframework.data.BookingDataFactory;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingDomainTest {

    @Test
    void checkout_must_be_after_checkin() {
        LocalDate day = LocalDate.of(2040, 1, 10);
        assertThrows(IllegalArgumentException.class, () -> new BookingDates(day, day));
        assertThrows(IllegalArgumentException.class, () -> new BookingDates(day, day.minusDays(1)));
    }

    @Test
    void session_rejects_empty_token() {
        assertThrows(IllegalArgumentException.class, () -> new AdminSession(" "));
    }

    /** Generated data must satisfy the platform's real rules (verified against the RBP). */
    @RepeatedTest(50)
    void factory_generates_bookings_valid_for_the_platform() {
        Booking b = BookingDataFactory.randomBookingForRoom(1);
        assertTrue(b.firstname().length() >= 3 && b.firstname().length() <= 18, "firstname: " + b.firstname());
        assertTrue(b.lastname().length() >= 3 && b.lastname().length() <= 30, "lastname: " + b.lastname());
        assertTrue(b.phone().length() >= 11 && b.phone().length() <= 21, "phone: " + b.phone());
        assertTrue(b.email().contains("@"), "email: " + b.email());
        assertTrue(b.dates().checkin().isAfter(LocalDate.now()));
        assertTrue(b.dates().checkout().isAfter(b.dates().checkin()));
    }
}
