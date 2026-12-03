package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReservationTest {
    private final LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
    private final LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 0);

    @Test
    void createsReservationWithRoomStudentAndTime() {
        Reservation r = new Reservation("A101", "S123", start, end);
        assertEquals("A101", r.getRoomName());
        assertEquals("S123", r.getStudentId());
        assertEquals(start, r.getStart());
        assertEquals(end, r.getEnd());
    }
        @Test
    void rejectsEndNotAfterStart() {
        assertThrows(IllegalArgumentException.class,
            () -> new Reservation("A101", "S123", end, start));
        assertThrows(IllegalArgumentException.class,
            () -> new Reservation("A101", "S123", start, start));
    }
        @Test
    void detectsOverlapInSameRoom() {
        Reservation a = new Reservation("A101", "S1", start, end); // 10-12
        Reservation b = new Reservation("A101", "S2", start.plusHours(1), end.plusHours(1)); // 11-13
        Reservation c = new Reservation("A101", "S3", end, end.plusHours(2)); // 12-14
        Reservation d = new Reservation("B202", "S4", start, end); // farklı oda
        assertTrue(a.overlapsWith(b));
        assertFalse(a.overlapsWith(c));
        assertFalse(a.overlapsWith(d));
    }
}