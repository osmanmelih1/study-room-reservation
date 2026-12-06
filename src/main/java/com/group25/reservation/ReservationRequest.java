package com.group25.reservation;

import java.time.LocalDateTime;

public record ReservationRequest(String roomName, String studentId, LocalDateTime start, LocalDateTime end) {
}