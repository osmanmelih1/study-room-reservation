# Usage Scenarios, Acceptance Criteria, and Specifications: Study Room and Laboratory Reservation System

- **Project:** Study Room and Laboratory Reservation (`SRR`, Group 25)
- **Jira:** SRR-26
- **Date:** 2026-12-10
- **Context:** MCBU study rooms (`08:30–22:00` weekdays, `09:00–18:00` Saturday, closed Sunday) and supervised laboratories (`09:00–18:00` weekdays).

---

## 1. Usage Scenarios

### Scenario 1: Happy-Path Room Booking (201 Created)

- **Actor:** Student (`S1`)
- **Preconditions:** Room `A101` is available during weekday operating hours (`08:30–22:00`), and the requested duration is at most 120 minutes.
- **Main Flow:**
  1. Student `S1` submits a booking request for room `A101` from `2026-12-10T10:00` to `2026-12-10T11:00` (60 minutes).
  2. `ReservationService.book(...)` acquires the per-room lock for `A101`, validates the time range, operating hours, and duration (`<= 120` minutes), checks existing `ACTIVE` reservations for `A101`, and finds no overlap.
  3. The system creates a new `Reservation` with status `ACTIVE`, persists it via `ReservationRepository`, and releases the room lock.
- **Postconditions:** The reservation is stored in the database with status `ACTIVE` and returned with HTTP `201 Created` on `POST /api/reservations`.

### Scenario 2: Overlapping Active Reservation Rejected (409 Conflict)

- **Actor:** Student (`S2`)
- **Preconditions:** An `ACTIVE` reservation exists for room `A101` from `10:00` to `11:00` (`RC-01` / `SR-02`).
- **Main Flow:**
  1. Student `S2` requests room `A101` from `10:30` to `11:30` on the same day.
  2. `ReservationService.book(...)` checks `ACTIVE` reservations for `A101` and detects an interval overlap (`startA < endB && endA > startB`).
  3. The service throws `ReservationConflictException` without saving a duplicate booking.
- **Postconditions:** Only the original `ACTIVE` reservation remains in the system; `POST /api/reservations` responds with HTTP `409 Conflict`.

### Scenario 3: Adjacent Time Slots Allowed

- **Actor:** Student (`S2`)
- **Preconditions:** Room `A101` has an `ACTIVE` reservation from `10:00` to `11:00` (`SR-03`).
- **Main Flow:**
  1. Student `S2` requests room `A101` from `11:00` to `12:00` (60 minutes, starting at the exact end time of the prior reservation).
  2. `ReservationService.book(...)` verifies operating hours, confirms there is no overlap (`10:00 < 12:00 && 11:00 > 11:00` is false), and checks that duration is within 120 minutes.
  3. The new `Reservation` is saved with status `ACTIVE`.
- **Postconditions:** Both reservations (`10:00–11:00` and `11:00–12:00`) exist as `ACTIVE` entries for room `A101`.

### Scenario 4: Maximum 120-Minute Duration Boundary (`RC-03` / `SRR-24`)

- **Actor:** Student (`S1`)
- **Preconditions:** Room `A101` is free during the requested slot within operating hours.
- **Main Flow (Exact 120 Minutes — Accepted):**
  1. Student `S1` requests `10:00` to `12:00` (120 minutes).
  2. Duration check passes (`120 <= 120`), and the reservation is saved with status `ACTIVE`.
- **Alternative Flow (121 Minutes — Rejected):**
  1. Student `S1` requests `10:00` to `12:01` (121 minutes).
  2. Duration check (`> 120` minutes) triggers `IllegalArgumentException`, and nothing is persisted.
- **Postconditions:** Reservations up to and including 120 minutes succeed; durations over 120 minutes are rejected.

### Scenario 5: Cancellation and Rebooking the Same Slot (`CR-2` / `SR-10`)

- **Actor:** Student (`S1`) followed by Student (`S2`)
- **Preconditions:** Student `S1` holds an `ACTIVE` reservation for room `A101` from `10:00` to `11:00`.
- **Main Flow:**
  1. Student `S1` cancels the reservation via `ReservationService.cancel(id)`.
  2. The reservation status transitions from `ACTIVE` to `CANCELLED` while remaining in storage for audit/overview (`CR-2`).
  3. Student `S2` books `A101` for the same `10:00–11:00` slot; overlap validation ignores `CANCELLED` reservations.
