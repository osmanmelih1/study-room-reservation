# Integrated Progress Report — Week 3

- **Project:** Study Room and Laboratory Reservation System (Group 25, Kanban)
- **Team:** Osman Melih Karadağ, Hayrunisa Öztürk, Sema Nur Yağcı, İkranur Kara
- **Jira:** SRR-43 · **Repository:** https://github.com/osmanmelih1/study-room-reservation
- **Project start:** 2026-12-01 · **Week 3 checkpoint:** 2026-12-21
- **Status of this document:** DRAFT, data as of 2026-12-12 17:00 (TR). Numbers are updated before submission.

This report explains decisions and outcomes and links to the versioned artifacts in the repository instead of repeating them.

## 1. Summary

| Week-3 checkpoint item (course guide) | Status | Evidence |
|---|---|---|
| Updated feasibility, requirements and design | Done | §2, §3, §4 |
| Working increment | Done (book, list, cancel in service, web page, Docker, health check) | §5 |
| TDD and CI history | Done for 3 of 4 members; Sema Nur's cycle pending (PR #27) | §6, §7 |
| Initial measurable NFR checks | Partly: NFR-02 verified; NFR-01 and NFR-04 not yet | §8 |
| Remaining scope forecast | Done | §11 |
| Introduction of an approved requirement change | Done: CR-2 implemented, CR-3 accepted | §3.2 |

## 2. Feasibility update

The real project start was 2026-12-01 (risk R-01). The plan was compressed and the MVP narrowed to the core booking workflow. After two weeks:

