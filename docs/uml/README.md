# UML Diagrams

## Use Case Diagram (`use-case.puml` / `use-case.png`)
![Use Case Diagram](use-case.png)

This initial use case diagram defines the system boundary and primary interactions for the **Study Room Reservation System** (based on the project brief and initial scope in `docs/proposal.md`):

- **Actors:** `Student` (books and manages their own reservations) and `Library/Lab Administrator` (manages rooms/labs, oversees all reservations, and can cancel any reservation). Actor names will be cross-checked once the stakeholder table (`SRR-7`) is finalized.
- **Core Use Cases:** Viewing room/lab availability, making a reservation (which includes automated conflict and rule checks via `<<include>>`), cancelling reservations, managing room/lab resources, and viewing all reservations.
- **Out of Scope (Deferred):** External calendar synchronization, recurring bookings, and automated notification services are excluded from the system boundary.

---

## Booking Sequence Diagram (`sequence-booking.puml` / `sequence-booking.png`)
![Booking Sequence Diagram](sequence-booking.png)

Illustrates the runtime flow for creating a reservation (`POST /api/reservations` with `roomName`, `studentId`, `start`, and `end`), covering both the normal path (`201 Created`) and the conflict failure path (`409 Conflict` via `ReservationConflictException`).

## Listing Sequence Diagram (`sequence-listing.puml` / `sequence-listing.png`)
![Listing Sequence Diagram](sequence-listing.png)

Illustrates the runtime flow for retrieving reservations (`GET /api/reservations`), where `ReservationController` invokes `ReservationService.getAll()` and `ReservationRepository.findAll()` to return `200 OK` with a JSON array.