package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class AppTest {
    @Test
    void appNameIsCorrect() {
        assertEquals("Study Room Reservation", App.name());
    }
}