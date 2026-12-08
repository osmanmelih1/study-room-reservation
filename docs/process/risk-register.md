# Risk Register

Owner of this file: Osman Melih Karadağ (SRR-28). Reviewed at each checkpoint. Last review: 2026-12-06.

| ID | Risk | Owner | Likelihood | Impact | Mitigation | Status |
|---|---|---|---|---|---|---|
| R-01 | Late real start (2026-12-01) compresses the 6-week plan | Osman | High | High | Narrow MVP, WIP limits (In Progress 4, Review 2), daily written status in team chat | Open |
| R-02 | Review delays block the flow (SRR-7 waited ~2 days for review; Review column held 3 items on 2026-12-06, limit 2) | Osman | High | Medium | Fixed review rotation, "review before starting new work" rule, metric tracked in flow-metrics.md | Open |
| R-03 | New stack versions (Java 25, Spring Boot 4.2) change APIs and package names | Osman | Medium | Medium | Maven Wrapper, CI on the same JDK (Temurin 25), versions pinned in pom.xml | Open |
| R-04 | H2 in-memory DB loses data on restart and differs from a production DB | Osman | Medium | Medium | Documented as an architecture decision (SRR-29); synthetic seed data for demo; Docker setup later | Open |
| R-05 | Simulated client may not reflect real needs | Hayrunisa | Medium | High | Survey with 17 students (Survey-01), requirements review with role-player (SRR-31) | Open |
| R-06 | Two simultaneous bookings can both pass the overlap check (check-then-save is not atomic) | Osman | Medium | High | Decision in ADR-002 (SRR-29); per-room lock in ReservationService.book() with a 10-thread concurrency test (SRR-34). Holds for one running instance only; revisit if we scale out or move to PostgreSQL | Mitigated |
| R-07 | Not every member has an identifiable TDD cycle (brief requirement) | Sema Nur | Medium | High | SRR-23 (Hayrunisa) and SRR-24 (Sema Nur) assigned as TDD cards | Mitigating |
| R-08 | AI-generated content adopted without verification | Osman | Medium | Medium | Every member logs AI use; tests run locally and in CI; reviewer checks content against code | Open |