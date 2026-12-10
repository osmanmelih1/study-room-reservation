# Change Log

Baseline: requirement candidates RC-01 to RC-06 from Interview-01 (2026-12-04).

| Request ID | Date | Requester | Reason | Affected requirements | Impact | Decision | Implementation status |
|---|---|---|---|---|---|---|---|
| CR-1 | 2026-12-04 | Simulated administrator (Interview-01, Q7/Q8) | Fair access, discourage no-shows: max 3 reservations per student per week | RC-06 | New rule in ReservationService + tests; affects booking flow | Deferred (not in MVP). Survey-01 (2026-12-06): 13 of 17 students (76.5%) strongly disagree. Proposed to the team on 2026-12-06; no objections by the 2026-12-07 deadline, confirmed in team chat on 2026-12-08 | Not planned for MVP (RC-06 out of scope in srs.md) |
| CR-2 | 2026-12-05 | Team (raised in PR #15 review) | Keep cancelled reservations for admin overview and a real state lifecycle instead of deleting rows | RC-04, existing SRR-19 cancel behavior | Status field (ACTIVE/CANCELLED), conflict check ignores CANCELLED, SRR-19 tests updated on purpose | Accepted | Implemented (SRR-27) |