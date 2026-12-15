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

    @Test
    void rejectsBookingBeforeOpeningHours() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime earlyStart = LocalDateTime.of(2026, 12, 10, 7, 30); // Thursday 07:30
        LocalDateTime earlyEnd = LocalDateTime.of(2026, 12, 10, 9, 0);
        assertThrows(IllegalArgumentException.class,
            () -> service.book("A101", "S1", earlyStart, earlyEnd));
        assertEquals(0, service.getAll().size());
    }

    @Test
    void rejectsBookingAfterClosingHours() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime lateStart = LocalDateTime.of(2026, 12, 10, 21, 0); // Thursday 21:00 - 23:00
        LocalDateTime lateEnd = LocalDateTime.of(2026, 12, 10, 23, 0);
        assertThrows(IllegalArgumentException.class,
            () -> service.book("A101", "S1", lateStart, lateEnd));
        assertEquals(0, service.getAll().size());
    }

    @Test
    void rejectsBookingOnSundayWhenClosed() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime sundayStart = LocalDateTime.of(2026, 12, 13, 10, 0); // Sunday 10:00 - 11:00
        LocalDateTime sundayEnd = LocalDateTime.of(2026, 12, 13, 11, 0);
        assertThrows(IllegalArgumentException.class,
            () -> service.book("A101", "S1", sundayStart, sundayEnd));
        assertEquals(0, service.getAll().size());
    }

    @Test
    void acceptsBookingOnSaturdayWithinOperatingHours() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime satStart = LocalDateTime.of(2026, 12, 12, 9, 0); // Saturday 09:00 - 11:00
        LocalDateTime satEnd = LocalDateTime.of(2026, 12, 12, 11, 0);
        Reservation r = service.book("A101", "S1", satStart, satEnd);
        assertEquals("A101", r.getRoomName());
        assertEquals(1, service.getAll().size());
    }

    @Test
    void acceptsBookingAtExactOpeningTime() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime exactOpenStart = LocalDateTime.of(2026, 12, 10, 8, 30); // Thursday 08:30
        LocalDateTime exactOpenEnd = LocalDateTime.of(2026, 12, 10, 10, 0);
        Reservation r = service.book("A101", "S1", exactOpenStart, exactOpenEnd);
        assertEquals("A101", r.getRoomName());
        assertEquals(1, service.getAll().size());
    }

    @Test
    void acceptsBookingUntilExactClosingTime() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime exactCloseStart = LocalDateTime.of(2026, 12, 10, 20, 30); // Thursday 20:30 - 22:00
        LocalDateTime exactCloseEnd = LocalDateTime.of(2026, 12, 10, 22, 0);
        Reservation r = service.book("A101", "S1", exactCloseStart, exactCloseEnd);
        assertEquals("A101", r.getRoomName());
        assertEquals(1, service.getAll().size());
    }

    @Test
    void acceptsExactly120MinutesDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 15, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 15, 12, 0);

        ReservationService service = new ReservationService(repository);
        Reservation saved = service.book("ROOM-1", "S101", start, end);

        assertNotNull(saved);
    }

    @Test
    void rejectsDurationExceeding120Minutes() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 15, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 15, 12, 1);

        ReservationService service = new ReservationService(repository);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.book("ROOM-1", "S101", start, end)
        );
    }

    @Test
    void allowsAdjacentBackToBackBookingsInSameRoom() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime firstStart = LocalDateTime.of(2026, 12, 10, 10, 0);
        LocalDateTime boundary = LocalDateTime.of(2026, 12, 10, 12, 0);
        LocalDateTime secondEnd = LocalDateTime.of(2026, 12, 10, 14, 0);

        Reservation first = service.book("A101", "S1", firstStart, boundary);
        Reservation second = service.book("A101", "S2", boundary, secondEnd);

        assertNotNull(first.getId());
        assertNotNull(second.getId());
        assertEquals(2, service.getAll().size());
    }

    @Test
    void rejectsReservationSpanningAcrossMidnightToNextDay() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime crossDayStart = LocalDateTime.of(2026, 12, 10, 21, 0);
        LocalDateTime crossDayEnd = LocalDateTime.of(2026, 12, 11, 1, 0);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.book("A101", "S1", crossDayStart, crossDayEnd)
        );
        assertEquals(0, service.getAll().size());
    }

    @Test
    void rejectsBookingEndingAtMidnightNextDay() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime lateStart = LocalDateTime.of(2026, 12, 10, 22, 30);
        LocalDateTime midnightNextDay = LocalDateTime.of(2026, 12, 11, 0, 0);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.book("A101", "S1", lateStart, midnightNextDay)
        );
        assertEquals(0, service.getAll().size());
    }

    @Test
    void allowsAdjacentPrecedingBookingInSameRoom() {
        ReservationService service = new ReservationService(repository);
        LocalDateTime laterStart = LocalDateTime.of(2026, 12, 10, 12, 0);
        LocalDateTime laterEnd = LocalDateTime.of(2026, 12, 10, 14, 0);
        LocalDateTime earlierStart = LocalDateTime.of(2026, 12, 10, 10, 0);

        Reservation second = service.book("A101", "S1", laterStart, laterEnd);
        Reservation first = service.book("A101", "S2", earlierStart, laterStart);

        assertNotNull(second.getId());
        assertNotNull(first.getId());
        assertEquals(2, service.getAll().size());
    }

    @Test
    void rejectsNullStartOrEndTime() {
        ReservationService service = new ReservationService(repository);

        assertThrows(
            IllegalArgumentException.class,
            () -> service.book("A101", "S1", null, end)
        );
        assertThrows(
            IllegalArgumentException.class,
            () -> service.book("A101", "S1", start, null)
        );
        assertEquals(0, service.getAll().size());
    }
}