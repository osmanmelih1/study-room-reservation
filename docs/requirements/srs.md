# Software Requirements Specification (SRS) — Study Room and Laboratory Reservation System

- **Document Version:** 1.2
- **Status:** Traceable Release Baseline v1.2 (updated in `SRR-54` with implementation status and verification traceability)
- **Date:** 2026-12-14
- **Author:** Hayrunisa Öztürk (Requirements Lead, Group 25) — v1.2 Traceability Update by İkranur Kara (`SRR-54`)
- **Repository:** `osmanmelih1/study-room-reservation`

---

## Version History

| Version | Date | Author(s) | Summary of Changes |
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
| **UR-01** | A