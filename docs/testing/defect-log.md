# Defect Log — Study Room and Laboratory Reservation System (SRR)

This log tracks significant defects identified during development, testing, and CI execution, along with their root causes, fixes (linked to real commits and Pull Requests), and regression tests.

## Summary Table

| ID | Date Found | Summary | Related Issue / Risk | Status | Fix / PR |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **DEF-01** | 2026-12-08 | Simultaneous requests for the same room and overlapping time slot caused double booking (race condition) | SRR-34, R-06 | Fixed (Merged) | PR #25 (`3c81c5d`) |
| **DEF-02** | 2026-12-10 | GitHub Actions CI `Build Docker image` step failed with HTTP 429 (`Too Many Requests`) when Maven Wrapper downloaded Maven (recurred on 2026-12-15 PR #47 CI run and 2026-12-17 main CI run #134 `6c573ed`) | SRR-37 (found on PR #29) | Mitigated (retry), recurred; permanent fix deferred | PR #30 (`SRR-37`) |
| **DEF-03** | 2026-12-08 | Business-rule validation failures (`IllegalArgumentException`) returned HTTP `500` instead of HTTP `400` | SRR-33 (SR-04, SR-06, SR-07, SR-08) | Fixed (Merged) | PR #33 (`a095351`) |

---

## Detailed Defect Records

### DEF-01: Concurrent Double Booking Race Condition
- **ID:** DEF-01
- **Date Found:** 2026-12-08
- **How Found:** Identified during concurrency risk analysis (`R-06`) and reproduced via a multi-threaded concurrency test using `CyclicBarrier` in `ConcurrentBookingTest` (`e63de2d`), where 10 concurrent threads (`THREADS = 10`) requested the exact same room and overlapping time slot and multiple bookings succeeded instead of allowing only one.
- **Root Cause:** `ReservationService.book(...)` performed an overlap check (`findByRoomName(...)`) and persisted the new `Reservation` without per-room mutual exclusion, allowing concurrent threads to read an empty conflict set before earlier threads committed.
- **Fix / PR:** Serialized booking validation and persistence per room using a `ConcurrentHashMap<String, ReentrantLock>` (`roomLocks`) inside `ReservationService` (`3c81c5d`, merged into `main` via **PR #25**, merge commit `dc42ae1`; also updated risk `R-06` in `c3f0209`).
- **Regression Test:** `com.group25.reservation.ConcurrentBookingTest` (synchronizes 10 concurrent threads with a `CyclicBarrier` for the same room and time window, asserting that exactly 1 succeeds and 9 fail with `ReservationConflictException`).

### DEF-02: CI Red Build in Docker Build Step Due to Maven Central HTTP 429
- **ID:** DEF-02
- **Date Found:** 2026-12-10
- **How Found:** Observed as a red CI pipeline failure during the **`Build Docker image`** step on **PR #29** (`SRR-36`), where the Maven Wrapper (`./mvnw`) downloading the Maven distribution itself inside `docker build` failed with HTTP `429 Too Many Requests`. Recurrences were observed on **2026-12-15 PR #47 CI run** and **2026-12-17 main CI run #134 (`6c573ed`)**, both of which passed after a manual re-run.
- **Root Cause:** The `docker build` step invoked `./mvnw` to download the Maven distribution directly inside the container build without full immunity to upstream HTTP 429 rate limits (while `cache: maven` was already configured for host Maven steps), and rate-limiting recurred despite the retry mechanism.
- **Fix / PR:** Mitigated via retry in `.github/workflows/ci.yml` under **SRR-37** (**PR #30**, merged) by upgrading GitHub Actions to `v5` and adding a 3-attempt retry loop (30-second delay) around the `Build Docker image` step; recurred on `2026-12-15 PR #47 CI run` and `2026-12-17 main CI run #134 (6c573ed)` (both passed after a manual re-run), and a permanent fix is deferred.
- **Regression Test:** Automated GitHub Actions workflow `.github/workflows/ci.yml` (`mvn -B verify` and the `Build Docker image` + container smoke check executed on every PR and push to `main`), alongside local non-performance test verification (`.\mvnw.cmd -B test -DexcludedGroups=performance`).

### DEF-03: Validation Errors Returning HTTP 500 Instead of HTTP 400
- **ID:** DEF-03
- **Date Found:** 2026-12-08
- **How Found:** Known since 2026-12-08 during the SRS review of PR #23 and documented as a *"Known gap"* in `architecture.md` (with `SRR-33` created then), and reproduced on 2026-12-12 via MockMvc controller testing in `ReservationControllerTest#rejectsSundayReservationWith400` (`f50acb9`), where submitting a Sunday booking returned HTTP `500 Internal Server Error` instead of `400 Bad Request`.
- **Root Cause:** `ReservationService` threw `IllegalArgumentException` for invalid booking rules (opening hours, Sunday closure, invalid time range, duration limits — SR-04, SR-06, SR-07, SR-08), while `ReservationController` only defined an `@ExceptionHandler` for `ReservationConflictException` (`409 Conflict`) and left `IllegalArgumentException` unhandled.
- **Fix / PR:** Added `@ExceptionHandler(IllegalArgumentException.class)` in `ReservationController` to map domain validation failures to HTTP `400 Bad Request` with the error message (`a095351`, merged into `main` via **PR #33**).
- **Regression Test:** `com.group25.reservation.ReservationControllerTest#rejectsSundayReservationWith400` (posts a Sunday reservation payload to `/api/reservations` and asserts HTTP `400 Bad Request` with a non-empty error response body).