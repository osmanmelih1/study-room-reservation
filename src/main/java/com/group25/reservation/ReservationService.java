package com.group25.reservation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();

    public Reservation book(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
        Reservation r = new Reservation(roomName, studentId, start, end);
        reservations.add(r);
        return r;
    }

    public List<Reservation> getAll() {
        return List.copyOf(reservations);
    }
}