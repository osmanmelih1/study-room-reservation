# Test Strategy — Study Room and Laboratory Reservation System (SRR)

## 1. Purpose and Scope
This document defines the Test-Driven Development (TDD) workflow, test levels, coverage expectations, fault injection practices, CI checks, and change-handling rules for the Study Room and Laboratory Reservation System (`SRR`, Group 25).

### Core Coverage Scope
All current source classes reside under `com.group25.reservation` (there is no separate `domain` package yet).
* **Included in core scope:** `Room`, `Reservation`, `ReservationService`, and the reservation domain exceptions (such as `ReservationConflictException` and any additional domain exception classes).
* **Excluded from core scope:** `App` (`App.java`, application bootstrap/entry point) and `ReservationRepository` (Spring Data repository interface).
* **Coverage target:** Aim for at least 80% line coverage across the core classes listed above. Note: **JaCoCo plugin to be added (follow-up card)**; until configured in `pom.xml`, coverage is tracked via test assertions and follow-up tooling.

## 2. TDD Workflow and Evidence Rules
Every feature or bug fix developed under TDD follows the standard Red–Green–Refactor cycle:
1. **Red:** Write a failing automated test covering the intended behavior before changing production code, and commit it.
2. **Green:** Implement the minimal production code required to make the test pass, and commit it.
3. **Refactor:** Clean up duplicated or unclear logic while keeping all tests passing.

### TDD Evidence and Historical Cycles
* `docs/testing/tdd-evidence/` and `tdd/SRR-N-*` Git tags do not exist yet in the repository.
* Existing completed/active cycles (`SRR-14`, `SRR-15`, `SRR-16`, `SRR-17`, `SRR-19`) already have red and green commits in Git history that can be referenced as evidence.
* Keep this evidence rule in place; a dedicated follow-up card will be created to backfill `docs/testing/tdd-evidence/` artifacts from the real commits without creating new tags backdated in the past.

### Branch and Merge Commit Policy
* Work on feature branches named `SRR-<number>-<short-name>` and prefix commit messages with `SRR-<number>:`.
* Direct commits to `main` are not allowed; changes merge into `main` via Pull Request using **Create a merge commit**.
* Because merges use **Create a merge commit**, red commits from feature branches can appear in `main` history. The tip of `main` must always be green; red commits only appear inside merged feature branches.

## 3. Test Levels and Mandatory Test Cases
* **Unit tests (JUnit 5):** Verify isolated rules on `Room`, `Reservation`, and `ReservationService` (including `Reservation.overlapsWith` time-interval overlap logic, conflict rejection via `ReservationConflictException`, and current cancellation behavior).
* **Integration / persistence tests:** Verify `ReservationService` and `ReservationRepository` interaction with the configured test database/Spring context where applicable.

### Current vs. Planned Behavior
To keep this strategy aligned with the actual codebase:
* **Current behavior:** Cancelling a reservation deletes the row, and overlapping/conflicting bookings throw `ReservationConflictException`.
* **Planned behavior (to be added with follow-up cards):** Reservation lifecycle statuses (`ACTIVE`, `CANCELLED`, `COMPLETED`) and specific error codes (`SLOT_TAKEN`, `INVALID_DURATION`) are marked as **planned** and will be covered by tests as their corresponding cards are implemented.

## 4. Fault Injection and Edge Cases
Inject faults deliberately during testing to verify failure handling and guardrails:
* **Overlap fault:** Test boundary, adjacent, enclosing, and overlapping time intervals against `Reservation.overlapsWith(...)` and verify conflicting bookings throw `ReservationConflictException`.
* **Invalid inputs and repository failures:** Test invalid time ranges/parameters and simulated persistence/repository errors to ensure clean exceptions and no partial state corruption.

## 5. Local and CI Execution Commands
* **Local execution (Windows):** Run `.\mvnw.cmd test` from the repository root.
* **CI execution (GitHub Actions):** Runs `mvn -B verify` using Java 25 (Eclipse Temurin) on `ubuntu-latest`.

## 6. Handling Requirement and Scope Changes
When requirements or scope change (such as new reservation rules, status transitions, or error codes):
1. Update the relevant requirement/design notes and link the corresponding `SRR` card.
2. Add or adjust failing TDD tests first (**Red**) to reflect the new rule, then update production code (**Green**).
3. Update this test strategy if test scope, commands, or planned/implemented statuses change, and document any deviations in the PR.