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
}