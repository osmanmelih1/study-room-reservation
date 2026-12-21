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
- **Hayrunisa:** Demonstrates cancellation/validation rules (and `SR-05` lab-hour status, implemented via `SRR-58` / PR #56; notes `SR-13` is *Deferred* for MVP because it is not needed for MVP and there is no admin UI) and walks through relevant documentation updates.
- **Sema:** Demonstrates acceptance scenario execution (`AcceptanceScenariosTest` / `scenarios.md`), verifies API/database state after rejected or conflicting requests, and presents the latest test results (`54/54`) and defect log (`DEF-02`).

---

## 3. Step-by-Step Demo Commands & Walkthrough

1. **Start Services (`docker compose up`)**
   ```bash
   docker compose up -d --build