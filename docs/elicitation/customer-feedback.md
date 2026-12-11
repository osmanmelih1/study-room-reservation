# Customer Feedback Session 01 — Current System Walkthrough & MVP Review

- **Date:** 2026-12-11
- **Mode:** Online walkthrough & structured feedback
- **Duration:** 15 min
- **Participants:** Computer Engineering Undergraduate Student, Manisa Celal Bayar University (End-User Stakeholder); Hayrunisa Öztürk (Facilitator & Note-taker)
- **Consent:** Verbal consent obtained from participant; anonymized role recorded without personal identifiers.

## System Increment Demonstrated / Explained

1. **Opening Hours Enforcement (`SRR-23`):** Study room bookings validated against campus schedule (`08:30–22:00` Monday–Friday, `09:00–18:00` Saturday, closed on Sunday).
2. **Maximum Duration Rule (`SRR-24`):** Single bookings capped at `120 minutes` (2 hours) to ensure fair student rotation.
3. **Concurrency & Conflict Prevention (`SRR-34`):** Per-room locking (`ReentrantLock`, `ADR-002`) rejecting overlapping `ACTIVE` bookings (`409 Conflict`) while permitting adjacent time slots (`10:00–11:00` followed by `11:00–12:00`).
4. **Reservation Lifecycle & Deployment (`SRR-29`, `SRR-35`):** `ACTIVE` and `CANCELLED` status tracking, H2 persistence, and containerized execution via Docker (`docker compose up --build`).
5. **Upcoming Web Booking UI (`SRR-20`):** Planned browser interface for viewing existing bookings and submitting new room reservations.

## Feedback Questions & Stakeholder Responses

### Q1. Do the current opening hours (`08:30–22:00` weekdays, `09:00–18:00` Saturday, closed Sunday) and the `120-minute` maximum duration meet your study needs?
- **Participant Feedback:** Yes, the `08:30–22:00` weekday window covers both between-lecture study breaks and evening project sessions, and the `120-minute` cap is fair so that no single group occupies a study room all day during exam weeks.

### Q2. Is immediate rejection of overlapping bookings (`409 Conflict`) while allowing adjacent slots (`10:00–11:00` and `11:00–12:00`) practical from a student perspective?
- **Participant Feedback:** Definitely; getting an immediate conflict error prevents two groups from showing up at the same room, and allowing back-to-back slots without artificial buffer gaps maximizes room availability throughout the day.

### Q3. What are the top 2 pieces of information or features you want to see first on the upcoming web booking page (`SRR-20`)?
- **Participant Feedback:** First, a clear list of currently booked time slots per room so I can see which hours are already taken before submitting; second, clear error messages explaining why a request failed (such as outside opening hours or time overlap).

### Q4. What do you see as missing or potentially difficult to use in the current system?
- **Participant Feedback:** Currently, students cannot cancel their own reservation directly through a web button or REST endpoint, and seeing a simple list of available room names on the booking form rather than typing room codes manually would prevent typos.

## Actionable Takeaways & Traceability

| ID | Observation / Feedback Point | Impact on Requirements / Implementation | Linked Issue / Artifact |
|---|---|---|---|
| FB-01 | Weekday `08:30–22:00`, Saturday `09:00–18:00`, and `120-minute` limit align well with student exam and project schedules. | Confirms existing opening hours (`SR-02`) and 120-minute duration limit (`SR-03`) as appropriate for MVP. | `SRR-23`, `SRR-24` |
| FB-02 | Immediate `409 Conflict` rejection and zero-buffer adjacent bookings (`10:00–11:00` / `11:00–12:00`) prevent double-booking disputes without wasting room hours. | Validates strict overlap rejection (`SR-01`) and zero-buffer adjacent slot behavior (`A-01`). | `SRR-34`, `ADR-002` |
| FB-03 | End-users prioritize seeing active booked time slots per room and receiving clear validation messages on the booking screen. | Prioritize an active reservations table and explicit `400`/`409` error feedback banners in the web UI. | `SRR-20` |
| FB-04 | Users need a self-service cancel action and predefined room selection options to avoid manual typing errors. | Include a room selector dropdown in `SRR-20` and wire up a cancel button once the REST cancel endpoint is merged. | `SRR-20`, Cancel REST Endpoint |