- **Postconditions:** `S1`'s reservation remains recorded as `CANCELLED`, and `S2`'s reservation is saved as `ACTIVE`.

### Scenario 6: Operating Hours Enforced & Weekly Quota Deferred (`CR-1`)

- **Actor:** Student (`S1`)
- **Preconditions:** Operating hours are actively enforced (`08:30–22:00` weekdays, `09:00–18:00` Saturday, closed Sunday), whereas the weekly 3-booking quota (`CR-1`) is deferred from MVP per `Survey-01` and `change-log.md`.
- **Main Flow:**
  1. Requests outside active operating hours (e.g., Sunday or outside opening/closing boundaries) are rejected with `IllegalArgumentException`.
  2. A student booking within operating hours and `<= 120` minutes succeeds without being blocked by a weekly booking quota in the MVP (`CR-1` deferred).
- **Postconditions:** Operating hour boundaries are enforced in MVP; weekly quota enforcement remains deferred.

### Scenario 7: Concurrent Booking Attempts on the Same Room (`NFR-02` / `ADR-002`)

- **Actor:** Multiple concurrent student requests (`10` threads)
- **Preconditions:** Room `A101` has no prior reservation for `10:00–11:00`.
- **Main Flow:**
  1. Ten threads attempt to book room `A101` for `10:00–11:00` simultaneously.
  2. The per-room `ReentrantLock` in `ReservationService.book(...)` serializes validation, conflict checking, and save operations for room `A101`.
  3. One thread succeeds and saves the `ACTIVE` reservation; the remaining nine encounter `ReservationConflictException`.
- **Postconditions:** Exactly 1 `ACTIVE` reservation is created and 9 requests fail with conflict (`NFR-02` satisfied).

---

## 2. Acceptance Criteria

- **AC-01 (Valid Reservation Creation):** Given a valid room name, student ID, and a time interval within operating hours with duration `1..120` minutes and no overlapping `ACTIVE` reservation, when `POST /api/reservations` is submitted, then the system saves the reservation with status `ACTIVE` and returns HTTP `201 Created`.
- **AC-02 (Invalid Time Range Rejection):** Given `start == null`, `end == null`, or `!end.isAfter(start)`, when `book(...)` is called, then the system throws `IllegalArgumentException` (HTTP `400 Bad Request`) and saves no record.
- **AC-03 (Operating Hours Enforcement):** Given a reservation request on Sunday, spanning multiple days, or outside `08:30–22:00` (Mon–Fri) or `09:00–18:00` (Sat), when `book(...)` is called, then the system throws `IllegalArgumentException` (HTTP `400 Bad Request`) and saves no record.
- **AC-04 (120-Minute Maximum Duration):** Given a reservation duration greater than `120` minutes (`Duration.between(start, end).toMinutes() > 120`), when `book(...)` is called, then the system throws `IllegalArgumentException` (HTTP `400 Bad Request`), whereas a duration of exactly `120` minutes is accepted.
- **AC-05 (Active Overlap Conflict Prevention):** Given an existing `ACTIVE` reservation on the same room where `existing.overlapsWith(requested)` is true, when `book(...)` is called, then the system throws `ReservationConflictException` (HTTP `409 Conflict`) and preserves only the original `ACTIVE` reservation.
- **AC-06 (Cancellation & Rebooking):** Given an `ACTIVE` reservation ID, when `cancel(id)` is called, then the record transitions to `CANCELLED` (remaining persisted for audit) and the same time slot can subsequently be booked by another request; if `id` does not exist, `ReservationNotFoundException` (HTTP `404 Not Found`) is thrown.
- **AC-07 (Thread-Safe Per-Room Concurrency):** Given simultaneous booking requests for the same room and overlapping slot, when executed concurrently, then per-room `ReentrantLock` serialization ensures at most one `ACTIVE` reservation is persisted.

---

## 3. Form-Based Specifications

