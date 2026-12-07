package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class ReservationServiceTest {
    @Autowired
    private ReservationRepository repository;

    private final LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
    private final LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 0);

    @Test
    void booksReservationWhenRoomIsFree() {
        ReservationService service = new ReservationService(repository);
        Reservation r = service.book("A101", "S1", start, end);
        assertEquals("A101", r.getRoomName());
        assertEquals(ReservationStatus.ACTIVE, r.getStatus());
        assertEquals(1, service.getAll().size());
    }

    @Test
    void rejectsOverlappingBookingInSameRoom() {
        ReservationService service = new ReservationService(repository);
        service.book("A101", "S1", start, end);
        assertThrows(ReservationConflictException.class,
            () -> service.book("A101", "S2", start.plusHours(1), end.plusHours(1)));
        assertEquals(1, service.getAll().size());
    }

    @Test
    void cancelsExistingReservationByMarkingStatusCancelled() {
        ReservationService service = new ReservationService(repository);
        Reservation r = service.book("A101", "S1", start, end);
        service.cancel(r.getId());

        assertEquals(1, service.getAll().size());
        assertEquals(ReservationStatus.CANCELLED, service.getAll().get(0).getStatus());
    }

    @Test
    void throwsWhenCancellingNonExistentReservation() {
        ReservationService service = new ReservationService(repository);
        assertThrows(ReservationNotFoundException.class, () -> service.cancel(999L));
    }

    @Test
    void allowsRebookingSameSlotAfterCancellation() {
        ReservationService service = new ReservationService(repository);
        Reservation first = service.book("A101", "S1", start, end);
        service.cancel(first.getId());

        Reservation rebooked = service.book("A101", "S2", start, end);
        assertEquals("S2", rebooked.getStudentId());
        assertEquals(ReservationStatus.ACTIVE, rebooked.getStatus());
        assertEquals(2, service.getAll().size());
    }
}