# Final Project Report — Study Room and Laboratory Reservation System

> **Final report (PDF):** [final-report-group25.pdf](final-report-group25.pdf). The PDF extends this document with screenshots, diagrams and individual contributions.

- **Project:** Study Room and Laboratory Reservation System (Group 25, Kanban)
- **Team:** Osman Melih Karadağ, Hayrunisa Öztürk, Sema Nur Yağcı, İkranur Kara
- **Jira:** SRR-60 · **Repository:** https://github.com/osmanmelih1/study-room-reservation
- **Project start:** 2026-12-01 · **Final report date:** 2026-12-21
- **Target submission:** 2026-12-29 (originally 2026-12-24, then 2026-12-28; course deadline: 2027-01-01 23:59)
- **Baseline:** Updated from the Week 3 Integrated Progress Report (`docs/reports/progress-report-week3.md`, `SRR-43`).

This report summarizes the completed system, requirements, design, testing/TDD history, CI, NFRs, Kanban process, defects/risks, and team contributions, linking to the versioned artifacts in the repository instead of repeating them.

## 1. Summary

| Deliverable / Course Guide Item | Status | Evidence |
|---|---|---|
| Feasibility, requirements and design | Done | §2, §3, §4 |
| Working increment (API, UI, Docker, health check) | Done | §5 |
| TDD and CI history | Done: every member has red/green cycles on `main`; 54/54 tests pass in CI | §6, §7 |
| Measurable NFR checks | Done: NFR-01 to NFR-04 checked (NFR-01 with a machine-dependency caveat) | §8 |
| Requirement changes (CR-2, CR-3) & SR-05 | Done | §3.2, §3.3 |
| Demo script & acceptance session | Done (`SRR-53` accepted; `SRR-57` / `SRR-61` demo script) | §3.1, §11 |
| Final delivery package (`SRR-55`, `SRR-59`, `SRR-60`, `SRR-61`) | Done: SRR-59/60/61 merged; SRR-55 = PR #60 + tag v1.0.0 (25 Dec) | §11 |

## 2. Feasibility update

The real project start was 2026-12-01 (risk R-01). The plan was compressed and the MVP narrowed to the core booking workflow.

