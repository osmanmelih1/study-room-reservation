# Demo Script — Study Room and Laboratory Reservation System (SRR)

- **Target Duration:** 15 minutes
- **Rehearsal & Delivery:** 24 December 2026
- **Card / Reviewer:** SRR-61 (Reviewer: Hayrunisa)

---

## 1. Time Allocation (15 Minutes Total)

| Time | Duration | Section | Lead / Presenter | Key Focus |
| :--- | :--- | :--- | :--- | :--- |
| **00:00 – 02:00** | 2 min | Problem & System Overview | Osman | SRR scope, architecture, Spring Boot + H2 setup, and core user flows |
| **02:00 – 06:30** | 4.5 min | Core Booking & Validation Rules | İkranur & Hayrunisa | Valid reservation (`201`), overlap conflict (`409`), cancellation/validation rules |
| **06:30 – 10:30** | 4 min | Acceptance Scenarios & Edge Cases | Sema | End-to-end acceptance scenarios (`SRR-48`), state verification via `GET`, concurrency check |
| **10:30 – 13:00** | 2.5 min | CI/CD, Quality & Defect Log | Osman & Sema | Latest test results (`54/54` green), JaCoCo report, `DEF-01`–`DEF-03` & `DEF-02` mitigation notes |
| **13:00 – 15:00** | 2 min | Q&A & Wrap-up | All | Questions from evaluators and closing summary |

---

## 2. Role & Demonstration Ownership

- **Osman:** Introduces the project, repository/release status (`v1.0.0`), architecture highlights, and CI/CD overview.
- **İkranur:** Demonstrates core reservation/domain workflows and rubric evidence traceability (`evidence-index.md`).
- **Hayrunisa:** Demonstrates cancellation/validation rules, `SR-05` laboratory hours (Implemented, `SRR-58` / PR #56), notes that `SR-13` (resource `ACTIVE`/`INACTIVE`) is *Deferred* for the MVP, and walks through relevant documentation updates.
- **Sema:** Demonstrates acceptance scenario execution (`AcceptanceScenariosTest` / `scenarios.md`), verifies API/database state after rejected or conflicting requests, and presents the latest test results (`54/54`) and defect log (`DEF-02`).

---

## 3. Step-by-Step Demo Commands & Walkthrough

1. **Start Services (`docker compose up`)**
   ```bash
   docker compose up -d --build
   ``` 
   Confirm the containers start cleanly and verify service health (`http://localhost:8080/actuator/health` returns `UP`) before opening the UI at `http://localhost:8080`.

2. **UI Booking (Happy Path — `201 Created`)**
   - Open the booking UI in the browser, select `Room A101 (Study Room)`, date `2026-12-29`, time `10:00`–`11:00`, and submit the reservation.
   - Verify the reservation is created (`201 Created`) and appears in the active bookings list.

3. **Overlap Conflict Check (`409 Conflict`)**
   - Submit a second reservation for `Room A101` on `2026-12-29` from `10:30` to `11:30` (overlaps the first one).
   - Verify the system rejects it with `409 Conflict` and that the booking count/state remains unchanged.

   > **Note:** During a live demo, replace the example date with the next weekday (at least one day ahead) so the 15-minute cancellation rule and opening hours still apply.

4. **Cancellation Rules Check**
   - Test cancellation behavior against the active cancellation rules (valid cancellation vs. disallowed/rule-violating cancellation) and verify the updated reservation status and availability.

---

## 4. Plan B (Fallback & Contingency)

- **Live App / Local Port or Startup Issue:** Switch immediately to pre-captured test/API outputs and walk through the request/response flow directly from the codebase and automated tests.
- **Network / Maven Central / HTTP `429` Rate Limit:** Do not wait on external downloads during the demo; rely on pre-cached local dependencies, pre-captured CI run logs, and recorded local test results.
- **Database / State Issue:** Reset or re-run against a clean in-memory/test state (`jdbc:h2:mem:srr`) or deterministic automated tests.
- **Time Overrun:** If discussion runs long before minute 10:30, keep secondary details brief and prioritize **valid booking (`201`) → conflict (`409`) → cancellation rules → latest test & CI evidence**.

---

## 5. Latest Test Results & CI Reference

- **Date / Time:** `2026-12-23 00:22 +03:00` (run by Osman on branch `SRR-61-demo-script-final`, code identical to `main` `5200f97`)
- **Command Run:** `.\mvnw.cmd -B test -DexcludedGroups=performance`
- **Environment:** Java `25.0.5.1`, Spring Boot `v4.2.0`, H2 `2.5.252` (`jdbc:h2:mem:srr`), Windows
- **Result:** **`BUILD SUCCESS`** (`Total time: 20.371 s`)
- **Summary:** **`Tests run: 54, Failures: 0, Errors: 0, Skipped: 0`**
- **Coverage Report:** `jacoco:0.8.14:report` generated (`11` classes analyzed)
- **CI Run Link:** main CI run #176 on `5200f97` (Merge PR #58, 2026-12-22 00:08, green, 1m 43s): `https://github.com/osmanmelih1/study-room-reservation/actions/workflows/ci.yml?query=branch%3Amain`
- **Not included:** `PerformanceNfr01Test` (NFR-01) runs in a separate non-blocking CI step (see `docs/testing/nfr-results.md`).

### Test Breakdown by Class

| Test Class | Tests Run | Failures | Errors | Skipped | Time Elapsed |
| :--- | ---: | ---: | ---: | ---: | ---: |
| `AcceptanceScenariosTest` | 3 | 0 | 0 | 0 | 7.653 s |
| `AppTest` | 1 | 0 | 0 | 0 | 0.447 s |
| `CancellationRulesTest` | 7 | 0 | 0 | 0 | 0.460 s |
| `ConcurrentBookingTest` | 1 | 0 | 0 | 0 | 1.063 s |
| `HealthEndpointTest` | 1 | 0 | 0 | 0 | 0.032 s |
| `LabHoursTest` | 4 | 0 | 0 | 0 | 0.214 s |
| `ReservationControllerTest` | 8 | 0 | 0 | 0 | 0.079 s |
| `ReservationIntegrationTest` | 3 | 0 | 0 | 0 | 0.071 s |
| `ReservationRepositoryTest` | 1 | 0 | 0 | 0 | 0.030 s |
| `ReservationServiceTest` | 18 | 0 | 0 | 0 | 0.252 s |
| `ReservationTest` | 3 | 0 | 0 | 0 | 0.003 s |
| `RoomTest` | 3 | 0 | 0 | 0 | 0.005 s |
| `WebBookingPageTest` | 1 | 0 | 0 | 0 | 0.029 s |
| **Total** | **54** | **0** | **0** | **0** | — |
