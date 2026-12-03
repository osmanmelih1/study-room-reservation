package com.group25.reservation;

public class Room {
    private final String name;
    private final int capacity;

    public Room(String name, int capacity) {
        if (name == null || name.isBlank()) {
         throw new IllegalArgumentException("Name must not be blank");
        }
        if (capacity <= 0) {
         throw new IllegalArgumentException("Capacity must be positive");
        }
        this.name = name;
        this.capacity = capacity;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }
}