package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class LabHoursTest {

    @Autowired
    private ReservationRepository repository;

    @Test
    void acceptsLabBookingWithinWeekdayHours() {
        ReservationService service = new ReservationService(repository);
        // Monday 2026-12-21, 09:00-11:00
        LocalDateTime start = LocalDateTime.of(2026, 12, 21, 9, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 21, 11, 0);

        Reservation saved = service.book("LAB-1", "220316017", start, end);
        assertEquals("LAB-1", saved.getRoomName());
    }

    @Test
    void rejectsLabBookingBeforeWeekdayOpening() {
        ReservationService service = new ReservationService(repository);
        // Monday 2026-12-21, 08:30-10:00 (valid for study room, invalid for lab)
        LocalDateTime start = LocalDateTime.of(2026, 12, 21, 8, 30);
        LocalDateTime end = LocalDateTime.of(2026, 12, 21, 10, 0);

        assertThrows(IllegalArgumentException.class,
            () -> service.book("LAB-1", "220316017", start, end));
    }

    @Test
    void rejectsLabBookingAfterWeekdayClosing() {
        ReservationService service = new ReservationService(repository);
        // Monday 2026-12-21, 17:30-18:30
        LocalDateTime start = LocalDateTime.of(2026, 12, 21, 17, 30);
        LocalDateTime end = LocalDateTime.of(2026, 12, 21, 18, 30);

        assertThrows(IllegalArgumentException.class,
            () -> service.book("LAB-1", "220316017", start, end));
    }

    @Test
    void rejectsLabBookingOnSaturday() {
        ReservationService service = new ReservationService(repository);
        // Saturday 2026-12-19, 10:00-12:00 (valid for study room, invalid for lab)
        LocalDateTime start = LocalDateTime.of(2026, 12, 19, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 19, 12, 0);

        assertThrows(IllegalArgumentException.class,
            () -> service.book("LAB-1", "220316017", start, end));
    }
}
