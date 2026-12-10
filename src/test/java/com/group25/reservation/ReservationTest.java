package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReservationTest {

    @Test
    void detectsOverlappingIntervals() {
        Reservation r1 = new Reservation(
                "A101",
                "S1",
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 11, 0));
        Reservation r2 = new Reservation(
                "A101",
                "S2",
                LocalDateTime.of(2026, 12, 10, 10, 30),
                LocalDateTime.of(2026, 12, 10, 11, 30));

        assertTrue(r1.overlapsWith(r2));
        assertTrue(r2.overlapsWith(r1));
    }

    @Test
    void allowsAdjacentIntervalsWithoutOverlap() {
        Reservation first = new Reservation(
                "A101",
                "S1",
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 11, 0));
        Reservation second = new Reservation(
                "A101",
                "S2",
                LocalDateTime.of(2026, 12, 10, 11, 0),
                LocalDateTime.of(2026, 12, 10, 12, 0));

        assertFalse(first.overlapsWith(second));
        assertFalse(second.overlapsWith(first));
    }

    @Test
    void cancelsActiveReservation() {
        Reservation r = new Reservation(
                "A101",
                "S1",
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 11, 0));

        r.cancel();

        assertEquals(ReservationStatus.CANCELLED, r.getStatus());
    }
}