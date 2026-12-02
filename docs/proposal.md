# Project Proposal: Study Room and Laboratory Reservation System

## 1. Team Members and Method
* **Team Members (Group 25):**
  * Osman Melih Karadağ – Team Lead
  * Hayrunisa Öztürk – Requirements Lead
  * Sema Nur Yağcı – Test Lead
  * İkranur Kara – UML/Design and Operations Lead
  *(Note: All members contribute to requirements, TDD, implementation, and code reviews as required by the project guidelines.)*
* **Method:** **Kanban** (configured in Jira under project key `SRR` with columns: `Backlog`, `Ready`, `In Progress`, `Review`, and `Done`; WIP limits: `In Progress` max 4, `Review` max 2).
* **Why Kanban Suits This Project:** Because our team of 4 started on December 1, 2026 within a compressed six-week window, Kanban avoids fixed-sprint planning overhead while enforcing flow visibility, strict WIP limits to prevent bottlenecks, and continuous integration of small work items.

## 2. Client Profile
* **Primary Client:** University Library or Laboratory Administrator (simulated/role-played client context; exact profile details TBD pending SRR-7 stakeholder analysis).
* **Operating Context:** Manages shared campus study rooms and laboratory spaces where students request time slots under institutional rules.

## 3. Problem and Expected Value
* **Problem:** Manual, ad-hoc, or uncoordinated room/lab booking leads to double-bookings, unclear room availability, unmanaged cancellations, and difficulty enforcing institutional limits (such as maximum session duration and operating hours).
* **Expected Value:** A reliable, rule-enforced reservation system that prevents conflicting bookings, provides transparent real-time availability, enforces administrative policies automatically, and gives administrators visibility and control over room usage.

## 4. System Boundary
* **In Scope:** Viewing room/lab availability, creating time-bounded reservations, enforcing scheduling and concurrency rules, cancelling eligible reservations, and an administrator view for managing spaces and policies.
* **Out of Scope / Excluded:** Physical door-lock/card-reader hardware integration, real university Single Sign-On (SSO) infrastructure (simulated/synthetic user roles will be used), and external payment processing.

## 5. Core Capabilities
1. **Availability Lookup:** Display available and occupied time slots for study rooms and laboratories on a given date.
2. **Reservation Creation:** Allow eligible users to book an available space within valid operating hours and duration limits.
3. **Conflict & Concurrency Control:** Reject overlapping time intervals while permitting adjacent intervals (e.g., 10:00–11:00 and 11:00–12:00), and safely handle simultaneous requests for the same slot.
4. **Reservation Cancellation:** Allow authorized users or administrators to cancel active reservations and immediately release the time slot.
5. **Administrator View:** Provide administrators with an overview of reservations and controls to manage rooms, operating hours, or policy rules.

## 6. Deferred Features
1. **External Calendar Integration:** Syncing reservations with Google Calendar, Outlook, or iCal feeds.
2. **Complex Recurring Bookings:** Automated weekly/semester-long repeating reservation series with exception handling.
3. **Automated Notifications:** Email or SMS reminders for upcoming reservations and cancellations.

## 7. Stakeholders
* **TBD (Waiting for SRR-7 stakeholder analysis):** Will include at least three roles—such as Student (end user), Library/Lab Administrator (system operator), and Academic/Department Staff (affected party without direct daily booking)—along with their goals, conflicts, decision authority, and contact arrangements.

## 8. Initial Risks
| Risk | Likelihood | Impact | Mitigation |
| :--- | :--- | :--- | :--- |
| **Compressed 6-week schedule** due to starting on Dec 1, 2026 | High | High | Narrow MVP to 5 core capabilities, enforce strict Kanban WIP limits, and deliver small incremental PRs daily. |
| **Concurrency bugs** during simultaneous booking requests | Medium | High | Write dedicated multi-threaded/concurrent unit tests early using TDD before building UI layers. |
| **Ambiguous institutional rules** (e.g., cancellation deadlines, quotas) | Medium | Medium | Conduct structured client elicitation (SRR-8) early and log unresolved assumptions explicitly until confirmed. |

## 9. Stack and Planned Toolchain
* **Language & Runtime:** Java 25 (Temurin JDK)
* **Build & Testing:** Maven, JUnit 5 (TDD Red–Green–Refactor workflow)
* **Frameworks & Persistence:** Spring Boot 4.2 (web, JPA, validation) + H2 in-memory database (decided 2 Dec 2026, SRR-13)
* **Version Control & Code Review:** Git & GitHub (`osmanmelih1/study-room-reservation`) with mandatory PR peer reviews
* **Work Management:** Jira (`SRR` Kanban board)
* **CI/CD & Packaging:** GitHub Actions (build and tests on every push and PR, SRR-5), Docker for reproducible test deployment later in the project

## 10. Three Candidate Requirements
1. **CR-1 (Availability):** The system shall display available time slots for each registered study room and laboratory for a selected date within configured operating hours.
2. **CR-2 (Overlap & Duration Validation):** The system shall reject any reservation request that overlaps with an active reservation for the same room or exceeds the maximum allowed duration, while allowing adjacent time slots.
3. **CR-3 (Cancellation):** The system shall allow a user to cancel their own active reservation prior to its start time, immediately making that time interval available for other users.

## 11. One Preliminary Scenario
* **Scenario: Preventing Double-Booking on Overlapping Requests**
  * **Initial Condition:** Study Room A is registered with operating hours 08:00–20:00 and a maximum booking duration of 2 hours. Student 1 holds an active reservation for Study Room A from 10:00 to 11:00.
  * **Normal / Alternative Flow:** Student 2 attempts to reserve Study Room A from 10:30 to 11:30 on the same date. The system checks existing active reservations for Study Room A and detects an interval overlap (`10:30 < 11:00` and `11:30 > 10:00`).
  * **Final State:** The system rejects Student 2's request with a conflict error message, preserves Student 1's reservation unchanged, and creates no new reservation record.

## 12. One Example of a Testable Rule
* **Rule (Adjacent Interval Allowance):** Two reservations for the same room on the same date do not conflict if the start time of the second reservation equals the end time of the first reservation (`newStart == existingEnd` or `newEnd == existingStart`).
* **Test Verification:** Given an active reservation for Room A from `10:00` to `11:00`, a request for Room A from `11:00` to `12:00` shall succeed and persist both reservations without conflict.

## 13. Feedback Plan and Independent Review
* **Client Feedback Plan:** Weekly feedback checkpoints with our simulated/role-played client (starting with initial elicitation in SRR-8) to validate rules, review prototypes/increments, and evaluate change challenges (such as adding a booking quota or approval requirement). All sessions, findings, and unresolved assumptions will be documented in the repository.
* **Independent Review:** Every pull request is peer-reviewed by a teammate before merging into `main`. Additionally, we will request an independent requirements review from the course instructor or a designated peer team to check requirement clarity, testability, and completeness.