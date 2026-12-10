package com.group25.reservation;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {
    private static final LocalTime WEEKDAY_OPEN = LocalTime.of(8, 30);
    private static final LocalTime WEEKDAY_CLOSE = LocalTime.of(22, 0);
    private static final LocalTime SATURDAY_OPEN = LocalTime.of(9, 0);
    private static final LocalTime SATURDAY_CLOSE = LocalTime.of(18, 0);

    private final ReservationRepository repository;
    // ADR-002: one lock per room, so the overlap check and the save run as one step.
    private final ConcurrentHashMap<String, ReentrantLock> roomLocks = new ConcurrentHashMap<>();

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public Reservation book(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
<<<<<<< HEAD
        validateOpeningHours(start, end);

        Reservation r = new Reservation(roomName, studentId, start, end);
        for (Reservation existing : repository.findByRoomName(roomName)) {
            if (existing.overlapsWith(r)) {
                throw new ReservationConflictException("Room " + roomName + " is already booked for this time");
=======
        ReentrantLock lock = roomLocks.computeIfAbsent(roomName, name -> new ReentrantLock());
        lock.lock();
        try {
            Reservation r = new Reservation(roomName, studentId, start, end);
            for (Reservation existing : repository.findByRoomName(roomName)) {
                if (existing.getStatus() == ReservationStatus.ACTIVE && existing.overlapsWith(r)) {
                    throw new ReservationConflictException("Room " + roomName + " is already booked for this time");
                }
>>>>>>> origin/main
            }
            return repository.save(r);
        } finally {
            lock.unlock();
        }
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
        return repository.findAll();
    }

    public void cancel(Long id) {
        Reservation reservation = repository.findById(id)
            .orElseThrow(() -> new ReservationNotFoundException("Reservation not found with id: " + id));
        reservation.cancel();
        repository.save(reservation);
    }
}