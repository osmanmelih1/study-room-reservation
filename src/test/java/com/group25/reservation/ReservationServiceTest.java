package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private final LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
    private final LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 0);

    @Test
    void booksReservationWhenRoomIsFree() {
        ReservationService service = new ReservationService();
        Reservation r = service.book("A101", "S1", start, end);
        assertEquals("A101", r.getRoomName());
        assertEquals(1, service.getAll().size());
    }
        @Test
    void rejectsOverlappingBookingInSameRoom() {
        ReservationService service = new ReservationService();
        service.book("A101", "S1", start, end); // 10-12
        assertThrows(ReservationConflictException.class,
            () -> service.book("A101", "S2", start.plusHours(1), end.plusHours(1))); // 11-13
        assertEquals(1, service.getAll().size());
    }
}