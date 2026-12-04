# Interview 01 — Simulated University Library / Laboratory Administrator

- **Date:** 2026-12-04
- **Mode:** Online (simulated role-play session)
- **Duration:** 20 min
- **Participants:** Simulated University Library / Laboratory Administrator (role-played by Computer Engineering peer); Hayrunisa Öztürk (Interviewer); İkranur Kara (Note-taker)
- **Real or simulated:** Simulated (clearly labeled per project guidelines)
- **Consent:** Verbal consent obtained from role-play participant; no personal names recorded.

## Questions (Prepared Before the Interview)

1. How do students currently book study rooms or laboratories, and what manual or digital tools are used?
2. What are the exact opening and closing hours for study rooms and laboratories? Do these hours differ by day of the week or resource type?
3. Is there currently a maximum reservation duration per booking, and what is the reason for that limit?
4. Who is authorized to cancel an existing reservation, and is there a deadline before the start time?
5. What happens today when two students request the same room or laboratory for the same or overlapping time slots?
6. Are adjacent reservations (for example, 10:00–11:00 followed immediately by 11:00–12:00) allowed without buffer time for cleaning or setup?
7. How frequently do students fail to show up (no-shows), and how should the system or staff handle uncancelled bookings?
8. Should there be a weekly or daily reservation quota per student to ensure fair access across all students?
9. How do laboratory reservations differ from study room reservations (e.g., lecturer/supervisor approval, equipment restrictions, or course schedule blocks)?
10. What key information and actions does an administrator need to see on a single dashboard/overview screen?
11. What are the biggest problems or bottlenecks you face with the current reservation process?
12. Are there any recurring maintenance periods or special closure rules that the administrator must configure in advance?

## Findings (Summarized Directly Without Interpretation)

- **Current workflow (Q1, Q11):** Study rooms are currently requested at the library desk on paper sheets; double bookings and verbal misunderstandings happen frequently during exam weeks.
- **Opening hours (Q2):** Study rooms operate Monday to Friday `08:30–22:00` and Saturdays `09:00–18:00`. Supervised laboratories operate Monday to Friday `09:00–18:00` only and are closed on weekends.
- **Duration limit (Q3):** Maximum duration per booking must be `2 hours` (120 minutes) so that individual students cannot block a room for the entire day.
- **Cancellation policy (Q4):** Students can cancel only their own active reservations up to `15 minutes` before the start time; the Administrator can cancel any reservation at any time (e.g., for urgent academic use or maintenance).
- **Conflict handling (Q5):** Overlapping reservations (`startA < endB` and `endA > startB`) must be strictly rejected by the system.
- **Adjacent slots (Q6):** Adjacent reservations (e.g., `10:00–11:00` followed by `11:00–12:00`) are allowed with zero buffer time.
- **No-shows (Q7):** No-shows occur regularly; staff want a reservation status field (`ACTIVE`, `CANCELLED`, `COMPLETED` / `NO_SHOW` candidate) and a weekly quota to discourage careless bookings.
- **Student quota (Q8):** A fair weekly limit of `3 active/completed bookings per week` per student was requested (`CR-1` candidate).
- **Lab vs. study room rules (Q9):** Laboratories require course/lecture hours to be blocked out by the Administrator (or marked inactive during lab classes); students do not contact lecturers directly for routine study slots.
- **Admin overview & closures (Q10, Q12):** The Administrator needs a single screen showing all reservations filtered by date, resource, and status, plus the ability to toggle a room/lab `ACTIVE` or `INACTIVE` for maintenance.

## Assumptions

- **A-01:** Adjacent time slots (end time of one equals start time of the next) are permitted without mandatory cleanup gaps (confirmed during interview).
- **A-02:** All reservation timestamps are handled in a single campus timezone (`Europe/Istanbul`, UTC+3).

## Open Questions

- **OQ-01:** Should the weekly 3-booking quota apply to MVP immediately or be scheduled as Change Request `CR-1`? (To be decided with team lead and cross-checked with `Survey-01` results).

## Requirement Candidates

| ID | Candidate | Source |
|---|---|---|
| RC-01 | System shall reject any reservation whose time interval overlaps with an existing `ACTIVE` reservation for the same room or laboratory (`startA < endB && endA > startB`), while allowing adjacent slots (`endA == startB`). | Interview-01 (Q5, Q6) |
| RC-02 | System shall enforce resource-specific opening hours (`08:30–22:00` weekdays / `09:00–18:00` Saturday for study rooms; `09:00–18:00` weekdays for laboratories) and reject out-of-hours bookings. | Interview-01 (Q2) |
| RC-03 | System shall restrict single reservation duration to a maximum of 120 minutes (2 hours). | Interview-01 (Q3) |
| RC-04 | Students shall be able to cancel only their own `ACTIVE` reservations, whereas Administrators shall be able to cancel any `ACTIVE` reservation and mark resources `ACTIVE`/`INACTIVE`. | Interview-01 (Q4, Q9, Q12) |
| RC-05 | System shall provide an Administrator overview displaying all reservations filterable by date, resource, and status. | Interview-01 (Q10) |
| RC-06 | System shall enforce a maximum quota of 3 reservations per student per week (`CR-1` candidate). | Interview-01 (Q7, Q8) |