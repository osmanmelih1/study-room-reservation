package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class ReservationRepositoryTest {
    @Autowired
    private ReservationRepository repository;

    @Test
    void savesAndFindsReservationsByRoom() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
        repository.save(new Reservation("A101", "S1", start, start.plusHours(2)));
        repository.save(new Reservation("B202", "S2", start, start.plusHours(2)));
        assertEquals(1, repository.findByRoomName("A101").size());
    }
}