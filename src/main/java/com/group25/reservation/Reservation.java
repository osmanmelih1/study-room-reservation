package com.group25.reservation;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Reservation {
    @Id
    @GeneratedValue
    private Long id;

    private String roomName;
    private String studentId;
    @Column(name = "start_time")
    private LocalDateTime start;
    @Column(name = "end_time")
    private LocalDateTime end;

    protected Reservation() {
        // JPA needs an empty constructor
    }

    public Reservation(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        this.roomName = roomName;
        this.studentId = studentId;
        this.start = start;
        this.end = end;
    }

    public Long getId() { return id; }
    public String getRoomName() { return roomName; }
    public String getStudentId() { return studentId; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }

    public boolean overlapsWith(Reservation other) {
        return roomName.equals(other.roomName)
            && start.isBefore(other.end)
            && other.start.isBefore(end);
    }
}