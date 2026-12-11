package com.group25.reservation;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {

    private static final long MAX_DURATION_MINUTES = 120L;

    private final ReservationRepository repository;
    private final ConcurrentHashMap<String, ReentrantLock> roomLocks = new ConcurrentHashMap<>();

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public Reservation book(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
        ReentrantLock lock = roomLocks.computeIfAbsent(roomName, k -> new ReentrantLock());
        lock.lock();
        try {
            if (start == null || end == null || !end.isAfter(start)) {
                throw new IllegalArgumentException("Invalid reservation time range");
            }
            validateOperatingHours(start, end);
            if (Duration.between(start, end).toMinutes() > MAX_DURATION_MINUTES) {
                throw new IllegalArgumentException("Reservation duration cannot exceed 120 minutes");
            }

            Reservation r = new Reservation(roomName, studentId, start, end);
            for (Reservation existing : repository.findByRoomName(roomName)) {
                if (existing.getStatus() == ReservationStatus.ACTIVE && existing.overlapsWith(r)) {
                    throw new ReservationConflictException(
                            "Room " + roomName + " is already booked for that time slot");
                }
            }
            return repository.save(r);
        } finally {
            lock.unlock();
        }
    }

    private void validateOperatingHours(LocalDateTime start, LocalDateTime end) {
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new IllegalArgumentException("Reservation must start and end on the same day");
        }

        switch (start.getDayOfWeek()) {
            case SUNDAY -> throw new IllegalArgumentException("Reservations are not allowed on Sunday");
            case SATURDAY -> validateTimeWindow(start, end, 9, 0, 18, 0);
            default -> validateTimeWindow(start, end, 8, 30, 22, 0);
        }
    }

    private void validateTimeWindow(
            LocalDateTime start,
            LocalDateTime end,
            int openHour,
            int openMinute,
            int closeHour,
            int closeMinute) {
        LocalDateTime openingTime = start.toLocalDate().atTime(openHour, openMinute);
        LocalDateTime closingTime = start.toLocalDate().atTime(closeHour, closeMinute);

        if (start.isBefore(openingTime) || end.isAfter(closingTime)) {
            throw new IllegalArgumentException("Reservation is outside operating hours");
        }
    }

    public List<Reservation> getAll() {
        return repository.findAll();
    }

    public Reservation cancel(Long id) {
        Reservation reservation = repository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found: " + id));
        reservation.cancel();
        return repository.save(reservation);
    }
}