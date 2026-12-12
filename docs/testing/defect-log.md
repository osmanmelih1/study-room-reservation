# Defect Log — Study Room and Laboratory Reservation System (SRR)

This log tracks significant defects identified during development, testing, and CI execution, along with their root causes, fixes (linked to real commits and Pull Requests), and regression tests.

## Summary Table

| ID | Date Found | Summary | Related Issue / Risk | Status | Fix / PR |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **DEF-01** | 2026-12-08 | Simultaneous requests for the same room and overlapping time slot caused double booking (race condition) | SRR-34, R-06 | Fixed (Merged) | PR #25 (`3c81c5d`) |
| **DEF-02** | 2026-12-10 | GitHub Actions CI Docker build step failed with HTTP 429 (`Too Many Requests`) from Maven Central | SRR-37 (found on PR #29) | Fixed (Merged) | PR #30 (`SRR-37`) |
| **DEF-03** | 2026-12-08 | Business-rule validation failures (`IllegalArgumentException`) returned HTTP `500` instead of HTTP `400` | SRR-33 (SR-04, SR-06, SR-07, SR-08) | Fixed (Merged) | PR #33 (`a095351`) |

---

## Detailed Defect Records

### DEF-01: Concurrent Double Booking Race Condition
- **ID:** DEF-01
- **Date Found:** 2026-12-08
- **How Found:** Identified during concurrency risk analysis (`R-06`) and reproduced via multi-threaded fault injection in `ConcurrentBookingTest` (`e63de2d`), where two concurrent threads requested the exact same room and overlapping time slot and both succeeded instead of rejecting the second request.
- **Root Cause:** `ReservationService.book(...)` performed an overlap check (`findByRoomName(...)`) and persisted the new `Reservation` without per-room mutual exclusion, allowing two concurrent threads to read an empty conflict set before either committed.
- **Fix / PR:** Serialized booking validation and persistence per room using a `ConcurrentHashMap<String, Object>` lock (`roomLocks`) inside `ReservationService` (`3c81c5d`, merged into `main` via **PR #25**, merge commit `dc42ae1`; also updated risk `R-06` in `c3f0209`).
- **Regression Test:** `com.group25.reservation.ConcurrentBookingTest` (verifies that out of concurrent conflicting booking attempts for the same room and time window, exactly one succeeds and the rest fail with `ReservationConflictException`).

### DEF-02: CI Red Build in Docker Build Step Due to Maven Central HTTP 429
- **ID:** DEF-02
- **Date Found:** 2026-12-10
- **How Found:** Observed as a red CI pipeline failure during the **Docker build step** on **PR #29** (`SRR-36`), where Maven dependency resolution inside `docker build` failed with HTTP `429 Too Many Requests` from `repo.maven.apache.org`.
- **Root Cause:** The CI workflow executed `docker build` without retry resilience or pre-warmed Maven dependency handling against transient upstream rate limits on Maven Central during container builds.
- **Fix / PR:** Updated `.github/workflows/ci.yml` under **SRR-37** (**PR #30**, merged) to upgrade GitHub Actions to `v5`, enable Maven caching (`cache: maven`), and add retry handling for the Docker build step.
- **Regression Test:** Automated GitHub Actions workflow `.github/workflows/ci.yml` (`mvn -B verify` and Docker image build + smoke check executed on every PR and push to `main`).

### DEF-03: Validation Errors Returning HTTP 500 Instead of HTTP 400
- **ID:** DEF-03
- **Date Found:** 2026-12-08
- **How Found:** Known since initial domain validation implementation (`SRR-23` / documented in SRS v1.0 Section 5 *Implementation Alignment Note*) and reproduced via MockMvc controller testing in `ReservationControllerTest#rejectsSundayReservationWith400` (`f50acb9`), where submitting a Sunday booking returned HTTP `500 Internal Server Error` instead of `400 Bad Request`.
- **Root Cause:** `ReservationService` threw `IllegalArgumentException` for invalid booking rules (opening hours, Sunday closure, invalid time range, duration limits — SR-04, SR-06, SR-07, SR-08), while `ReservationController` only defined an `@ExceptionHandler` for `ReservationConflictException` (`409 Conflict`) and left `IllegalArgumentException` unhandled.
- **Fix / PR:** Added `@ExceptionHandler(IllegalArgumentException.class)` in `ReservationController` to map domain validation failures to HTTP `400 Bad Request` with the error message (`a095351`, merged into `main` via **PR #33**).
- **Regression Test:** `com.group25.reservation.ReservationControllerTest#rejectsSundayReservationWith400` (posts a Sunday reservation payload to `/api/reservations` and asserts HTTP `400 Bad Request` with a non-empty error response body).