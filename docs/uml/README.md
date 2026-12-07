# UML Diagrams

## Use Case Diagram (`use-case.puml` / `use-case.png`)
![Use Case Diagram](use-case.png)

This initial use case diagram defines the system boundary and primary interactions for the **Study Room Reservation System** (based on the project brief and initial scope in `docs/proposal.md`):

- **Actors:** `Student` (books and manages their own reservations) and `Library/Lab Administrator` (manages rooms/labs, oversees all reservations, and can cancel any reservation). Actor names will be cross-checked once the stakeholder table (`SRR-7`) is finalized.
- **Core Use Cases:** Viewing room/lab availability, making a reservation (which includes automated conflict and rule checks via `<<include>>`), cancelling reservations, managing room/lab resources, and viewing all reservations.
- **Out of Scope (Deferred):** External calendar synchronization, recurring bookings, and automated notification services are excluded from the system boundary.

---

## Core Domain Class Diagram (`class-diagram.puml` / `class-diagram.png`)
![Core Domain Class Diagram](class-diagram.png)

Models the core domain entities, enumerations, attributes, and multiplicities for the **Study Room Reservation System**:

- **Entities & Enumerations:** `Resource` (with `ResourceType`: `ROOM`, `LAB`), `Reservation` (with `ReservationStatus`: `ACTIVE`, `CANCELLED`, `COMPLETED`), and `User` (with `Role`: `STUDENT`, `ADMIN`).
- **Multiplicities:** One `Resource` hosts `0..*` `Reservation` records, and one `User` owns `0..*` `Reservation` records.
- **Codebase Alignment:** `Resource` generalizes the initial `Room` entity in `src/main/java/com/group25/reservation/Room.java` so both study rooms and laboratories share a single domain model.

---

## Reservation Lifecycle State Diagram (`state-reservation.puml` / `state-reservation.png`)
![Reservation Lifecycle State Diagram](state-reservation.png)

Illustrates the lifecycle states and transitions of a `Reservation`:

- **`ACTIVE`:** Entered immediately after a reservation request passes all validation and conflict checks; locks the requested time slot against overlapping bookings.
- **`CANCELLED`:** Reached when an `ACTIVE` reservation is cancelled by its owner (`Student`) or a `Library/Lab Administrator`, releasing the slot for future bookings.
- **`COMPLETED`:** Reached once the reservation's scheduled `endTime` has passed.
## Core Domain Class Diagram (`class-diagram.puml` / `class-diagram.png`)
![Core Domain Class Diagram](class-diagram.png)

Models the **target domain design** for the Study Room Reservation System, including entities (`Resource`, `Reservation`, `User`), enumerations (`ResourceType`, `ReservationStatus`, `Role`), attributes, and multiplicities (`1` to `0..*`):

- **Target Design vs. Current Codebase:** While the current MVP codebase implements `Room` and `Reservation` with `start` and `end` fields, `Resource` (`ROOM`/`LAB`), `User` (`STUDENT`/`ADMIN`), and `ReservationStatus` (`ACTIVE`/`CANCELLED`/`COMPLETED`) represent the target domain model planned for upcoming iterations.
- **Multiplicities:** One `Resource` hosts `0..*` `Reservation` records, and one `User` owns `0..*` `Reservation` records.