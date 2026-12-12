package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class ReservationServiceTest {

    @Autowired
    private ReservationRepository repository;

    private ReservationService service;

    @BeforeEach
    void setUp() {
        service = new ReservationService(repository);
    }

    @Test
    void createsReservationWithRoomStudentAndTime() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 11, 0);

        Reservation saved = service.book("A101", "S1", start, end);

        assertEquals("A101", saved.getRoomName());
        assertEquals("S1", saved.getStudentId());
        assertEquals(start, saved.getStart());
        assertEquals(end, saved.getEnd());
        assertEquals(ReservationStatus.ACTIVE, saved.getStatus());
        assertEquals(1, service.getAll().size());
    }

    @Test
    void rejectsOverlappingActiveReservation() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 11, 0);
        service.book("A101", "S1", start, end);

        assertThrows(ReservationConflictException.class,
                () -> service.book("A101", "S2",
                        LocalDateTime.of(2026, 12, 10, 10, 30),
                        LocalDateTime.of(2026, 12, 10, 11, 30)));
    }

    @Test
    void cancelsReservationToCancelledStatus() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 11, 0);
        Reservation saved = service.book("A101", "S1", start, end);

        Reservation cancelled = service.cancel(saved.getId());

        assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());
        assertEquals(1, service.getAll().size());
    }

    @Test
    void throwsWhenCancellingNonExistentReservation() {
        assertThrows(ReservationNotFoundException.class,
                () -> service.cancel(999999L));
    }

    @Test
    void allowsRebookingSameSlotAfterCancellationAndKeepsTwoRecords() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 11, 0);
        Reservation first = service.book("A101", "S1", start, end);
        service.cancel(first.getId());

        Reservation rebooked = service.book("A101", "S2", start, end);

        assertEquals("S2", rebooked.getStudentId());
        assertEquals(ReservationStatus.ACTIVE, rebooked.getStatus());
        assertEquals(2, service.getAll().size());
    }

    @Test
    void acceptsReservationOfExact120Minutes() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 0);

        Reservation saved = service.book("A101", "S1", start, end);

        assertEquals("A101", saved.getRoomName());
        assertEquals(ReservationStatus.ACTIVE, saved.getStatus());
    }

    @Test
    void rejectsReservationExceeding120Minutes() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 1);

        assertThrows(IllegalArgumentException.class,
                () -> service.book("A101", "S1", start, end));
    }
}