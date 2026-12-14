# TDD Evidence (`SRR-32`)

## Test Suite Execution
- **Command:** `.\mvnw.cmd test jacoco:report`
- **Result:** 29 / 29 tests passing (`Failures: 0, Errors: 0, Skipped: 0`)
- **Covered Test Suites:**
  - `ReservationServiceTest` (11 tests)
  - `ReservationControllerTest` (6 tests)
  - `ReservationTest` (3 tests)
  - `RoomTest` (3 tests)
  - `WebBookingPageTest` (1 test)
  - `ReservationRepositoryTest` (1 test)
  - Additional concurrency / endpoint / NFR suites (`ConcurrentBookingTest`, `HealthEndpointTest`, `PerformanceNfr01Test`)

## Coverage & NFR-04 Verification
- Configured `jacoco-maven-plugin` (`0.8.14`) in `pom.xml` to instrument tests and produce HTML/exec coverage reports.
- Verified `com.group25.reservation` package coverage (96% instruction, 84% branch) and `ReservationService` NFR-04 metrics (36 / 38 lines covered, 94% instruction, 79% branch, 100% methods).