### SPEC-01: Create Room Reservation (`ReservationService.book`)

| Field | Specification |
| :--- | :--- |
| **Identifier & Name** | `SPEC-01` — Create Room Reservation |
| **Related Requirements** | `FR-01`, `FR-02`, `RC-01`, `RC-03`, `NFR-02` |
| **Inputs** | `roomName` (`String`), `studentId` (`String`), `start` (`LocalDateTime`), `end` (`LocalDateTime`) |
| **Preconditions** | `roomName` and `studentId` are provided; database repository is available. |
| **Processing & Rules** | 1. Acquire `ReentrantLock` for `roomName`.<br>2. Verify `start != null`, `end != null`, and `end.isAfter(start)`.<br>3. Verify single-day interval within active operating hours (`Mon–Fri 08:30–22:00`, `Sat 09:00–18:00`, `Sun closed`).<br>4. Verify `Duration.between(start, end).toMinutes() <= 120`.<br>5. Query `repository.findByRoomName(roomName)` and verify no `ACTIVE` reservation overlaps (`startA < endB && endA > startB`).<br>6. Persist `Reservation` with `ReservationStatus.ACTIVE` and release lock. |
| **Outputs** | Persisted `Reservation` entity (`ACTIVE`) / HTTP `201 Created`. |
| **Exceptions** | `IllegalArgumentException` (HTTP `400`) on invalid range, outside operating hours, or duration `> 120` min; `ReservationConflictException` (HTTP `409`) on overlapping `ACTIVE` booking. |

### SPEC-02: Cancel Active Reservation (`ReservationService.cancel`)

| Field | Specification |
| :--- | :--- |
| **Identifier & Name** | `SPEC-02` — Cancel Active Reservation |
| **Related Requirements** | `FR-04`, `CR-2` |
| **Inputs** | `id` (`Long` — reservation identifier) |
| **Preconditions** | A reservation record with primary key `id` exists in `ReservationRepository`. |
| **Processing & Rules** | 1. Look up reservation via `repository.findById(id)`.<br>2. If absent, throw `ReservationNotFoundException`.<br>3. Invoke `reservation.cancel()` to set status to `ReservationStatus.CANCELLED` without deleting the row.<br>4. Persist updated entity via `repository.save(reservation)`. |
| **Outputs** | Updated `Reservation` entity with status `CANCELLED` / HTTP `204 No Content`. |
| **Exceptions** | `ReservationNotFoundException` (HTTP `404`) when no reservation matches `id`. |

---

## 4. Decision Table

### DT-01: Booking Request Acceptance / Rejection (`ReservationService.book`)

| Condition / Action | R1 | R2 | R3 | R4 | R5 | R6 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **C1: Valid time range (`start < end`)** | No | Yes | Yes | Yes | Yes | Yes |
| **C2: Within operating hours** | — | No | Yes | Yes | Yes | Yes |
| **C3: Duration `<= 120` minutes** | — | — | No | Yes | Yes | Yes |
| **C4: No overlapping `ACTIVE` reservation** | — | — | — | No | Yes (prior `CANCELLED`) | Yes (slot empty) |
| **A1: Save `ACTIVE` reservation (`201 Created`)** | | | | | X | X |
| **A2: Reject with `IllegalArgumentException` (`400`)** | X | X | X | | | |
| **A3: Reject with `ReservationConflictException` (`409`)** | | | | X | | |
## Acceptance Test Traceability (SRR-48)

| Scenario | Acceptance Criterion | Test Method | Expected Result |
|---|---|---|---|
| Scenario 1 | `AC-01` | `AcceptanceScenariosTest#scenario1_AC01_happyPathBookingReturns201AndAppearsInList` | `201 Created`, saved as `ACTIVE` in `GET /api/reservations` |
| Scenario 2 | `AC-05` | `AcceptanceScenariosTest#scenario2_AC05_overlappingActiveBookingReturns409Conflict` | `409 Conflict`, original booking preserved |
| Scenario 6 | `AC-03` | `AcceptanceScenariosTest#scenario6_AC03_bookingOutsideOperatingHoursReturns400BadRequest` | `400 Bad Request`, nothing persisted |