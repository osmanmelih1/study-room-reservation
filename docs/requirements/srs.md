# Software Requirements Specification (SRS) — Study Room and Laboratory Reservation System

- **Document Version:** 1.2
- **Status:** Traceable Release Baseline v1.2 (updated in `SRR-54` with implementation status and verification traceability)
- **Date:** 2026-12-14
- **Author:** Hayrunisa Öztürk (Requirements Lead, Group 25) — v1.2 Traceability Update by İkranur Kara (`SRR-54`)
- **Repository:** `osmanmelih1/study-room-reservation`

---

## Version History

The system shall allow an Administrator to update a resource's operational status between `ACTIVE` and `INACTIVE`, and shall reject any new reservation request for an `INACTIVE` resource with HTTP `409 Conflict`. | System / Functional | Interview-01 (Q9, Q12); RC-04 | Blocks bookings during maintenance or scheduled laboratory lectures. | Medium | SR-01 | **Deferred** | 1.2 | Deferred for MVP (not needed for MVP and no admin UI); `Room.active` field exists (`RoomTest`) |
| :--- | :--- | :--- | :--- |
| **1.0** | 2026-12-08 | Hayrunisa Öztürk | Initial SRS baseline added to repository (`SRR-25`, PR #23), derived from `Interview-01` (`SRR-8`), `Survey-01` (`SRR-9`), and `change-log.md` (`CR-1`, `CR-2`). |
| **1.1** | 2026-12-12 | İkranur Kara (`SRR-31`) | Applied `SRR-31` peer inspection fixes (`review-01.md`, PR #35) and `CR-3` alignment (`HTTP 400` mapping via `@ExceptionHandler`, simulated auth headers `A-03`). |
| **1.2** | 2026-12-14 | İkranur Kara | Updated all `UR-*`, `SR-*`, and `NFR-*` items with current implementation status (`Implemented` / `Planned` / `Deferred`) and mapped each requirement to its verifying test class(es) and PR (`SRR-54`). |

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional and non-functional requirements for the **Study Room and Laboratory Reservation System**, structured in accordance with Sommerville's *Software Engineering* (Chapter 4). It transforms the elicitation findings from `Interview-01` (`SRR-8`), `Survey-01` (`SRR-9`), and the decisions in `change-log.md` (`CR-1`, `CR-2`, `CR-3`) into verifiable user and system requirements for design, Test-Driven Development (TDD), and verification.

### 1.2 Intended Audience
- **Development Team (Group 25):** Backend/API developers, test engineers, and UML designers implementing and verifying the MVP.
- **Simulated Client (Library / Laboratory Administrator):** Validates institutional rules, opening hours, duration caps, and administrative controls.
- **Independent Reviewers & Course Instructors:** Audits requirement completeness, traceability (`RC-01`–`RC-06`), clarity, and testability during `SRR-31` and final delivery (`SRR-54`).

### 1.3 Conventions
- The modal verb **"shall"** denotes mandatory requirements binding on the system.
- Requirement identifiers follow the prefixes **`UR-xx`** (User Requirements), **`SR-xx`** (System Functional Requirements), and **`NFR-xx`** (Non-Functional Requirements).
- In **v1.2**, requirement statuses reflect actual repository state: **`Implemented`** (verified on `main` via automated tests/PRs), **`Planned`** (scheduled in upcoming sprint cards `SRR-47` / `SRR-52`), or **`Deferred`** (excluded from MVP via `change-log.md`).

---

## 2. System Scope

### 2.1 In Scope (MVP)
- Real-time availability lookup for registered study rooms and laboratories by date and resource.
- Creation of time-bounded student reservations enforcing conflict prevention, opening hours, and maximum session duration rules.
- Lifecycle-aware reservation cancellation (`ACTIVE` $\rightarrow$ `CANCELLED`) by authorized students and administrators.
- Administrative resource status management (`ACTIVE` / `INACTIVE` for maintenance or scheduled lab classes) and filterable reservation overview.
- RESTful JSON API endpoints (`POST /api/reservations`, `GET /api/reservations`, cancellation endpoint) backed by a relational persistence layer.

### 2.2 Out of Scope / Deferred
- **Weekly Per-Student Reservation Quota (`RC-06` / `CR-1`):** Deferred from MVP per `change-log.md` following `Survey-01` (13 of 17 respondents, 76.5%, strongly disagreed).
- **Physical Hardware Integration:** Electronic door locks, smart card readers, and occupancy sensors.
- **Enterprise Single Sign-On (SSO):** Real university CAS/LDAP integration (synthetic/simulated student and administrator identifiers are used).
- **External Calendar Sync & Automated Notifications:** Google Calendar/Outlook integration and automated email/SMS reminders (per `proposal.md`).

---

## 3. Stakeholders

Full stakeholder profiles, conflicts, and decision authorities are maintained in [stakeholders.md](stakeholders.md). Summary of key roles:

| Stakeholder Role | System Interaction | Primary Concern / Requirement Driver |
|---|---|---|
| **Student** | Direct end user (API / UI) | Real-time room availability (8 of 16 respondents, `50.0%` top survey priority), fast booking (6 of 16, `37.5%`), zero double-bookings, fair 2-hour session cap. |
| **Library / Lab Administrator** | Direct operator | Enforcing weekday/Saturday opening hours, 120-minute cap, maintenance closures (`INACTIVE`), and single-screen reservation filtering. |
| **Lab Supervisor (Lecturer / Coordinator)** | Indirect (via Administrator) | Protecting supervised laboratories during scheduled lectures and lab classes. |
| **Security / Facility & Cleaning Staff** | Indirect (physical operations) | Ensuring rooms are vacated by closing time (`22:00` weekdays, `18:00` Saturday). |
| **IT / System Maintainer** | Technical operations | Service availability, health monitoring, and data persistence integrity. |

---

## 4. Glossary

| Term | Definition |
|---|---|
| **Resource** | A bookable campus facility categorized as either a **Study Room** or a **Supervised Laboratory**. |
| **Reservation** | A time-bounded booking record associating a `studentId` with a `roomName` between `start` and `end` timestamps, tracked by a lifecycle status (`ACTIVE`, `CANCELLED`). |
| **Overlapping Interval** | Two time intervals $[start_A, end_A)$ and $[start_B, end_B)$ for the same resource where $start_A < end_B$ and $end_A > start_B$. |
| **Adjacent Slot** | Two consecutive reservations for the same resource where one ends at the exact timestamp the next begins ($end_A = start_B$), permitted with zero buffer time. |
| **MVP** | Minimum Viable Product containing core booking, conflict prevention, rule enforcement, cancellation, and administrative overview capabilities. |

---

## 5. Assumptions, Dependencies, and Implementation Notes

- **A-01 (Zero Cleanup Buffer):** Adjacent reservations (e.g., `10:00–11:00` followed immediately by `11:00–12:00`) are permitted without mandatory buffer intervals (`Interview-01`, Q6).
- **A-02 (Single Campus Timezone):** All reservation timestamps (`start`, `end`) are processed and stored in local campus time (`Europe/Istanbul`, UTC+3) (`Interview-01`).
- **A-03 (Simulated Authentication Context — Planned in `SRR-52`):** Caller identity and role will be supplied via simulated HTTP headers `X-Student-Id` and `X-User-Role` (`STUDENT` or `ADMIN`, defaulting to `STUDENT` when omitted; `POST /api/reservations` currently accepts `studentId` in the JSON payload) without external university SSO integration (`proposal.md`, `CR-3`).
- **D-01 (Baseline & Tooling Dependencies):** Builds on `Interview-01` (`SRR-8`), `Survey-01` (`SRR-9`), `stakeholders.md` (`SRR-7`), and `change-log.md` (`SRR-28`). Coverage verification in `NFR-04` depends on JaCoCo configuration (`SRR-32`, PR #43).
- **Implementation Alignment Note (HTTP 400 Mapping):** Requirements `SR-04`, `SR-06`, `SR-07`, and `SR-08` specify `HTTP 400 Bad Request` at the REST API boundary. `ReservationController` maps domain `IllegalArgumentException` failures to `HTTP 400 Bad Request` via `@ExceptionHandler(IllegalArgumentException.class)` (`SRR-33`, PR #33, `CR-3`).
---

## 6. Requirements Specification

### 6.1 User Requirements (`UR-01` – `UR-06`)

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Status | Version | Verification & Traceability |
|---|---|---|---|---|---|---|---|---|---|
| **UR-01** | A Student shall be able to view available and occupied time slots for any registered study room or laboratory on a selected date. | User / Functional | Survey-01 (Q3, Q8); Proposal §5.1 | 12 of 17 surveyed students (`70.6%`) reported rooms appearing full/occupied and 8 of 16 (`50.0%`) ranked real-time availability as the top feature. | High | None | **Implemented** *(date filter in `SRR-47`)* | 1.2 | `ReservationControllerTest`, `ReservationIntegrationTest`, `WebBookingPageTest` (`SRR-18`, `SRR-46`) |
| **UR-02** | A Student shall be able to book an available study room or laboratory for a specific time interval within institutional rules. | User / Functional | Interview-01 (Q1); Survey-01 (Q8) | Replaces error-prone paper sign-up sheets at the library desk with fast self-service booking (ranked top by 6 of 16 respondents, `37.5%`). | High | UR-01 | **Implemented** | 1.2 | `ReservationServiceTest`, `ReservationControllerTest`, `ReservationIntegrationTest` (`SRR-18`, `SRR-46`) |
| **UR-03** | A Student shall be guaranteed that no other student can book an overlapping time slot for the same room or laboratory once a reservation is active. | User / Functional | Interview-01 (Q5); Survey-01 (Q3, Q4) | 12 of 17 students (`70.6%`) have found someone else in a room they reserved due to manual double-bookings. | High | UR-02 | **Implemented** | 1.2 | `ReservationServiceTest`, `ConcurrentBookingTest`, `ReservationIntegrationTest` (`SRR-19`, `SRR-46`) |
| **UR-04** | A Student shall be able to cancel their own active reservation prior to its start time so the slot becomes available to other students. | User / Functional | Interview-01 (Q4); Survey-01 (Q7); CR-2 | 12 of 17 students (`70.6%`) always cancel when unable to attend; releasing slots reduces wasted capacity. | High | UR-02 | **Implemented** *(ownership/15-min cutoff in `SRR-52`)* | 1.2 | `ReservationServiceTest`, `ReservationControllerTest`, `ReservationIntegrationTest` (`SRR-27`, `SRR-46`) |
| **UR-05** | A Library/Lab Administrator shall be able to view all reservations filtered by date, resource, and status, and cancel any active reservation when required. | User / Functional | Interview-01 (Q4, Q10); CR-2 | Gives staff single-screen operational oversight and emergency override authority for academic/maintenance needs. | Medium | UR-02 | **Planned** (`SRR-47`, `SRR-52`) | 1.2 | Scheduled in `SRR-47` (query filters) and `SRR-52` (admin override cancellation) |
| **UR-06** | A Library/Lab Administrator shall be able to mark any study room or laboratory as `ACTIVE` or `INACTIVE` to block student bookings during maintenance or scheduled lab classes. | User / Functional | Interview-01 (Q9, Q12); Stakeholders | Prevents students from booking supervised laboratories during scheduled lectures or maintenance closures. | Medium | UR-01 | **Planned** | 1.2 | Domain model supports `Room.active` (`RoomTest`), admin endpoint/enforcement planned |

---

### 6.2 System Functional Requirements (`SR-01` – `SR-14`)

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Status | Version | Verification & Traceability |
|---|---|---|---|---|---|---|---|---|---|
| **SR-01** | The system shall expose a `POST /api/reservations` endpoint that validates the booking request, persists a valid reservation with status `ACTIVE`, and returns HTTP `201 Created`. | System / Functional | Proposal §5.2; SRR-18 | Provides a standard REST interface for creating reservations. | High | SR-02, SR-04, SR-06 | **Implemented** | 1.2 | `ReservationControllerTest`, `ReservationIntegrationTest` (`SRR-18`, `SRR-46`) |
| **SR-02** | The system shall reject any reservation request whose time interval overlaps with an existing `ACTIVE` reservation for the same resource ($start_A < end_B \land end_A > start_B$) and return HTTP `409 Conflict`. | System / Functional | Interview-01 (Q5); RC-01; CR-2 | Enforces strict conflict prevention across active bookings while ignoring `CANCELLED` records. | High | SR-01 | **Implemented** | 1.2 | `ReservationServiceTest`, `ReservationControllerTest`, `ReservationIntegrationTest`, `ConcurrentBookingTest` (`SRR-19`, `SRR-46`) |
| **SR-03** | The system shall permit adjacent reservations for the same resource where the new start time equals the existing end time ($start_{new} = end_{existing}$) or vice versa ($end_{new} = start_{existing}$). | System / Functional | Interview-01 (Q6); RC-01; A-01 | Maximizes room utilization without artificial cleanup gaps. | High | SR-02 | **Implemented** | 1.2 | Core overlap rule in `ReservationService`; dedicated adjacent-slot boundary tests verified in `SRR-45` & `SRR-47` |
| **SR-04** | The system shall enforce study room opening hours of `08:30–22:00` Monday through Friday and `09:00–18:00` on Saturday (closed on Sunday), rejecting requests outside these bounds with HTTP `400 Bad Request`. | System / Functional | Interview-01 (Q2); RC-02; SRR-23 | Ensures bookings occur only when library facilities are open and staffed. | High | SR-01 | **Implemented** | 1.2 | `ReservationServiceTest`, `ReservationControllerTest` (`SRR-23`, `SRR-33`, PR #33) |
| **SR-05** | The system shall enforce supervised laboratory opening hours of `09:00–18:00` Monday through Friday and reject all weekend (Saturday and Sunday) laboratory bookings with HTTP `400 Bad Request`. | System / Functional | Interview-01 (Q2); RC-02 | Laboratories require technical supervision and are closed on weekends. | High | SR-01 | **Implemented** | 1.2 | `ReservationService`, `LabHoursTest` (`SRR-58`, Mon-Fri 09:00-18:00, closed weekends; lab detected by room name containing "Lab", case-insensitive) |
| **SR-06** | As a cross-cutting facility guardrail reinforcing `SR-04` and `SR-05`, the system shall reject all study room and laboratory reservation requests scheduled on Sunday and return HTTP `400 Bad Request`. | System / Functional | Interview-01 (Q2); RC-02; SRR-23 | Campus study rooms and labs are closed on Sundays. | High | SR-01 | **Implemented** | 1.2 | `ReservationServiceTest`, `ReservationControllerTest` (`SRR-23`, `SRR-33`, PR #33) |
| **SR-07** | The system shall restrict the duration of any single reservation to a maximum of `120 minutes` (2 hours) and reject longer requests with HTTP `400 Bad Request`. | System / Functional | Interview-01 (Q3); Survey-01 (Q9); RC-03; SRR-24 | Prevents individual students from monopolizing rooms; supported by 10 of 17 (`58.8%`) survey respondents. | High | SR-01 | **Implemented** | 1.2 | `ReservationServiceTest` (`acceptsExactly120MinutesDuration`, `rejectsDurationExceeding120Minutes` — `SRR-24`, PR #27) |
| **SR-08** | The system shall reject any reservation request where `start` is null, `end` is null, `end` is not strictly after `start`, or `start` and `end` fall on different calendar dates with HTTP `400 Bad Request`. | System / Functional | Interview-01 (Q2); SRR-23 | Guarantees well-formed single-day time intervals. | High | SR-01 | **Implemented** | 1.2 | `ReservationServiceTest`, `ReservationControllerTest` (`SRR-23`, `SRR-33`, PR #33; cross-day boundary tests in `SRR-45` and null start/end edge tests in `SRR-47`) |
| **SR-09** | The system shall expose a `GET /api/reservations` endpoint returning persisted reservations with HTTP `200 OK`, supporting filtering by date, resource name, and status (`ACTIVE`, `CANCELLED`). | System / Functional | Interview-01 (Q10); RC-05; SRR-18 | Enables real-time availability calculation for students and filtered overview for administrators. | High | SR-01 | **Implemented** | 1.2 | `ReservationControllerTest`, `ReservationIntegrationTest` (`SRR-18`, `SRR-46`, `SRR-47` — optional `date`, `room`, and `status` query filters) |
| **SR-10** | When an authorized Student or Administrator cancels an `ACTIVE` reservation, the system shall transition its status from `ACTIVE` to `CANCELLED` without deleting the database record. | System / Functional | CR-2; RC-04; SRR-27 | Preserves audit history for administrative reporting while immediately freeing the time slot for new bookings. | High | SR-01, SR-02 | **Implemented** | 1.2 | `ReservationServiceTest`, `ReservationControllerTest`, `ReservationIntegrationTest` (`SRR-27`, `SRR-46`, PR #42) |
| **SR-11** | The system shall allow a Student to cancel only a reservation matching their own `studentId` and only at least `15 minutes` prior to `start`, rejecting unauthorized or late student cancellations with HTTP `403 Forbidden`. | System / Functional | Interview-01 (Q4); RC-04 | Prevents students from cancelling peers' bookings or abandoning slots immediately before start time. | Medium | SR-10 | **Implemented** (`SRR-52`) | 1.2 | `CancellationRulesTest`, `ReservationService` (`Clock` injection, `X-Student-Id` / `X-User-Role`, 15-min cutoff -> `403`) (`SRR-52`) |
| **SR-12** | The system shall allow an Administrator to cancel any `ACTIVE` reservation regardless of `studentId` or proximity to `start` time. | System / Functional | Interview-01 (Q4); RC-04 | Supports urgent academic reassignments and emergency closures. | Medium | SR-10 | **Implemented** | 1.2 | `CancellationRulesTest`, `ReservationService` (`X-User-Role: ADMIN` override) (`SRR-52`) |
| **SR-13** | The system shall allow an Administrator to update a resource's operational status between `ACTIVE` and `INACTIVE`, and shall reject any new reservation request for an `INACTIVE` resource with HTTP `409 Conflict`. | System / Functional | Interview-01 (Q9, Q12); RC-04 | Blocks bookings during maintenance or scheduled laboratory lectures. | Medium | SR-01 | **Planned** | 1.2 | `Room.active` field exists (`RoomTest`); admin toggle & 409 check planned |
| **SR-14** | The system shall return HTTP `404 Not Found` when a cancellation or lookup operation targets a non-existent reservation identifier. | System / Functional | SRR-19; ReservationService | Provides clear client error feedback for invalid resource IDs. | Low | SR-10 | **Implemented** | 1.2 | `ReservationServiceTest`, `ReservationControllerTest` (`ReservationNotFoundException` -> HTTP 404) |
| **SR-15** | The system shall reject attempts to cancel an already `CANCELLED` reservation with HTTP `409 Conflict`. | System / Functional | SRR-52; `change-log.md` (`CR-3`) | Prevents ambiguous state transitions on already-cancelled reservations while keeping resource state conflict explicit. | Medium | SR-10, SR-11, SR-12 | **Implemented** | 1.2 | `CancellationRulesTest`, `ReservationAlreadyCancelledException` -> HTTP 409 (`SRR-52`) |

---

### 6.3 Non-Functional Requirements (`NFR-01` – `NFR-04`)

Every non-functional requirement specifies a quantitative **Measure**, **Threshold**, and **Conditions** for objective verification:

| ID | Statement | Classification | Measure | Threshold | Conditions | Source | Rationale | Priority | Dependencies | Status | Version | Verification & Traceability |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| **NFR-01** | The system shall process reservation creation (`POST /api/reservations`) and availability lookup (`GET /api/reservations`) requests within `300 ms` at the 95th percentile under normal campus load. | System / Non-Functional (Performance) | HTTP response latency ($p_{95}$) | $\le 300\text{ ms}$ | Up to 50 concurrent simulated student requests against the Spring Boot service with $\le 1,000$ persisted reservation rows. | Survey-01 (Q8 — Fast booking, 6 of 16 respondents, `37.5%`) | Students ranked fast booking as the second most important feature; slow responses degrade usability during peak exam weeks. | Medium | SR-01, SR-09 | **Implemented, partially verified** | 1.2 | `PerformanceNfr01Test` (`@Tag("performance")`), `docs/testing/nfr-results.md` (`SRR-44`, PR #41 — machine-dependent: $p_{95} = 209\text{ ms}$ on local dev machine, while 3 of 4 runs exceeded `300 ms` on a 4-core machine) |
| **NFR-02** | Under concurrent booking requests targeting the exact same room and overlapping time slot, the system shall ensure zero double-bookings are persisted. | System / Non-Functional (Reliability / Concurrency) | Number of overlapping `ACTIVE` records persisted for the same room | `0` duplicate/overlapping bookings (exactly `1` succeeds with `201`, all others fail with `409`) | 10 simultaneous threads issuing identical `POST /api/reservations` requests for the same room and time interval. | Interview-01 (Q5); Survey-01 (Q4); Proposal §8 | Prevents race conditions during high-demand peak registration windows. | High | SR-01, SR-02 | **Implemented** | 1.2 | `ConcurrentBookingTest`, `ADR-002-conflict-check-concurrency.md` (`SRR-34`, PR #25) |
| **NFR-03** | All reservation state mutations (`ACTIVE` creation and `CANCELLED` transitions) shall be durably persisted in the relational database and survive service queries across separate transactional contexts. | System / Non-Functional (Data Integrity) | Percentage of committed bookings/cancellations accurately retrieved after transaction commit | `100%` data consistency | Executed across Spring Data JPA repository boundaries without in-memory-only caching drift. | CR-2; Proposal §9 | Ensures reliable audit history for the Administrator overview and flow metrics. | High | SR-01, SR-10 | **Implemented** | 1.2 | `ReservationRepositoryTest`, `ReservationIntegrationTest` (`SRR-46`, PR #42) |
| **NFR-04** | Every pull request merged into `main` shall pass the automated CI build and unit/integration test suite with zero failures and maintain at least `80%` line coverage on domain service classes (`ReservationService`). | System / Non-Functional (Maintainability / Quality) | CI build pass rate & JaCoCo line coverage on `ReservationService` | `100%` test pass rate; $\ge 80\%$ service line coverage | Triggered automatically via GitHub Actions on every push and pull request targeting `main` using JDK 25, Maven, and JaCoCo (`SRR-32`). | Proposal §9; `test-strategy.md` | Enforces TDD discipline and prevents regressions during rapid 6-week Kanban delivery. | High | All `SR-*`, `SRR-32` (JaCoCo) | **Implemented** | 1.2 | `.github/workflows/ci.yml`, `docs/testing/coverage.md`, `docs/testing/tdd-evidence.md` (`SRR-32`, PR #43 — `ReservationService` line coverage `95%` (36/38) $\ge 80\%$) |

---

## 7. Requirement Candidate Traceability Matrix (`RC-01` – `RC-06`)

All requirement candidates elicited in `Interview-01` (`SRR-8`) are explicitly traced below:

| Candidate ID | Candidate Summary (`Interview-01`) | Disposition | Mapped SRS Requirement(s) | Justification / Change Log Reference |
|---|---|---|---|---|
| **RC-01** | Reject overlapping bookings (`startA < endB && endA > startB`); allow adjacent slots (`endA == startB`). | **Accepted** | `UR-03`, `SR-02`, `SR-03`, `NFR-02` | Core conflict-prevention rule validated by both `Interview-01` (Q5, Q6) and `Survey-01` (12 of 17, `70.6%` occupied room issue). |
| **RC-02** | Enforce opening hours (`08:30–22:00` weekdays / `09:00–18:00` Sat for study rooms; `09:00–18:00` weekdays for labs). | **Accepted** | `SR-04`, `SR-05`, `SR-06`, `SR-08` | Directly reflects institutional operating hours from `Interview-01` (Q2). |
| **RC-03** | Restrict single reservation duration to maximum 120 minutes (2 hours). | **Accepted** | `SR-07` | Supported by `Interview-01` (Q3) and majority of `Survey-01` respondents (10 of 17, `58.8%` selected 2 hours as fair). |
| **RC-04** | Student cancels own `ACTIVE` booking; Admin cancels any booking and sets resources `ACTIVE`/`INACTIVE`. | **Accepted** | `UR-04`, `UR-05`, `UR-06`, `SR-10`, `SR-11`, `SR-12`, `SR-13` | Refined by `CR-2` (`change-log.md`) to use soft-state `CANCELLED` transitions instead of hard deletion. |
| **RC-05** | Administrator overview displaying all reservations filterable by date, resource, and status. | **Accepted** | `UR-01`, `UR-05`, `SR-09` | Supported by `Interview-01` (Q10) and `Survey-01` (8 of 16, `50.0%` top demand for real-time availability). |
| **RC-06** | Enforce maximum quota of 3 reservations per student per week (`CR-1` candidate). | **Deferred (Out of MVP)** | *None (Deferred via `CR-1`)* | Explicitly deferred from MVP per `change-log.md` (`CR-1`): `Survey-01` showed **13 of 17 (`76.5%`)** of students strongly disagreed with a weekly quota. |