# Usage Scenarios: Study Room and Laboratory Reservation System

- **Project:** Study Room and Laboratory Reservation (`SRR`, Group 25)
- **Jira:** SRR-26
- **Date:** 2026-12-10
- **Context:** MCBU study rooms (`08:30–22:00` weekdays, `09:00–18:00` Saturday, closed Sunday) and supervised laboratories (`09:00–18:00` weekdays).

---

## Scenario 1: Happy-Path Room Booking (201 Created)

- **Actor:** Student (`S1`)
- **Preconditions:** Room `A101` is available during weekday operating hours (`08:30–22:00`), and the requested duration is at most 120 minutes.
- **Main Flow:**
  1. Student `S1` submits a booking request for room `A101` from `2026-12-10T10:00` to `2026-12-10T11:00` (60 minutes).
  2. `ReservationService.book(...)` acquires the per-room lock for `A101`, validates the time range and duration (`<= 120` minutes), checks existing `ACTIVE` reservations for `A101`, and finds no overlap.
  3. The system creates a new `Reservation` with status `ACTIVE`, persists it via `ReservationRepository`, and releases the room lock.
- **Postconditions:** The reservation is stored in the database with status `ACTIVE` and returned with HTTP `201 Created` on `POST /api/reservations`.

---

## Scenario 2: Overlapping Active Reservation Rejected (409 Conflict)

- **Actor:** Student (`S2`)
- **Preconditions:** An `ACTIVE` reservation exists for room `A101` from `10:00` to `11:00` (`RC-01` / `SR-02`).
- **Main Flow:**
  1. Student `S2` requests room `A101` from `10:30` to `11:30` on the same day.
  2. `ReservationService.book(...)` checks `ACTIVE` reservations for `A101` and detects an interval overlap (`startA < endB && endA > startB`).
  3. The service throws `ReservationConflictException` without saving a duplicate booking.
- **Postconditions:** Only the original `ACTIVE` reservation remains in the system; `POST /api/reservations` responds with HTTP `409 Conflict`.

---

## Scenario 3: Adjacent Time Slots Allowed

- **Actor:** Student (`S2`)
- **Preconditions:** Room `A101` has an `ACTIVE` reservation from `10:00` to `11:00` (`SR-03`).
- **Main Flow:**
  1. Student `S2` requests room `A101` from `11:00` to `12:00` (60 minutes, starting at the exact end time of the prior reservation).
  2. `ReservationService.book(...)` verifies there is no overlap (`10:00 < 12:00 && 11:00 > 11:00` is false) and duration is within 120 minutes.
  3. The new `Reservation` is saved with status `ACTIVE`.
- **Postconditions:** Both reservations (`10:00–11:00` and `11:00–12:00`) exist as `ACTIVE` entries for room `A101`.

---

## Scenario 4: Maximum 120-Minute Duration Boundary (`RC-03` / `SRR-24`)

- **Actor:** Student (`S1`)
- **Preconditions:** Room `A101` is free during the requested slot.
- **Main Flow (Exact 120 Minutes — Accepted):**
  1. Student `S1` requests `10:00` to `12:00` (120 minutes).
  2. Duration check passes (`120 <= 120`), and the reservation is saved with status `ACTIVE`.
- **Alternative Flow (121 Minutes — Rejected):**
  1. Student `S1` requests `10:00` to `12:01` (121 minutes).
  2. Duration check (`> 120` minutes) triggers `IllegalArgumentException`, and nothing is persisted.
- **Postconditions:** Reservations up to and including 120 minutes succeed; durations over 120 minutes are rejected.

---

## Scenario 5: Cancellation and Rebooking the Same Slot (`CR-2` / `SR-10`)

- **Actor:** Student (`S1`) followed by Student (`S2`)
- **Preconditions:** Student `S1` holds an `ACTIVE` reservation for room `A101` from `10:00` to `11:00`.
- **Main Flow:**
  1. Student `S1` cancels the reservation via `ReservationService.cancel(id)`.
  2. The reservation status transitions from `ACTIVE` to `CANCELLED` while remaining in storage for audit/overview (`CR-2`).
  3. Student `S2` books `A101` for the same `10:00–11:00` slot; overlap validation ignores `CANCELLED` reservations.
- **Postconditions:** `S1`'s reservation remains recorded as `CANCELLED`, and `S2`'s reservation is saved as `ACTIVE`.

---

## Scenario 6: Operating Hours & Weekly Quota Deferred (`CR-1`)

- **Actor:** Student (`S1`)
- **Preconditions:** Operating hours rules apply (`08:30–22:00` weekdays, `09:00–18:00` Saturday, closed Sunday), and weekly booking cap `CR-1` is deferred from MVP per `Survey-01` and `change-log.md`.
- **Main Flow:**
  1. Requests outside operating hours (e.g., Sunday or after closing) are rejected (`IllegalArgumentException`).
  2. A student booking within operating hours and `<= 120` minutes is not blocked by a weekly 3-booking cap in the MVP (`CR-1` out of scope).
- **Postconditions:** Operating hour boundaries are enforced without applying the deferred weekly quota rule.

---

## Scenario 7: Concurrent Booking Attempts on the Same Room (`NFR-02` / `ADR-002`)

- **Actor:** Multiple concurrent student requests (`10` threads)
- **Preconditions:** Room `A101` has no prior reservation for `10:00–11:00`.
- **Main Flow:**
  1. Ten threads attempt to book room `A101` for `10:00–11:00` simultaneously.
  2. The per-room `ReentrantLock` in `ReservationService.book(...)` serializes check-and-save operations for room `A101`.
  3. One thread succeeds and saves the `ACTIVE` reservation; the remaining nine encounter `ReservationConflictException`.
- **Postconditions:** Exactly 1 `ACTIVE` reservation is created and 9 requests fail with conflict (`NFR-02` satisfied).