- **On track or ahead:** REST API, opening-hours rule, concurrency protection, Docker delivery, health check, architecture and decision records, CI with container smoke test.
- **Behind:** 120-minute rule (SRR-24, PR #27 in its third review round), JaCoCo coverage (SRR-32), performance check (NFR-01).
- **Not started:** laboratory hours (SR-05), filtering (SR-09), student/administrator permissions (SR-11 to SR-13).

The MVP remains feasible within the 6 weeks if laboratory-specific rules and resource deactivation are kept as the last priority (see §11).

## 3. Requirements

### 3.1 Elicitation and specification

| Artifact | Content | Link |
|---|---|---|
| Interview-01 | Direct interaction with the simulated client (administrator role-player) | `docs/elicitation/interview-01.md` |
| Survey-01 | 17 anonymous student responses | `docs/elicitation/survey-01.md` |
| Customer feedback | Peer-student feedback session on the first increment | `docs/elicitation/customer-feedback.md` |
| Stakeholders | Profiles, conflicts, decision authority | `docs/requirements/stakeholders.md` |
| SRS v1.1 | 6 user, 14 system, 4 measurable non-functional requirements; RC-01..RC-06 traceability | `docs/requirements/srs.md` |
| Scenarios and specifications | Acceptance criteria, 2 form-based specifications, 1 decision table | `docs/requirements/scenarios.md` (PR #28, approved, not yet merged) |
| Requirements review | Independent review (REV-01), 4 issues, all decided | `docs/requirements/review-01.md` |

### 3.2 Requirement changes

| ID | Change | Decision | Status |
|---|---|---|---|
| CR-1 | Weekly quota of 3 reservations per student | Deferred: 13 of 17 survey respondents strongly disagreed | Not in MVP. Customer feedback FB-04 (daily limit) is new input for a later decision |
| CR-2 | Cancelling keeps the record with status CANCELLED instead of deleting it | Accepted | Implemented (SRR-27). **Changed an existing implemented rule** (SRR-19 deleted the row); SRR-19 tests were updated on purpose |
| CR-3 | Clarifications from the independent review (HTTP 400 note, Sunday rule, caller headers, NFR-01 method) | Accepted | Documentation in SRS v1.1; caller headers `X-Student-Id` / `X-User-Role` planned |

Full log: `docs/requirements/change-log.md`.

### 3.3 Implementation status of system requirements

| Requirement | Status | Evidence |
|---|---|---|
| SR-01 book (201) | Implemented | SRR-18, ReservationControllerTest |
| SR-02 overlap → 409 | Implemented | SRR-16, SRR-18 |
| SR-03 adjacent slots allowed | Implemented (strict overlap check), **no dedicated test yet** | Boundary test planned week 4 |
| SR-04, SR-06 opening hours, Sunday closed | Implemented | SRR-23 |
| SR-05 laboratory hours | Not started | Planned week 5 |
| SR-07 max 120 minutes | In review | SRR-24, PR #27 |
| SR-08 valid single-day range | Implemented; end-after-start tested, same-day rule **not tested yet** | SRR-15, SRR-23 |
| SR-09 list (filtering missing) | Partly | SRR-18; filtering planned week 4 |
| SR-10 cancel → CANCELLED | Implemented in service; REST endpoint in review | SRR-27; SRR-39, PR #38 |
| SR-11, SR-12 cancel permissions | Not started | Needs CR-3 headers, planned week 4 |
| SR-13 resource ACTIVE/INACTIVE | Not started | Lowest priority |
| SR-14 unknown id → 404 | In review | SRR-39, PR #38 |

## 4. Design

| Artifact | Link |
|---|---|
| Use case, class, state and two sequence diagrams (normal and failure path) | `docs/uml/` |
| Architecture description v1.1 (layers, Docker deployment view) | `docs/architecture.md` |
| ADR-001 Spring Boot + H2 | `docs/adr/ADR-001-spring-boot-h2.md` |
| ADR-002 conflict check under concurrency (per-room lock) | `docs/adr/ADR-002-conflict-check-concurrency.md` |

## 5. Working increment

As of `main` 0075b42 (2026-12-12):

- `POST /api/reservations` (201 / 409 / 400), `GET /api/reservations` (200).
- Opening hours, Sunday closure and time-range validation; per-room lock against double booking.
- Static booking web page (`/`), SRR-20.
- Docker image (multi-stage, non-root) with `HEALTHCHECK`; `docker compose up --build`; `/actuator/health`.
- In review: cancel endpoint and Cancel button (PR #38), 120-minute rule (PR #27).

How to run: see `README.md`.

## 6. TDD evidence

Every rule was added with a failing test committed before the implementation. Examples (red → green commits on `main`):

| Card | Member | Red | Green | What the red test showed |
|---|---|---|---|---|
| SRR-14..17 | Osman | e.g. 974f422 | e9a1ef0 | Domain, service and repository built in 13 red/green pairs |
| SRR-18 | Osman | 7bd3730 | 2e5d6ab | Overlapping booking was not mapped to 409 |
| SRR-19 | İkranur | 434b2df | 7fa0d84 | Cancelling an unknown id did not throw |
| SRR-23 | Hayrunisa | 626ecb4 | ae71410 | Bookings outside opening hours were accepted |
| SRR-27 | İkranur | 2829119 | 10c5730 | Cancel deleted the row instead of setting CANCELLED |
| SRR-34 | Osman | e63de2d | 3c81c5d | 10 simultaneous bookings: expected 1 but was 10 |
| SRR-33 | İkranur | f50acb9 | a095351 | Sunday booking returned 500 instead of 400 |
| SRR-42 | Osman | 726506b | e32d5f5 | `/actuator/health` returned 404 |
| SRR-39 | Hayrunisa | 03f84f8 | 0eb483a | DELETE returned 404 (PR #38, in review) |
| SRR-24 | Sema Nur | 86de817 | (PR #27) | 121-minute booking was accepted (in review) |

PRs are merged with "Create a merge commit", so the red and green commits stay visible in the history.

**Gap:** there are no separate refactor commits yet. Planned: at least one explicit refactor step in week 4 (for example extracting the validation rules from `ReservationService.book()`).

Current test suite: 26 tests on `main` (unit, `@DataJpaTest` repository, MockMvc controller, concurrency, web page, health).

## 7. Continuous integration

- GitHub Actions job `build-and-test` on every push and pull request to `main`: `mvn -B verify`, Docker image build (tagged with version + commit SHA), container smoke test (health UP, POST, GET, Docker `healthy`).
- `main` is protected: 1 approval, required `build-and-test` check, stale approvals dismissed (process improvement #1, 2026-12-06).
- Red builds and their causes: PR #29 first run failed with HTTP 429 from Maven Central inside `docker build` (DEF-02); fixed by a retry in SRR-37.
- History: GitHub → Actions tab of the repository.

## 8. Non-functional requirement checks

| NFR | Target | Status |
|---|---|---|
| NFR-01 performance | p95 ≤ 300 ms, 50 concurrent requests | **Not yet measured**; test planned (week 4) |
| NFR-02 no double booking | 0 overlapping ACTIVE records under 10 simultaneous requests | **Verified** by `ConcurrentBookingTest` (SRR-34) |
| NFR-03 durable state | 100 % of committed changes readable | Partly: `ReservationRepositoryTest`; cancel persistence covered by service tests |
| NFR-04 CI + 80 % coverage | 100 % pass, ≥ 80 % line coverage on `ReservationService` | CI part met on every merge; **coverage not measured** until JaCoCo (SRR-32) |

## 9. Process (Kanban)

- Workflow, WIP limits, Definition of Done and review policy: `docs/kanban-policies.md`.
- Flow metrics (cycle time, throughput, WIP, work item age, bottleneck): `docs/process/flow-metrics.md` (v1 week 1, v2 week 2).
- Week 2 in numbers: 16 cards finished (3.3 per day); median cycle time 23.5 h (week 1: 10.7 h); 5 Review WIP breaches in total.
- Bottleneck: Review. Actions: review-first rule (#2), Review WIP limit 2 → 3 on 2026-12-11 22:37 (#3).
- Process improvements: #1 branch protection (2026-12-06), #2 review-first rule, #3 Review WIP 3. Proposed: cards with *changes requested* go back to In Progress; use the Ready column for refined, unblocked cards.
- Team communication: written daily status in the team chat; no meetings are claimed.

## 10. Defects and risks

- Defect log with three real defects (race condition, CI 429, HTTP 500 instead of 400) and the lesson from each: `docs/testing/defect-log.md` (PR #34).
- Risk register (8 risks; R-06 mitigated by SRR-34): `docs/process/risk-register.md`.

## 11. Remaining scope forecast

| Week | Planned work | Owner |
|---|---|---|
| 4 (12-22 → 12-28) | Merge SRR-24 (120 min) and SRR-39 (cancel endpoint); JaCoCo + coverage (SRR-32); NFR-01 performance test; ≥ 3 integration + ≥ 3 acceptance tests from `scenarios.md`; filtering (SR-09); first refactor step; missing boundary tests for SR-03 and SR-08; test deployment from the versioned image; flow metrics v3 | (to be assigned) |
| 5 (12-29 → 01-04) | Student/administrator cancel rules (SR-11, SR-12) with CR-3 headers; acceptance session with the client role-player; deployment and recovery rehearsal; setup instructions; draft evidence index | (to be assigned) |
| 6 | Release tag, final report, evidence index, demo, individual defense | All |

**Course deadline: 2027-01-01 23:59.** Lowest priority and first to be deferred if time runs out: laboratory-specific hours (SR-05) and resource deactivation (SR-13).

## 12. Individual contributions (each member writes 2–3 sentences)

- **Osman Melih Karadağ:** Set up the project skeleton, CI pipeline and Kanban policies (SRR-4, SRR-5, SRR-6) and built the domain, service, persistence and REST API layers test-first in red/green pairs (SRR-14 to SRR-18), later adding the per-room lock against double bookings (SRR-34) and the health endpoint (SRR-42). Delivered the Docker setup, CI smoke test and versioned image (SRR-35, SRR-37, SRR-42) and the process and design documents (risk register and change log SRR-28, architecture and two ADRs SRR-29/SRR-36, flow metrics v1/v2 SRR-30/SRR-38). Coordinated the board and the review rotation and reviewed teammates' pull requests; used Claude as an assistant for drafting code, tests and documents, and reviewed, ran and committed every step myself.
- **Hayrunisa Öztürk:** Authored the Software Requirements Specification (`docs/requirements/srs.md`, SRR-25) along with stakeholder identification and interview records (`SRR-7`, `SRR-8`), and conducted real-world customer elicitation session 01 (`docs/elicitation/customer-feedback.md`, SRR-41) mapping findings to `SR-02`–`SR-07` and `CR-1`. Implemented core business-hour validation (`SRR-23`) and the `DELETE /api/reservations/{id}` cancellation endpoint (`SRR-39`) following a strict TDD workflow with separate RED and GREEN commits, and built the web booking and cancellation interface (`index.html`, SRR-20). Additionally, performed peer code reviews across concurrency control, architecture, CI workflow, and flow metrics pull requests (#25, #29, #30, #36).
- **Sema Nur Yağcı:** _TODO_
- **İkranur Kara:** _TODO_

## 13. Use of AI tools

All members used AI assistants (Claude, Gemini) for drafting code, tests and documents. Every member records what the AI produced and what they changed or verified; the log is kept in the team chat and will be added as `docs/process/ai-usage-log.md` before the final submission. Pull request descriptions also state AI assistance. This report was drafted with Claude from the repository and Jira data; the team reviewed and completed it.
