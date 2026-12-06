package com.group25.reservation;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationService {
    private static final LocalTime WEEKDAY_OPEN = LocalTime.of(8, 30);
    private static final LocalTime WEEKDAY_CLOSE = LocalTime.of(22, 0);
    private static final LocalTime SATURDAY_OPEN = LocalTime.of(9, 0);
    private static final LocalTime SATURDAY_CLOSE = LocalTime.of(18, 0);

    private final List<Reservation> reservations = new ArrayList<>();

    public Reservation book(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
        validateOpeningHours(start, end);

        Reservation r = new Reservation(roomName, studentId, start, end);
        for (Reservation existing : reservations) {
            if (existing.overlapsWith(r)) {
                throw new ReservationConflictException("Room " + roomName + " is already booked for this time");
            }
        }
        reservations.add(r);
        return r;
    }

    private void validateOpeningHours(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Invalid reservation time range");
        }
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new IllegalArgumentException("Reservation must start and end on the same day");
        }

        DayOfWeek day = start.getDayOfWeek();
        if (day == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Facility is closed on Sundays");
        }

        LocalTime openTime = (day == DayOfWeek.SATURDAY) ? SATURDAY_OPEN : WEEKDAY_OPEN;
        LocalTime closeTime = (day == DayOfWeek.SATURDAY) ? SATURDAY_CLOSE : WEEKDAY_CLOSE;

        LocalTime startTime = start.toLocalTime();
        LocalTime endTime = end.toLocalTime();

        if (startTime.isBefore(openTime) || endTime.isAfter(closeTime)) {
            throw new IllegalArgumentException("Reservation must be within opening hours (" + openTime + " - " + closeTime + ")");
        }
    }

    public List<Reservation> getAll() {
        return List.copyOf(reservations);
    }
}