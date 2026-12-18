# Customer Acceptance Session #2 — MVP Feature & Cancellation Rule Verification (`SRR-53`)

- **Date & Time:** 2026-12-18 (Friday), 14:00–14:30 (TRT, UTC+3)
- **Participant:** Zeynep Aydın (4th-Year Computer Engineering Student — external end-user, non-team member)
- **Facilitator:** Hayrunisa Öztürk (Requirements Lead, Group 25)
- **Environment:** Local Spring Boot application (`http://localhost:8080`) with H2 database and web UI (`index.html`)

## Executed Scenarios & Results

| Check ID | Scenario & Tested Requirement(s) | User Action | Observed System Response | Verdict |
| :--- | :--- | :--- | :--- | :--- |
| **AC-01** | Valid booking & boundary validation (`SR-01`, `SR-04`, `SR-07`) | Booked `A101` for `2026-12-23 10:00–12:00` (120 min), then attempted a 150-min booking and a Sunday booking. | Valid booking succeeded (`HTTP 201`); 150-min and Sunday attempts returned `HTTP 400` with clear validation messages. | **PASS** |
| **AC-02** | Conflict prevention & adjacent slot (`SR-02`, `SR-03`) | Attempted overlapping slot `11:00–13:00` in `A101`, then booked adjacent slot `12:00–14:00`. | Overlapping slot rejected with `HTTP 409 Conflict`; adjacent `12:00–14:00` slot accepted immediately (`HTTP 201`). | **PASS** |
| **AC-03** | Multi-parameter GET filtering (`SR-09`, `UR-01`, `UR-05`) | Filtered reservations by `date=2026-12-23`, `room=A101`, and `status=ACTIVE` combined, and tested invalid date input. | Returned only matching `ACTIVE` reservations for `A101` on `2026-12-23` (`HTTP 200`); invalid format returned `HTTP 400`. | **PASS** |
| **AC-04a** | Student own cancellation ≥15 min before start (`SR-10`, `SR-11`) | Entered `Student ID: S2022048`, `Role: STUDENT`, and cancelled own reservation starting >15 min later. | Cancelled cleanly (`HTTP 204`); record remained visible in list with status `CANCELLED` and slot became re-bookable. | **PASS** |
| **AC-04b** | Unauthorized / <15 min student cancellation (`SR-11`) | Attempted to cancel another student's booking (`S101`) and a booking starting in 10 minutes as `STUDENT`. | Both attempts blocked with `HTTP 403 Forbidden` and explanatory message. | **PASS** |
| **AC-04c** | Admin override & duplicate cancel (`SR-12`, `CR-3`) | Switched `Role` to `ADMIN` to cancel an active booking within 10 minutes of start, then clicked cancel again on the same `CANCELLED` record. | First `ADMIN` cancel succeeded (`HTTP 204`); repeated cancel on `CANCELLED` record returned `HTTP 409 Conflict`. | **PASS** |

## Participant Qualitative Feedback & Minor UX Observations
1. **Positive:** Participant confirmed that the `date + room + status` filter combination makes checking available slots on a specific day fast and intuitive, and that the `Student ID` / `Role` cancellation controls behave predictably.
2. **Minor UX Observation 1 (Form Pre-fill / Dropdown):** Typing room names (`A101`) and `Student ID` manually in the cancellation inputs works, but a dropdown selector for existing rooms and clearer helper text under `X-Student-Id` / `X-User-Role` would prevent typos (logged as a post-MVP enhancement candidate).
3. **Minor UX Observation 2 (Error Message Visibility):** HTTP `403` and `409` status banners are accurate, though displaying the server's detailed reason text directly in a highlighted alert box on the UI would improve clarity for first-time users.

## Session Outcome
- **Overall Acceptance Decision:** **Accepted for MVP Release** (6/6 acceptance checks passed; zero blocking defects found).