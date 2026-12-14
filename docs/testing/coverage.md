# Code Coverage Report (`SRR-32`)

## Summary (`com.group25.reservation`)
- **Instruction Coverage:** 96% (373 / 388 instructions covered, 15 missed)
- **Branch Coverage:** 84% (32 / 38 branches covered, 6 missed)
- **Line Coverage:** 91 lines analyzed (4 lines missed)
- **Method Coverage:** 34 methods analyzed (1 method missed)
- **Classes:** 9 / 9 covered

## NFR-04 — `ReservationService` Coverage
- **Instruction Coverage:** 94% (181 / 191 instructions covered, 10 missed)
- **Branch Coverage:** 79% (19 / 24 branches covered, 5 missed)
- **Line Coverage:** 36 / 38 lines covered (2 missed)
- **Method Coverage:** 8 / 8 methods covered (100%)
- **Method Breakdown:**
  - `validateOpeningHours(LocalDateTime, LocalDateTime)`: 86% instructions, 77% branches, 12 / 14 lines
  - `book(String, String, LocalDateTime, LocalDateTime)`: 100% instructions, 83% branches, 10 / 10 lines
  - `cancel(Long)`: 100% instructions, 5 / 5 lines
  - `getAll()`: 100% instructions, 1 / 1 line

## Source Report
- Generated via `jacoco-maven-plugin` (`0.8.14`) at `target/site/jacoco/index.html` and `target/site/jacoco/com.group25.reservation/ReservationService.html`.
