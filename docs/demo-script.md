# Demo Script — Study Room and Laboratory Reservation System (SRR)

- **Target Duration:** 15 minutes
- **Rehearsal & Delivery:** 24 December 2026
- **Card / Reviewer:** SRR-57 (Reviewer: Hayrunisa)

---

## 1. Time Allocation (15 Minutes Total)

| Time | Duration | Section | Lead / Presenter | Key Focus |
| :--- | :--- | :--- | :--- | :--- |
| **00:00 – 02:00** | 2 min | Problem & System Overview | Osman | SRR scope, architecture, Spring Boot + H2 setup, and core user flows |
| **02:00 – 06:30** | 4.5 min | Core Booking & Validation Rules | İkranur & Hayrunisa | Valid reservation (`201`), overlap conflict (`409`), cancellation/validation rules (`400`) |
| **06:30 – 10:30** | 4 min | Acceptance Scenarios & Edge Cases | Sema | End-to-end acceptance scenarios (`SRR-48`), state verification via `GET`, concurrency check |
| **10:30 – 13:00** | 2.5 min | CI/CD, Quality & Defect Log | Osman & Sema | Latest test results (50/50 green), JaCoCo report, `DEF-01`–`DEF-03` & `DEF-02` mitigation notes |
| **13:00 – 15:00** | 2 min | Q&A & Wrap-up | All | Questions from evaluators and closing summary |

---

## 2. Role & Demonstration Ownership

- **Osman:** Introduces the project, repository/release status (`v1.0.0`), architecture highlights, and CI/CD overview.
- **İkranur:** Demonstrates core reservation/domain workflows and rubric evidence traceability (`evidence-index.md`).
- **Hayrunisa:** Demonstrates cancellation/validation rules (and `SR-05` lab-hour status, implemented or marked *Deferred*) and walks through relevant documentation updates.
- **Sema:** Demonstrates acceptance scenario execution (`AcceptanceScenariosTest` / `scenarios.md`), verifies API/database state after rejected or conflicting requests, and presents the latest test results and defect log (`DEF-02`).

---

## 3. Plan B (Fallback & Contingency)

- **Live App / Local Port or Startup Issue:** Switch immediately to a pre-recorded screen capture of the happy-path and error-path flows, while walking through the underlying request/response behavior from the codebase and automated tests.
- **Network / Maven Central / HTTP `429` Rate Limit:** Do not wait on external downloads during the demo; rely on pre-cached local dependencies, pre-captured CI run logs, and the local test output recorded below.
- **Database / State Issue:** Use a fresh in-memory H2 run (`jdbc:h2:mem:srr`) or fall back to deterministic `MockMvc` / automated test execution results.
- **Time Overrun:** If discussion runs long before minute 10:30, shorten secondary navigation and prioritize **valid booking (`201`) → conflict (`409`) → validation rejection (`400`) → latest test & CI evidence**.

---

## 4. Latest Test Results

- **Date / Time:** `2026-12-19 22:59 +03:00`
- **Command Run:** `.\mvnw.cmd -B test -DexcludedGroups=performance`
- **Environment:** Java `25.0.5.1`, Spring Boot `v4.2.0`, H2 `2.5.252` (`jdbc:h2:mem:srr`)
- **Result:** **`BUILD SUCCESS`** (`Total time: 21.589 s`)
- **Summary:** **`Tests run: 50, Failures: 0, Errors: 0, Skipped: 0`**
- **Coverage Report:** `jacoco:0.8.14:report` generated (`11` classes analyzed)

### Test Breakdown by Class

| Test Class | Tests Run | Failures | Errors | Skipped | Time Elapsed |
| :--- | ---: | ---: | ---: | ---: | ---: |
| `AcceptanceScenariosTest` | 3 | 0 | 0 | 0 | 11.08 s |
| `AppTest` | 1 | 0 | 0 | 0 | 1.079 s |
| `CancellationRulesTest` | 7 | 0 | 0 | 0 | 0.989 s |
| `ConcurrentBookingTest` | 1 | 0 | 0 | 0 | 1.109 s |
| `HealthEndpointTest` | 1 | 0 | 0 | 0 | 0.048 s |
| `ReservationControllerTest` | 8 | 0 | 0 | 0 | 0.133 s |
| `ReservationIntegrationTest` | 3 | 0 | 0 | 0 | 0.118 s |
| `ReservationRepositoryTest` | 1 | 0 | 0 | 0 | 0.303 s |
| `ReservationServiceTest` | 18 | 0 | 0 | 0 | 0.375 s |
| `ReservationTest` | 3 | 0 | 0 | 0 | 0.007 s |
| `RoomTest` | 3 | 0 | 0 | 0 | 0.006 s |
| `WebBookingPageTest` | 1 | 0 | 0 | 0 | 0.059 s |
| **Total** | **50** | **0** | **0** | **0** | — |