# Code Coverage Report (`SRR-32`, updated in `SRR-64`)

## Release v1.0.0 Measurement (2026-12-25)

- **Summary:** 2026-12-25, v1.0.0 (`ba696e8`): `ReservationService` line coverage 99% (74/75), 54/54 tests
- **Commit:** `ba696e8` (tag `v1.0.0`)
- **How to Generate:** `.\mvnw.cmd clean verify "-DexcludedGroups=performance"` -> `target/site/jacoco/index.html`
- **Test Result:** 54/54 passed, `BUILD SUCCESS` (Windows, Java `25.0.5.1`)

| Scope | Instructions | Branches | Lines | Methods |
| :--- | :--- | :--- | :--- | :--- |
| All classes (11) | 98.4% (657 / 668) | 92.4% (85 / 92) | 98.0% (144 / 147) | 98.0% (49 / 50) |
| `ReservationService` | 98.5% (390 / 396) | 92.9% (65 / 70) | 98.7% (74 / 75) | 100% (17 / 17) |

- **NFR-04 Status:** `ReservationService` line coverage 99% (74/75) >= 80% -> Pass
- **Not covered:** 1 line in `cancel(Long, String, String)`; 5 missed branches in `cancel` (2), `validateOpeningHours` (1), `isLabRoom` (1) and the room filter of `findReservations` (1).

JaCoCo report row (`target/site/jacoco/jacoco.csv`):

```
GROUP,PACKAGE,CLASS,INSTRUCTION_MISSED,INSTRUCTION_COVERED,BRANCH_MISSED,BRANCH_COVERED,LINE_MISSED,LINE_COVERED,COMPLEXITY_MISSED,COMPLEXITY_COVERED,METHOD_MISSED,METHOD_COVERED
study-room-reservation,com.group25.reservation,ReservationService,6,390,5,65,1,74,5,47,0,17
```

---

## Earlier Baseline (2026-12-14, `SRR-32`)

- **Measurement Date:** 2026-12-14
- **Commit:** `125d35b`
- **How to Generate:** `.\mvnw.cmd verify` -> `target/site/jacoco/index.html`

### Summary (`com.group25.reservation`)
- **Instruction Coverage:** 96% (373 / 388 instructions covered, 15 missed)
- **Branch Coverage:** 84% (32 / 38 branches covered, 6 missed)
- **Line Coverage:** 91 lines analyzed (4 lines missed)
- **Method Coverage:** 34 methods analyzed (1 method missed)
- **Classes:** 9 / 9 covered

### NFR-04 — `ReservationService` Coverage
- **Instruction Coverage:** 94% (181 / 191 instructions covered, 10 missed)
- **Branch Coverage:** 79% (19 / 24 branches covered, 5 missed)
- **Line Coverage:** 36 / 38 lines covered (2 missed)
- **Method Coverage:** 8 / 8 methods covered (100%)
- **NFR-04 Status:** `ReservationService` line coverage 95% (36/38) >= 80% -> Pass
- **Method Breakdown:**
  - `validateOpeningHours(LocalDateTime, LocalDateTime)`: 86% instructions, 77% branches, 12 / 14 lines
  - `book(String, String, LocalDateTime, LocalDateTime)`: 100% instructions, 83% branches, 10 / 10 lines
  - `cancel(Long)`: 100% instructions, 5 / 5 lines
  - `getAll()`: 100% instructions, 1 / 1 line

## Source Report
- Generated via `jacoco-maven-plugin` (`0.8.14`) at `target/site/jacoco/index.html` and `target/site/jacoco/com.group25.reservation/ReservationService.html`.