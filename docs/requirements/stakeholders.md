# Stakeholders and Client Profile

## Client
- **Client:** University Library / Laboratory Administrator
- **Type:** Simulated client (Role-played by a Computer Engineering peer simulating a Manisa Celal Bayar University library/laboratory coordinator, clearly labeled per project guidelines)
- **Goals:** Ensure fair, conflict-free allocation of study rooms and laboratories; enforce opening hours and maximum duration rules; minimize no-shows and manual booking overhead; maintain clear administrative visibility over all active reservations.
- **Operating context:** University campus environment (Manisa Celal Bayar University) managing shared study rooms and departmental laboratories (standard weekday academic schedule, 08:30–22:00 for study rooms and 09:00–18:00 for supervised laboratories).
- **Contact:** Initial requirements elicitation interview (`SRR-8`) followed by weekly short feedback check-ins (written summary or 10-minute call) at each project checkpoint.

## Stakeholder Roles

| Role | Uses system? | Goals | Conflicts | Decision authority | Contact |
|---|---|---|---|---|---|
| **Student** | Yes (Primary end user) | View real-time room/lab availability; book slots quickly; cancel own reservations when plans change. | Wants long booking durations and unlimited reservations vs. administrator's goal of fair sharing across all students. | Can create and cancel only their own active reservations within system rules. | Student survey (`SRR-9`) and usability testing. |
| **Library / Lab Administrator** | Yes (Operates system) | Enforce opening hours, duration limits, and fair access; monitor all bookings in one view; handle exceptions or maintenance closures. | Needs strict rules and administrative override capability vs. students' desire for maximum flexibility and minimal restrictions. | Configures resource availability, defines/enforces booking rules, and can cancel any reservation. | Direct stakeholder interview (`SRR-8`) and weekly feedback check-ins. |
| **Lab Supervisor (Lecturer / Course Coordinator)** | No (Affected without direct daily booking) | Ensure laboratories remain reserved and undisturbed during scheduled lectures, lab sessions, and exams. | Course and lab class schedules vs. individual student study bookings; specific lab equipment/safety restrictions. | Approves which laboratories are open for student booking and defines restricted course hours (coordinated via Administrator). | Departmental consultation via Administrator. |
| **Security / Facility & Cleaning Staff** | No (Affected without using system) | Know room/lab closing times and occupancy status to lock doors, perform cleaning, and maintain facility safety. | Late student occupancy or uncancelled reservations vs. scheduled cleaning and building closing hours. | None in the software system; enforces physical room closure outside opening hours. | Indirectly represented via Library/Lab Administrator rules. |
| **IT / System Maintainer (Operations)** | Yes (Technical maintenance) | Deploy, monitor, and maintain system availability, health checks, and database integrity without handling personal data. | Rapid feature changes vs. system stability and zero-downtime deployment requirements. | Manages deployment configuration, health endpoints, and rollback procedures. | Internal development team (Group 25). |

## Known Conflicts and Planned Resolution

1. **Longer individual sessions vs. fair access for all students:** Students may attempt to book rooms for an entire day, blocking others. *Planned resolution:* Enforce a maximum reservation duration per booking (e.g., 2 hours) and evaluate a weekly per-student reservation quota (`CR-1`) based on `Interview-01` and `Survey-01` findings.
2. **Strict administrative cancellation/override vs. student certainty:** Administrators may need to cancel bookings for urgent academic use or maintenance, which can frustrate students. *Planned resolution:* Restrict cancellation authority strictly to the reservation owner and the Administrator, and record clear status transitions (`ACTIVE` / `CANCELLED`).
3. **Course lab schedules vs. student self-service reservations:** Uncontrolled student access to teaching labs could disrupt scheduled classes. *Planned resolution:* Allow Administrators to mark resources inactive or restrict available slots to approved study/lab hours.