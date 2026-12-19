# Integrated Progress Report — Week 3

- **Project:** Study Room and Laboratory Reservation System (Group 25, Kanban)
- **Team:** Osman Melih Karadağ, Hayrunisa Öztürk, Sema Nur Yağcı, İkranur Kara
- **Jira:** SRR-43 · **Repository:** https://github.com/osmanmelih1/study-room-reservation
- **Project start:** 2026-12-01 · **Week 3 checkpoint:** 2026-12-21
- **Status of this document:** data as of 2026-12-19 22:30 (TR), `main` 034a62d. A first draft was opened on 2026-12-12 (PR #39) and updated with the work of 12–19 December.

This report explains decisions and outcomes and links to the versioned artifacts in the repository instead of repeating them.

## 1. Summary

| Week-3 checkpoint item (course guide) | Status | Evidence |
|---|---|---|
| Updated feasibility, requirements and design | Done | §2, §3, §4 |
| Working increment | Done: book, list with filters, cancel with role rules, web page, Docker image with health check | §5 |
| TDD and CI history | Done: every member has at least one red/green cycle on `main`; CI on every PR and push | §6, §7 |
| Initial measurable NFR checks | Done: NFR-01 to NFR-04 checked (NFR-01 with a machine-dependency caveat) | §8 |
| Remaining scope forecast | Done | §11 |
| Introduction of an approved requirement change | Done: CR-2 and CR-3 implemented | §3.2 |

Several week-4 and week-5 items were finished early: the CR-3 rule change with regression tests (SRR-52), the first test deployment and a recovery rehearsal from the versioned image (SRR-49), a client acceptance session (SRR-53), setup instructions (SRR-54) and two more process improvements (§9).

## 2. Feasibility update

The real project start was 2026-12-01 (risk R-01). The plan was compressed and the MVP narrowed to the core booking workflow. After almost three weeks:

- **Done:** all MVP system requirements except SR-05 (laboratory hours) and SR-13 (resource ACTIVE/INACTIVE).
- **Behind or open:** SR-05 and SR-13 (lowest priority, see §11); the recurring CI rate-limit defect DEF-02 has only a retry mitigation.
- **Team plan:** final submission on 2026-12-24, with 25–31 December as buffer before the course deadline (2027-01-01 23:59).

The MVP is feasible within the 6 weeks. SR-05 and SR-13 are the first items to be deferred if time runs out.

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
| CR-2 | Cancelling keeps the record with status CANCELLED instead of deleting it | Accepted | Implemented (SRR-27). Changed an existing implemented rule (SRR-19 deleted the row); SRR-19 tests were updated on purpose |
| CR-3 | Caller headers `X-Student-Id` / `X-User-Role`, student cancels only own reservation ≥ 15 min before start, admin override, repeat cancel → 409 | Accepted | Implemented (SRR-52, PR #49): changed the existing cancel rule; earlier cancel tests were updated and new regression tests added (`CancellationRulesTest`) |

Full log: `docs/requirements/change-log.md`.

### 3.3 Implementation status of system requirements

| Requirement | Status | Evidence |
|---|---|---|
| SR-01 book (201) | Implemented | SRR-18 |
| SR-02 overlap → 409 | Implemented | SRR-16, SRR-18, SRR-34 |
| SR-03 adjacent slots allowed | Implemented and tested (both directions) | SRR-45, SRR-47 |
| SR-04, SR-06 opening hours, Sunday closed | Implemented | SRR-23, SRR-33 |
| SR-05 laboratory hours | Planned | Lowest priority (§11) |
| SR-07 max 120 minutes | Implemented | SRR-24 |
| SR-08 valid single-day range | Implemented; cross-day and null start/end tested | SRR-45, SRR-47 |
| SR-09 list with date / room / status filters | Implemented | SRR-47 |
| SR-10 cancel → CANCELLED | Implemented | SRR-27, SRR-39 |
| SR-11, SR-12 cancel permissions | Implemented | SRR-52 |
| SR-13 resource ACTIVE/INACTIVE | Planned | Lowest priority (§11) |
| SR-14 unknown id → 404 | Implemented | SRR-39 |
| SR-15 repeat cancel → 409 | Implemented | SRR-52 |

## 4. Design

| Artifact | Link |
|---|---|
| Use case, class, state and two sequence diagrams (normal and failure path) | `docs/uml/` |
| Architecture description v1.1 (layers, Docker deployment view) | `docs/architecture.md` |
| ADR-001 Spring Boot + H2 | `docs/adr/ADR-001-spring-boot-h2.md` |
| ADR-002 conflict check under concurrency (per-room lock) | `docs/adr/ADR-002-conflict-check-concurrency.md` |

Design changes in week 3: an injected `java.time.Clock` (Europe/Istanbul) so the 15-minute cancellation rule can be tested deterministically (SRR-52), and validation rules extracted from `ReservationService.book()` into helper methods (SRR-45 refactor).

## 5. Working increment

As of `main` 034a62d (2026-12-18):

- `POST /api/reservations` (201 / 400 / 409), `GET /api/reservations` with optional `date`, `room`, `status` filters (200 / 400), `DELETE /api/reservations/{id}` (204 / 403 / 404 / 409).
- Opening hours, Sunday closure, 120-minute limit, single-day range; per-room lock against double booking; student/admin cancellation rules.
- Static booking web page (`/`) with booking form, list and Cancel button that sends the caller headers.
- Docker image (multi-stage, non-root, version label) with `HEALTHCHECK`; `docker compose up --build`; `/actuator/health`.
- Test deployment of image `0.1.0-e590690` and recovery rehearsal (container killed and restarted; container removed and redeployed, healthy again after 4.9 s): `docs/ops/deployment.md` (SRR-49).

How to run: `README.md` and `docs/setup.md`.

## 6. TDD evidence

Rules were added with a failing test committed before the implementation. Full table: `docs/testing/tdd-evidence.md`. Examples (red → green commits on `main`):

| Card | Member | Red | Green | What the red test showed |
|---|---|---|---|---|
| SRR-14..17 | Osman | e.g. 974f422 | e9a1ef0 | Domain, service and repository built in 13 red/green pairs |
| SRR-18 | Osman | 7bd3730 | 2e5d6ab | Overlapping booking was not mapped to 409 |
| SRR-19 | İkranur | 434b2df | 7fa0d84 | Cancelling an unknown id did not throw |
| SRR-23 | Hayrunisa | 626ecb4 | ae71410 | Bookings outside opening hours were accepted |
| SRR-24 | Sema Nur | 86de817 | d8a70a3 | A 121-minute booking was accepted |
| SRR-27 | İkranur | 2829119 | 10c5730 | Cancel deleted the row instead of setting CANCELLED |
| SRR-33 | İkranur | f50acb9 | a095351 | Sunday booking returned 500 instead of 400 |
| SRR-34 | Osman | e63de2d | 3c81c5d | 10 simultaneous bookings: expected 1 but was 10 |
| SRR-39 | Hayrunisa | 03f84f8 | 0eb483a | DELETE /api/reservations/{id} returned 404 |
| SRR-42 | Osman | 726506b | e32d5f5 | `/actuator/health` returned 404 |
| SRR-47 | Hayrunisa | f07d2d1 | df31cef | GET ignored the date / room / status filters |

**Refactor step:** SRR-45 added boundary tests first (5986e3d) and then extracted `validateDuration` / `ensureRoomAvailable` from `ReservationService.book()` in a separate refactor commit (866101d) with all tests green.

**Honest notes from review:**
- SRR-52: the red commit (a4d017d) failed for the wrong reason (a test helper read the id from "A101"). When the corrected test was run on the code before the feature, 3 tests failed for the expected reason (204 instead of 403/409). This is recorded in `tdd-evidence.md`.
- SRR-48: the first "red" commit (e44a935) failed on purpose with a wrong expected status, so it is not counted as a TDD cycle and is not in `tdd-evidence.md`. The acceptance tests themselves are valid.

PRs are merged with "Create a merge commit", so red, green and refactor commits stay visible in the history.

Current test suite: 50 tests in the blocking CI step (unit, `@DataJpaTest`, MockMvc controller, integration, acceptance scenarios, concurrency, cancellation rules, web page, health) plus the NFR-01 performance test in a separate non-blocking step.

## 7. Continuous integration

- GitHub Actions job `build-and-test` on every push and pull request to `main`: `mvn -B verify -DexcludedGroups=performance`, a non-blocking NFR-01 step, Docker image build (tagged with version + commit SHA, 3 attempts), container smoke test (health UP, POST, GET, Docker `healthy`).
- `main` is protected: 1 approval, required `build-and-test` check, stale approvals dismissed (process improvement #1, 2026-12-06).
- Red builds and their causes: DEF-02, HTTP 429 from Maven Central while `mvnw` downloads Maven inside `docker build`. First seen on PR #29 (2026-12-10), mitigated by a retry (SRR-37), recurred on the PR #47 run (2026-12-15) and main run #134 (2026-12-17); both passed after a manual re-run. A permanent fix is deferred (`docs/testing/defect-log.md`).
- History: GitHub → Actions tab of the repository.

## 8. Non-functional requirement checks

| NFR | Target | Result |
|---|---|---|
| NFR-01 performance | p95 ≤ 300 ms, 50 concurrent requests | p95 209 ms on a developer laptop (commit 0ec279c); in a 4-core cloud container 3 of 4 runs exceeded 300 ms. Machine-dependent, so it runs in a separate non-blocking CI step (`docs/testing/nfr-results.md`, SRR-44) |
| NFR-02 no double booking | 0 overlapping ACTIVE records under 10 simultaneous requests | Verified by `ConcurrentBookingTest` (SRR-34) |
| NFR-03 durable state | 100 % of committed changes readable | Verified by repository and integration tests (SRR-17, SRR-46). Limit: H2 is in-memory, so data is lost on container restart (seen in the SRR-49 recovery rehearsal, ADR-001) |
| NFR-04 CI + 80 % coverage | 100 % pass, ≥ 80 % line coverage on `ReservationService` | CI green on every merge; `ReservationService` 95 % line coverage measured on 2026-12-14 (`docs/testing/coverage.md`, SRR-32) |

## 9. Process (Kanban)

- Workflow, WIP limits, Definition of Ready and Done, review policy and review checklist: `docs/kanban-policies.md`.
- Flow metrics: `docs/process/flow-metrics.md` (v1 week 1, v2 week 2, v3 week 3).
- Week 3 in numbers (2026-12-12 16:00 → 2026-12-17 18:00): 17 cards finished (about 3.3 per day); median cycle time 6.9 h (week 2: 23.5 h, week 1: 10.7 h); 1 Review WIP breach (week 2: 4).
- Process improvements:
  - #1 branch protection (2026-12-06);
  - #2 review-first rule;
  - #3 Review WIP limit 2 → 3 (2026-12-11);
  - #4 Ready column, pull only from Ready, changes requested → back to In Progress, merge on the day of approval (2026-12-13). Effect: 0 of 11 cards pulled without Ready, 12 of 13 PRs merged on their approval day;
  - #5 review checklist and "back to Review after fixes" (2026-12-17), after PRs #44, #49 and #50 were approved with problems found only later. The effect will be measured in the final report.
- New bottleneck: review quality rather than review waiting time.
- Team communication: written daily status in the team chat; no meetings are claimed.

## 10. Defects and risks

- Defect log with three real defects (race condition, CI 429 with recurrences, HTTP 500 instead of 400) and the lesson from each: `docs/testing/defect-log.md`.
- Risk register (8 risks; R-06 mitigated by SRR-34): `docs/process/risk-register.md`.
- Deployment findings from SRR-49: data loss on restart (H2), no restart policy, image not pushed to a registry (`docs/ops/deployment.md`).

## 11. Remaining scope forecast

| Dates | Planned work | Owner |
|---|---|---|
| 2026-12-20 | New review rotation for 21–27 December | Osman |
| 2026-12-21 → 12-23 | Evidence index, final report, AI usage log (`docs/process/ai-usage-log.md`), release v1.0.0 (pom version + Git tag) (SRR-55); support tasks split among members | Osman, all |
| 2026-12-24 | Demo rehearsal and submission | All |
| 2026-12-25 → 12-31 | Buffer | — |

**Course deadline: 2027-01-01 23:59.** SR-05 (laboratory hours) and SR-13 (resource deactivation) remain Planned. If they are not done by 2026-12-23 they are recorded as deferred in the SRS and the final report.

## 12. Individual contributions (each member writes 2–3 sentences)

- **Osman Melih Karadağ:** Set up the project skeleton, CI pipeline and Kanban policies (SRR-4, SRR-5, SRR-6) and built the domain, service, persistence and REST API layers test-first in red/green pairs (SRR-14 to SRR-18), later adding the per-room lock against double bookings (SRR-34) and the health endpoint (SRR-42). Delivered the Docker setup, CI smoke test and versioned image (SRR-35, SRR-37, SRR-42), the first test deployment and recovery rehearsal (SRR-49) and the process and design documents (risk register and change log SRR-28, architecture and two ADRs SRR-29/SRR-36, flow metrics v1–v3 SRR-30/SRR-38/SRR-51, this report SRR-43). Coordinated the board and the review rotation and reviewed teammates' pull requests; used Claude as an assistant for drafting code, tests and documents, and reviewed, ran and committed every step myself.
- **Hayrunisa Öztürk:** Authored the Software Requirements Specification (`docs/requirements/srs.md`, SRR-25) along with stakeholder identification and interview records (`SRR-7`, `SRR-8`), and conducted real-world customer elicitation session 01 (`docs/elicitation/customer-feedback.md`, SRR-41) mapping findings to `SR-02`–`SR-07` and `CR-1`. Implemented core business-hour validation (`SRR-23`) and the `DELETE /api/reservations/{id}` cancellation endpoint (`SRR-39`) following a strict TDD workflow with separate RED and GREEN commits, and built the web booking and cancellation interface (`index.html`, SRR-20). Additionally, performed peer code reviews across concurrency control, architecture, CI workflow, and flow metrics pull requests (#25, #29, #30, #36).
- **Sema Nur Yağcı (Test Lead):** Authored the initial test strategy (`SRR-10`) and conducted the student elicitation survey (`SRR-9`). Implemented and verified the 120-minute maximum reservation duration rule using TDD (`SRR-24`, red commit `86de817` / green commit `d8a70a3`). Configured JaCoCo (`0.8.14`) coverage reporting, compiled the red/green commit evidence table, and verified NFR-04 compliance (`ReservationService` 95% line coverage) (`SRR-32`).
- **İkranur Kara:** İkranur Kara contributed to requirements quality assurance, backend validation, and defect documentation. She organised and documented the independent peer review of SRS v1.0 conducted by Azra Özbilgin (`SRR-31`, `review-01.md`) and incorporated `CR-3` updates into `srs.md` v1.1 and `change-log.md`. She also implemented the REST `@ExceptionHandler` mapping domain validation errors to HTTP 400 (`SRR-33`) with MockMvc regression tests and documented project defects with commit/PR traceability in `docs/testing/defect-log.md` (`SRR-40`).

The texts of Hayrunisa, Sema Nur and İkranur were written by each member on 12–14 December; their later week-3 cards are listed in §3, §6 and §8 (Hayrunisa SRR-45, SRR-47, SRR-53; Sema Nur SRR-48 and the DEF-02 update; İkranur SRR-44, SRR-46, SRR-52, SRR-54).

## 13. Use of AI tools

All members used AI assistants (Claude, Gemini) for drafting code, tests and documents. Every member records what the AI produced and what they changed or verified; the entries are collected in the team chat and will be added as `docs/process/ai-usage-log.md` with the final submission (SRR-55). Pull request descriptions also state AI assistance. This report was drafted with Claude from the repository and Jira data; the team reviewed and completed it.
