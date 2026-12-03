package com.group25.reservation;

import java.time.LocalDateTime;

public class Reservation {
    private final String roomName;
    private final String studentId;
    private final LocalDateTime start;
    private final LocalDateTime end;

    public Reservation(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        this.roomName = roomName;
        this.studentId = studentId;
        this.start = start;
        this.end = end;
    }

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