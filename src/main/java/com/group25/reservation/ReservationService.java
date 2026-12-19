package com.group25.reservation;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {
    private static final LocalTime WEEKDAY_OPEN = LocalTime.of(8, 30);
    private static final LocalTime WEEKDAY_CLOSE = LocalTime.of(22, 0);
    private static final LocalTime SATURDAY_OPEN = LocalTime.of(9, 0);
    private static final LocalTime SATURDAY_CLOSE = LocalTime.of(18, 0);
    private static final LocalTime LAB_WEEKDAY_OPEN = LocalTime.of(9, 0);
    private static final LocalTime LAB_WEEKDAY_CLOSE = LocalTime.of(18, 0);
    private static final long MAX_DURATION_MINUTES = 120;
    private static final long MIN_STUDENT_CANCEL_NOTICE_MINUTES = 15;

    private final ReservationRepository repository;
    private final Clock clock;
    // ADR-002: one lock per room, so the overlap check and the save run as one step.
    private final ConcurrentHashMap<String, ReentrantLock> roomLocks = new ConcurrentHashMap<>();

    @Autowired
    public ReservationService(ReservationRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public ReservationService(ReservationRepository repository) {
        this(repository, Clock.system(java.time.ZoneId.of("Europe/Istanbul")));
    }

    public Reservation book(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
        ReentrantLock lock = roomLocks.computeIfAbsent(roomName, name -> new ReentrantLock());
        lock.lock();
        try {
            validateOpeningHours(roomName, start, end);
            validateDuration(start, end);

            Reservation candidate = new Reservation(roomName, studentId, start, end);
            ensureRoomAvailable(roomName, candidate);
            return repository.save(candidate);
        } finally {
            lock.unlock();
        }
    }

    private void validateDuration(LocalDateTime start, LocalDateTime end) {
        if (Duration.between(start, end).toMinutes() > MAX_DURATION_MINUTES) {
            throw new IllegalArgumentException(
                "Reservation duration cannot exceed " + MAX_DURATION_MINUTES + " minutes"
            );
        }
    }

    private void ensureRoomAvailable(String roomName, Reservation candidate) {
        for (Reservation existing : repository.findByRoomName(roomName)) {
            if (existing.getStatus() == ReservationStatus.ACTIVE && existing.overlapsWith(candidate)) {
                throw new ReservationConflictException("Room " + roomName + " is already booked for this time");
            }
        }
    }

    private boolean isLabRoom(String roomName) {
        return roomName != null && roomName.toUpperCase(Locale.ROOT).contains("LAB");
    }

    private void validateOpeningHours(String roomName, LocalDateTime start, LocalDateTime end) {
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

        boolean isLab = isLabRoom(roomName);
        if (isLab && day == DayOfWeek.SATURDAY) {
            throw new IllegalArgumentException("Laboratories are closed on weekends");
        }

        LocalTime openTime = isLab ? LAB_WEEKDAY_OPEN : ((day == DayOfWeek.SATURDAY) ? SATURDAY_OPEN : WEEKDAY_OPEN);
        LocalTime closeTime = isLab ? LAB_WEEKDAY_CLOSE : ((day == DayOfWeek.SATURDAY) ? SATURDAY_CLOSE : WEEKDAY_CLOSE);

        LocalTime startTime = start.toLocalTime();
        LocalTime endTime = end.toLocalTime();

        if (startTime.isBefore(openTime) || endTime.isAfter(closeTime)) {
            throw new IllegalArgumentException("Reservation must be within opening hours (" + openTime + " - " + closeTime + ")");
        }
    }

    public List<Reservation> getAll() {
        return repository.findAll();
    }

    public List<Reservation> findReservations(LocalDate date, String room, ReservationStatus status) {
        return repository.findAll().stream()
            .filter(r -> date == null || r.getStart().toLocalDate().equals(date))
            .filter(r -> room == null || room.isBlank() || r.getRoomName().equalsIgnoreCase(room.trim()))
            .filter(r -> status == null || r.getStatus() == status)
            .toList();
    }

    // Convenience overload for internal/legacy callers; defaults to ADMIN role with no student restriction.
    public void cancel(Long id) {
        cancel(id, "ADMIN", null);
    }

    public void cancel(Long id, String roleHeader, String studentIdHeader) {
        Reservation reservation = repository.findById(id)
            .orElseThrow(() -> new ReservationNotFoundException("Reservation not found with id: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ReservationAlreadyCancelledException("Reservation is already cancelled: " + id);
        }

        String role = (roleHeader == null || roleHeader.isBlank())
            ? "STUDENT"
            : roleHeader.trim().toUpperCase(Locale.ROOT);

        if ("STUDENT".equals(role)) {
            if (studentIdHeader == null || studentIdHeader.isBlank()
                    || !studentIdHeader.trim().equals(reservation.getStudentId())) {
                throw new ReservationForbiddenException("Students can only cancel their own reservations");
            }
            LocalDateTime now = LocalDateTime.now(clock);
            Duration untilStart = Duration.between(now, reservation.getStart());
            if (untilStart.compareTo(Duration.ofMinutes(MIN_STUDENT_CANCEL_NOTICE_MINUTES)) < 0) {
                throw new ReservationForbiddenException(
                    "Students must cancel at least " + MIN_STUDENT_CANCEL_NOTICE_MINUTES + " minutes before start time"
                );
            }
        } else if (!"ADMIN".equals(role)) {
            throw new IllegalArgumentException("Invalid user role: " + roleHeader);
        }

        reservation.cancel();
        repository.save(reservation);
    }
}
