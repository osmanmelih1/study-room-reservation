package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class RoomTest {
    @Test
    void createsRoomWithNameAndCapacity() {
        Room room = new Room("A101", 4);
        assertEquals("A101", room.getName());
        assertEquals(4, room.getCapacity());
    }
}