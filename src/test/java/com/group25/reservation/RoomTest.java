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
        @Test
    void rejectsZeroOrNegativeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new Room("A101", 0));
        assertThrows(IllegalArgumentException.class, () -> new Room("A101", -2));
    }
        @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Room("", 4));
        assertThrows(IllegalArgumentException.class, () -> new Room(null, 4));
    }
}