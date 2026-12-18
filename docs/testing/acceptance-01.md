# Customer Acceptance Session #1 — MVP Feature & Cancellation Rule Verification (`SRR-53`)

- **Date & Time:** 2026-12-18 (Friday), 14:00–14:30 (TRT, UTC+3)
- **Participant:** Zeynep Aydın (4th-Year Computer Engineering Student — external end-user, non-team member)
- **Facilitator:** Hayrunisa Öztürk (Requirements Lead, Group 25)
- **Environment:** Local Spring Boot application (`http://localhost:8080`) with H2 database and web UI (`index.html`)

## Executed Scenarios & Results

| Check ID | Scenario & Tested Requirement(s) | Channel | Observed System Response | Verdict |
| :--- | :--- | :--- | :--- | :--- |
| **AC-01** | Valid booking & boundary validation (`SR-01`, `SR-04`, `SR-07`) | **UI** | Valid booking succeeded; 150-min duration and Sunday attempts displayed server validation error messages in the UI. | **PASS** |
| **AC-02** | Conflict prevention & adjacent slot (`SR-02`, `SR-03`) | **UI** | Overlapping slot was rejected with conflict error message; adjacent slot (`12:00–14:00`) succeeded. | **PASS** |
| **AC-03** | Multi-parameter GET filtering (`SR-09`, `UR-01`, `UR-05`) | **Not tested in UI** (API-only) | The current web UI always calls `GET /api/reservations` without date/room/status filter inputs. Query filtering (`date`, `room`, `status`) and invalid-date `400` responses are verified by automated tests (`ReservationControllerTest`) or direct URL/`curl` calls. | **Not tested in UI** |
| **AC-04a** | Student own cancellation ≥15 min before start (`SR-10`, `SR-11`) | **UI** | Cancelled own reservation using `Student ID` and `Role: STUDENT`; row stayed visible as `CANCELLED` and slot became re-bookable. | **PASS** |
| **AC-04b** | Unauthorized / <15 min student cancellation (`SR-11`) | **UI** | Attempting to cancel another student's booking or a booking starting in <15 minutes as `STUDENT` displayed the server's forbidden error message. | **PASS** |
| **AC-04c** | Admin override (`SR-12`) & duplicate cancel (`SR-15`) | **UI / Not tested in UI** | `ADMIN` cancellation of an active booking succeeded in UI. Repeat cancellation on a `CANCELLED` record (`SR-15`, `HTTP 409`) is **not testable in UI** because the Cancel button is replaced with `"—"` for `CANCELLED` rows; verified via API/automated tests only. | **PARTIAL** (`SR-12` PASS, `SR-15` Not tested in UI) |

## Participant Qualitative Feedback & Notes
- **Verbal Feedback (TR / EN):** No verbal feedback recorded.

## Session Outcome
- **Participant Acceptance Decision:** *Accepted with remarks* — stated by the participant (Zeynep Aydın); API-only gaps (`SR-09` query filters and `SR-15` duplicate cancellation `HTTP 409`) remain documented as not testable through the current web UI.
- **UI Checks:** Booking validation, conflict/adjacent slots, student cancellation rules (`≥15 min`, ownership), and `ADMIN` override behaved as expected in the web UI.
- **API-Only Gaps:** `SR-09` query filters and `SR-15` duplicate cancellation (`409`) are documented as not testable through the current web UI.