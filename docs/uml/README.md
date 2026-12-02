# UML Diagrams

## Use Case Diagram (`use-case.puml` / `use-case.png`)
![Use Case Diagram](use-case.png)

This initial use case diagram defines the system boundary and primary interactions for the **Study Room Reservation System** (based on the project brief and initial scope in `docs/proposal.md`):

* **Actors:** `Student` (books and manages their own reservations) and `Library/Lab Administrator` (manages rooms/labs, oversees all reservations, and can cancel any reservation). Actor names will be cross-checked once the stakeholder table (`SRR-7`) is finalized.
* **Core Use Cases:** Viewing room/lab availability, making a reservation (which includes automated conflict and rule checks via `<<include>>`), cancelling reservations, managing room/lab resources, and viewing all reservations.
* **Out of Scope (Deferred):** External calendar synchronization, recurring bookings, and automated notification services are excluded from the system boundary.