- **Done:** all MVP system requirements **including SR-05** (laboratory opening hours, `SRR-58`, PR #56).
- **Deferred:** SR-13 (resource ACTIVE/INACTIVE) is deferred — to be marked Deferred in SRS under `SRR-61`.
- **Known limitation:** the recurring CI rate-limit defect DEF-02 has a retry mitigation (`SRR-37`).
- **Target submission:** 2026-12-29 (originally 2026-12-24, then 2026-12-28; the final package took until 25 December), with the remaining days as buffer before the course deadline (2027-01-01 23:59).

## 3. Requirements

### 3.1 Elicitation and specification

| Artifact | Content | Link |
|---|---|---|
| Interview-01 | Direct interaction with the simulated client (administrator role-player) | `docs/elicitation/interview-01.md` |
| Survey-01 | 17 anonymous student responses | `docs/elicitation/survey-01.md` |
| Customer feedback | Peer-student feedback session on the first increment (2026-12-11) | `docs/elicitation/customer-feedback.md` |
| Stakeholders | Profiles, conflicts, decision authority | `docs/requirements/stakeholders.md` |
| SRS v1.2 | 6 user, 15 system, 4 measurable non-functional requirements; status and verification traceability per requirement | `docs/requirements/srs.md` |
| Scenarios and specifications | Acceptance criteria, 2 form-based specifications, 1 decision table, scenario-to-test traceability | `docs/requirements/scenarios.md` |
| Requirements review | Independent review (REV-01), 4 issues, all decided | `docs/requirements/review-01.md` |
| Client acceptance | Session with an external end-user on 2026-12-18; UI checks passed, two API-only checks marked "not tested in UI"; decision: Accepted | `docs/testing/acceptance-01.md` |

### 3.2 Requirement changes

| ID | Change | Decision | Status |
|---|---|---|---|
| CR-1 | Weekly quota of 3 reservations per student | Deferred: 13 of 17 survey respondents strongly disagreed | Not in MVP. Customer feedback FB-04 (daily limit) is input for a later decision |
| CR-2 | Cancelling keeps the record with status CANCELLED instead of deleting it | Accepted | Implemented (`SRR-27`). Changed an existing implemented rule (`SRR-19` deleted the row); `SRR-19` tests were updated on purpose |
| CR-3 | Caller headers `X-Student-Id` / `X-User-Role`, student cancels only own reservation ≥ 15 min before start, admin override, repeat cancel → 409 | Accepted | Implemented (`SRR-52`, PR #49); regression tests added (`CancellationRulesTest`) |

Full log: `docs/requirements/change-log.md`.

### 3.3 Implementation status of system requirements

| Requirement | Status | Evidence |
|---|---|---|
| SR-01 book (201) | Implemented | SRR-18 |
| SR-02 overlap → 409 | Implemented | SRR-16, SRR-18, SRR-34 |
| SR-03 adjacent slots allowed | Implemented and tested (both directions) | SRR-45, SRR-47 |
| SR-04, SR-06 opening hours, Sunday closed | Implemented | SRR-23, SRR-33 |
| SR-05 laboratory hours (Mon–Fri 09:00–18:00, closed weekends; lab detected by room name containing "Lab", case-insensitive) | Implemented | SRR-58 (PR #56) |
| SR-07 max 120 minutes | Implemented | SRR-24 |
| SR-08 valid single-day range | Implemented; cross-day and null start/end tested | SRR-45, SRR-47 |
| SR-09 list with date / room / status filters | Implemented | SRR-47 |
| SR-10 cancel → CANCELLED | Implemented | SRR-27, SRR-39 |
| SR-11, SR-12 cancel permissions | Implemented | SRR-52 |
| SR-13 resource ACTIVE/INACTIVE | Deferred | To be marked Deferred in SRS under SRR-61 |
| SR-14 unknown id → 404 | Implemented | SRR-39 |
| SR-15 repeat cancel → 409 | Implemented | SRR-52 |

## 4. Design

| Artifact | Link |
|---|---|
| Use case, class, state and two sequence diagrams (normal and failure path) | `docs/uml/` |
| Architecture description v1.1 (layers, Docker deployment view) | `docs/architecture.md` |
| ADR-001 Spring Boot + H2 | `docs/adr/ADR-001-spring-boot-h2.md` |
| ADR-002 conflict check under concurrency (per-room lock) | `docs/adr/ADR-002-conflict-check-concurrency.md` |

Design highlights: injected `java.time.Clock` (Europe/Istanbul) for deterministic 15-minute cancellation testing (`SRR-52`), validation helpers extracted from `ReservationService.book()` (`SRR-45` refactor), and room-type opening hours check (`isLabRoom`) for `SR-05` (`SRR-58`).

## 5. Working increment

- `POST /api/reservations` (201 / 400 / 409), `GET /api/reservations` with optional `date`, `room`, `status` filters (200 / 400), `DELETE /api/reservations/{id}` (204 / 403 / 404 / 409).
- Study room opening hours (08:30–22:00 Mon–Fri, 09:00–18:00 Sat, closed Sun) and supervised laboratory hours (09:00–18:00 Mon–Fri, closed weekends; `SRR-58`).
- 120-minute limit, single-day range; per-room lock against double booking; student/admin cancellation rules.
- Static booking web page (`/`) with booking form, list, and Cancel button sending caller headers.
- Docker image (multi-stage, non-root, version label) with `HEALTHCHECK`; `docker compose up --build`; `/actuator/health`.
- Test deployment and recovery rehearsal (healthy again after 4.9 s): `docs/ops/deployment.md` (`SRR-49`).

How to run: `README.md` and `docs/setup.md`. Demo script: `docs/demo-script.md` (`SRR-57`, `SRR-61`).

## 6. TDD evidence

Rules were added with a failing test committed before the implementation. Full table: `docs/testing/tdd-evidence.md`.

| Card | Member | Red | Green | What the red test showed |
|---|---|---|---|---|
| SRR-14..17 | Osman | e.g. 974f422 | e9a1ef0 | Domain, service and repository built in 13 red/green pairs |
| SRR-18 | Osman | 7bd3730 | 2e5d6ab | Overlapping booking was not mapped to 409 |
| SRR-19 | İkranur | 434b2df | 7fa0d84 | Cancelling an unknown id did not throw |
| SRR-23 | Hayrunisa | 626ecb4 | ae71410 | Bookings outside opening hours were accepted |
| SRR-24 | Sema Nur | 86de817 | d8a70a3 | A 121-minute booking was accepted |
| SRR-27 | İkranur | 2829119 | 10c5730 | `ReservationStatus` (with `CANCELLED`) did not exist yet, so the updated tests did not compile |
| SRR-33 | İkranur | f50acb9 | a095351 | Sunday booking returned 500 instead of 400 |
| SRR-34 | Osman | e63de2d | 3c81c5d | 10 simultaneous bookings: expected 1 but was 10 |
| SRR-39 | Hayrunisa | 03f84f8 | 0eb483a | DELETE /api/reservations/{id} returned 404 |
| SRR-42 | Osman | 726506b | e32d5f5 | `/actuator/health` returned 404 |
| SRR-47 | Hayrunisa | f07d2d1 | df31cef | GET ignored the date / room / status filters |
| SRR-58 | Hayrunisa | 4b725d7 | ae7dfd0 | Lab booking outside Mon–Fri 09:00–18:00 or on weekend allowed instead of returning 400 (GREEN broke ReservationIntegrationTest's Saturday LAB-01 booking; fixed in cea8134) |

**Refactor step:** `SRR-45` added boundary tests first (`5986e3d`) and extracted `validateDuration` / `ensureRoomAvailable` in a separate refactor commit (`866101d`).

**Honest notes from review:**
- `SRR-52`: the red commit (`a4d017d`) failed for the wrong reason (test helper read `"101"` from `"A101"`). Recorded honestly in `tdd-evidence.md`.
- `SRR-48`: the first "red" commit (`e44a935`) failed on purpose with a wrong expected status, so it is not counted as a TDD cycle.

**Final test suite:** **54 tests** passing in the blocking CI step (`Tests run: 54, Failures: 0, Errors: 0, Skipped: 0`) — unit, `@DataJpaTest`, MockMvc controller, integration, acceptance scenarios, concurrency, cancellation rules, lab hours, web page, and health — plus the NFR-01 performance test in a separate non-blocking step.

## 7. Continuous integration

- GitHub Actions job `build-and-test` on every push and pull request to `main`: `mvn -B verify -DexcludedGroups=performance`, non-blocking NFR-01 step, Docker image build (3 attempts), container smoke test.
- `main` is protected: 1 approval, required `build-and-test` check, stale approvals dismissed (process improvement #1, 2026-12-06).
- Red builds and causes: DEF-02, HTTP 429 from Maven Central during `docker build`, mitigated by retry (`SRR-37`). History: GitHub → Actions tab.

## 8. Non-functional requirement checks

| NFR | Target | Result |
|---|---|---|
| NFR-01 performance | p95 ≤ 300 ms, 50 concurrent requests | p95 209 ms on developer laptop (`0ec279c`); machine-dependent in cloud container, runs in non-blocking CI step (`docs/testing/nfr-results.md`, `SRR-44`) |
| NFR-02 no double booking | 0 overlapping ACTIVE records under 10 simultaneous requests | Verified by `ConcurrentBookingTest` (`SRR-34`) |
| NFR-03 durable state | 100 % of committed changes readable | Verified by repository/integration tests (`SRR-17`, `SRR-46`). Limit: H2 is in-memory (`ADR-001`) |
| NFR-04 CI + 80 % coverage | 100 % pass, ≥ 80 % line coverage on `ReservationService` | CI green on every merge; `ReservationService` 95% line coverage measured on 2026-12-14; 99% (74/75) on v1.0.0, 2026-12-25 (`docs/testing/coverage.md`, `SRR-32`, `SRR-64`) |

## 9. Process (Kanban)

- Workflow, WIP limits, Definition of Ready/Done, review policy and checklist: `docs/kanban-policies.md`.
- Flow metrics: `docs/process/flow-metrics.md` (v1–v3).
- Week 3 in numbers: 17 cards finished (~3.3/day); median cycle time 6.9 h; 1 Review WIP breach.
- Process improvements #1–#5 applied, including branch protection, review-first rule, Review WIP limit 2 → 3, Ready column, and review checklist (rule #5: inspect `Files changed` before approving).

## 10. Defects and risks

- Defect log (race condition, CI 429 with recurrences, HTTP 500 instead of 400): `docs/testing/defect-log.md`.
- Risk register (8 risks; R-06 mitigated by `SRR-34`): `docs/process/risk-register.md`.
- Deployment findings (`SRR-49`): H2 data loss on restart, no restart policy, local image (`docs/ops/deployment.md`).

## 11. Final delivery status (21–24 December)

| Card | Scope | Owner / Reviewer | Status |
|---|---|---|---|
| SRR-53 | Client acceptance session (`acceptance-01.md`) | Hayrunisa / Osman | Done (2026-12-18) |
| SRR-56 | Evidence index draft | İkranur / Osman | Done |
| SRR-57 | Demo script (`docs/demo-script.md`) | Sema / Hayrunisa | Done |
| SRR-58 | SR-05 laboratory opening hours (TDD, PR #56) | Hayrunisa / Sema | Done (54/54 tests) |
| SRR-59 | Final evidence index (PR #57) | İkranur / Osman | Done (PR #57) |
| SRR-60 | Final report (`docs/reports/final-report.md`) | Hayrunisa / Sema | Done (PR #58) |
| SRR-61 | Demo script final values + 54 tests + SR-13 Deferred | Sema / Hayrunisa | Done (PR #59) |
| SRR-55 | `ai-usage-log.md`, `pom` 1.0.0, `v1.0.0` tag/release | İkranur / Osman | This PR (#60), tag v1.0.0 after merge |

**Demo rehearsal & submission:** 2026-12-29 (originally 2026-12-24, then 2026-12-28; course deadline: 2027-01-01 23:59).

## 12. Individual contributions

> *Note: Team members should review/update their own 2–3 sentences during PR review if needed.*

- **Osman Melih Karadağ:** Set up the project skeleton, CI pipeline and Kanban policies (SRR-4, SRR-5, SRR-6) and built the domain, service, persistence and REST API layers test-first in red/green pairs (SRR-14 to SRR-18), later adding the per-room lock against double bookings (SRR-34) and the health endpoint (SRR-42). Delivered the Docker setup, CI smoke test and versioned image (SRR-35, SRR-37, SRR-42), the first test deployment and recovery rehearsal (SRR-49) and the process and design documents (risk register and change log SRR-28, architecture and two ADRs SRR-29/SRR-36, flow metrics v1–v3 SRR-30/SRR-38/SRR-51, progress report SRR-43, and the final v1.0.0 package (SRR-55)). Coordinated the board and the review rotation and reviewed teammates' pull requests; used Claude as an assistant for drafting code, tests and documents, and reviewed, ran and committed every step myself.
- **Hayrunisa Öztürk:** Authored the SRS (`docs/requirements/srs.md`, SRR-25), stakeholder/interview records (`SRR-7`, `SRR-8`), and customer feedback session (`SRR-41`), and coordinated the client acceptance session (`SRR-53`). Implemented business-hour validation (`SRR-23`), the `DELETE /api/reservations/{id}` endpoint (`SRR-39`), query filtering (`SRR-47`), boundary/refactor work (`SRR-45`), and SR-05 laboratory opening hours (`SRR-58`, PR #56) using TDD, plus the web booking UI (`SRR-20`). Authored this final report (`SRR-60`) and performed peer reviews across the team's PRs.
- **Sema Nur Yağcı (Test Lead):** Authored the initial test strategy (`SRR-10`) and student elicitation survey (`SRR-9`). Implemented and verified the 120-minute maximum duration rule using TDD (`SRR-24`), configured JaCoCo coverage reporting (`SRR-32`, 95% line coverage on `ReservationService`), delivered acceptance tests (`SRR-48`), and prepared the demo script (`SRR-57`, `SRR-61`).
- **İkranur Kara:** Organised the independent peer review of SRS v1.0 (`SRR-31`, `review-01.md`) and updated `srs.md` and `change-log.md` for `CR-3`. Implemented `@ExceptionHandler` HTTP 400 mapping (`SRR-33`), `NFR-01` / `NFR-03` verifications (`SRR-44`, `SRR-46`), `CR-3` cancellation rules (`SRR-52`), setup instructions (`SRR-54`), defect log (`SRR-40`), and the final evidence index (`SRR-56`, `SRR-59`).

## 13. Use of AI tools

All members used AI assistants (Claude, Gemini) for drafting code, tests and documents. Entries follow the team format (`date | name | card | tool | what AI produced | what the member verified`) and are collected into `docs/process/ai-usage-log.md` with the final submission (`SRR-55`). This final report was drafted with Gemini from `docs/reports/progress-report-week3.md` and Jira status, then verified and updated by Hayrunisa.