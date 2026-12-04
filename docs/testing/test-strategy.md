# Test Strategy

- **Project:** Study Room and Laboratory Reservation (Group 25)
- **Owner:** Sema Nur Yağcı (Test Lead)
- **Jira:** SRR-10
- **Status:** Draft v0.1

## 1. Scope
Core business rules in the domain package (opening hours, interval overlap, adjacent intervals, reservation duration, cancellation authority, quotas, and concurrency handling) are developed strictly using Test-Driven Development (TDD) as plain Java classes independent of the Spring web context.

## 2. TDD Process and Evidence Format
Every core business rule follows the **Red -> Green -> Refactor** cycle:
1. **Red:** Write a failing unit test first against minimal stub behavior and capture the assertion failure output before implementing the logic.
2. **Green:** Write the simplest code required to pass the failing test and save the passing output.
3. **Refactor:** Clean up code and test structure while keeping all tests green (or document why no refactoring was needed).

- **Git tags:** `tdd/SRR-N-red`, `tdd/SRR-N-green`, `tdd/SRR-N-refactor`
- **Quota:** At least 5 documented TDD cycles across the project, with at least 1 cycle completed by each team member.
- **Evidence record (`docs/testing/tdd-evidence/SRR-N.md`):** Must include Work Item / Requirement ID, test class and method description, Red commit SHA + failure output log, Green commit SHA + passing output log, and Refactor commit SHA (or justification). Red commits remain on feature branches and are never merged into `main` while failing.

## 3. Test Levels
- **Unit Tests (JUnit 5):** Fast, isolated tests covering domain rules without starting Spring or H2.
- **Integration Tests (>= 3):** Spring Data JPA persistence on embedded H2 database (`@DataJpaTest` / `@SpringBootTest`) and REST controller endpoints (availability persistence, cancellation endpoint, and competing concurrent requests).
- **Acceptance Tests (>= 3):** End-to-end API-level scenarios verifying normal reservation flow, conflict rejection, and cancellation/admin rules.

## 4. Test Coverage Categories and Mandatory Cases
Tests must cover valid behavior, invalid inputs, boundary values, authorization checks, and reservation state transitions (`ACTIVE`, `CANCELLED`, `COMPLETED`). Mandatory domain cases:
- **Adjacent intervals:** e.g., `10:00-11:00` and `11:00-12:00` for the same room must be accepted without conflict.
- **Invalid duration:** Zero, negative, or durations exceeding the allowed maximum must be rejected (`INVALID_DURATION`).
- **Cancelled reservations:** Cancelling a reservation transitions its status to `CANCELLED` and frees the time slot for subsequent bookings.
- **Competing simultaneous requests:** Two concurrent requests targeting the same resource and overlapping interval must result in exactly one `ACTIVE` reservation and one `SLOT_TAKEN` rejection.

## 5. Naming Conventions and Test Data
- **Naming:** Test methods use descriptive behavior names without `test` prefixes, e.g., `allowsAdjacentTimeSlots`, `rejectsOverlappingReservation`, `rejectsDurationExceedingMaximum`.
- **Synthetic Data Only:** No real student names, IDs, or personal data may appear in tests. Each integration test sets up and cleans up its own state (e.g., via `@Transactional`).

## 6. Code Coverage Target
- **Tool:** JaCoCo (`mvn verify`).
- **Target:** At least **80% line coverage** on the core `domain` package.
- **Exclusions:** Framework bootstrap classes (e.g., `*Application.java`), DTOs/configuration boilerplate, and generated code. Coverage will be tracked in `docs/testing/coverage.md` without writing assertion-free tests to inflate metrics.

## 7. Fault Injection Check
On an isolated branch (`SRR-N-fault-injection`, never merged to `main`), a deliberate defect will be injected into a core rule (such as inverting a boundary comparison in `TimeSlot.overlaps`), `mvn test` will be executed to verify that automated tests catch the fault, and the change will be reverted with evidence documented in `docs/testing/fault-injection.md`.

## 8. Continuous Integration (CI)
GitHub Actions runs `mvn test` automatically on every `push` and `pull_request` using Java 25 and embedded H2. Pull requests cannot be merged if CI is red or without a meaningful teammate review; `main` must remain green at all times.

## 9. Handling Requirement Changes
When a requirement changes (such as CR-1 or CR-2):
1. Record the original acceptance criterion and original test behavior in the evidence log.
2. Update or add tests to reflect the new rule (following Red -> Green) while preserving unaffected tests.
3. Run the full test suite and record regression results showing which tests were intentionally modified and that all remaining tests pass.
