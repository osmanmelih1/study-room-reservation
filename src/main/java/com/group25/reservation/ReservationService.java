package com.group25.reservation;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {
    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public Reservation book(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
        Reservation r = new Reservation(roomName, studentId, start, end);
        for (Reservation existing : repository.findByRoomName(roomName)) {
            if (existing.getStatus() == ReservationStatus.ACTIVE && existing.overlapsWith(r)) {
                throw new ReservationConflictException("Room " + roomName + " is already booked for this time");
            }
        }
        return repository.save(r);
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