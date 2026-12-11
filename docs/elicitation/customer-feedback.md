# Customer Feedback Session 01 — Current System Walkthrough & MVP Review

- **Date:** 2026-12-11
- **Mode:** Online walkthrough & structured feedback
- **Duration:** 15 min
- **Participants:** Computer Engineering Undergraduate Student, Manisa Celal Bayar University (Real End-User Stakeholder); Hayrunisa Öztürk (Facilitator & Note-taker)
- **Real or simulated:** Real (authentic responses collected directly from a peer Computer Engineering student; no synthetic or fabricated answers)
- **Consent:** Verbal consent obtained from participant; anonymized academic role recorded without personal identifiers.

## System Increment Demonstrated / Explained

1. **Opening Hours Enforcement (`SRR-23`, `SR-04`, `SR-06`):** Study room bookings validated against campus schedule (`08:30–22:00` Monday–Friday, `09:00–18:00` Saturday, closed on Sunday) — currently active on `main`.
2. **Maximum Duration Rule (`SRR-24`, `SR-07`):** Single bookings capped at `120 minutes` (2 hours) — currently implemented and under review in `PR #27` (not yet merged into `main`).
3. **Concurrency & Conflict Prevention (`SRR-34`, `SR-02`, `SR-03`, `ADR-002`):** Per-room locking (`ReentrantLock`) rejecting overlapping `ACTIVE` bookings (`409 Conflict`) while permitting adjacent time slots (`10:00–11:00` followed by `11:00–12:00`) — currently active on `main`.
4. **Reservation Lifecycle & Deployment (`SRR-29`, `SRR-35`):** `ACTIVE` and `CANCELLED` status tracking, H2 persistence, and containerized execution via Docker (`docker compose up --build`).
5. **Web Booking UI (`SRR-20`):** Browser interface for viewing existing bookings and submitting new room reservations — implemented and under review in `PR #32`.

## Feedback Questions & Authentic Stakeholder Responses

### Q1. Do the current opening hours (`08:30–22:00` weekdays, `09:00–18:00` Saturday, closed Sunday) and the planned `120-minute` maximum duration (`SRR-24`, `PR #27`) meet your study needs?
- **Participant Feedback (Original - TR):** "Vize ve final haftalarında özellikle Pazar günlerinin de açık olmasını ve 120 dakikalık sürenin uzatılabilmesini isterdim ama normal dönemdeki ders araları ve grup çalışmaları için bu saatler ve 2 saatlik sınır gayet yeterli."
- **English Translation:** "During midterm and final exam weeks, I would especially like Sundays to be open and the 120-minute duration to be extendable, but for regular-term breaks between lectures and group study sessions, these hours and the 2-hour limit are quite sufficient."

### Q2. Is immediate rejection of overlapping bookings (`409 Conflict`) while allowing adjacent slots (`10:00–11:00` and `11:00–12:00`) practical from a student perspective?
- **Participant Feedback (Original - TR):** "Çakışmaların anında engellenmesi aynı odaya iki grubun gelip tartışmasını önlediği için çok mantıklı, bitişik saatlere izin verilmesi de kimsenin aralarda boşuna oda beklememesini sağlıyor."
- **English Translation:** "Immediate rejection of overlaps makes complete sense because it prevents two groups from showing up at the same room and arguing, and allowing adjacent time slots ensures nobody wastes time waiting between bookings."

### Q3. What are the top 2 pieces of information or features you want to see first on the web booking page (`SRR-20`)?
- **Participant Feedback (Original - TR):** "O an hangi odanın müsait olduğunu tek bakışta gösteren renkli bir zaman çizelgesi ve boş saat aralığına tıklayıp tek adımda rezervasyon yapabileceğim hızlı bir seçim formu görmek isterdim."
- **English Translation:** "I would like to see a color-coded timeline showing at a glance which room is currently available, and a quick selection form where I can click an empty time slot and book in a single step."

### Q4. What do you see as missing or potentially difficult to use in the current system?
- **Participant Feedback (Original - TR):** "Arka arkaya iki rezervasyon almayı engelleyen bir bekleme süresi veya günlük kota yoksa bazı öğrenciler tüm günü kapatabilir, ayrıca rezervasyon saatine yaklaşırken gelen bir hatırlatma bildirimi de unutmaları önlerdi."
- **English Translation:** "If there is no cooldown period or daily quota preventing consecutive back-to-back reservations by the same person, some students could block the entire day; also, a reminder notification approaching the reservation start time would prevent no-shows."

## Actionable Takeaways & Traceability

| ID | Observation / Feedback Point | Impact on Requirements / Implementation | Linked Issue / Artifact |
|---|---|---|---|
| FB-01 | Regular-term hours (`08:30–22:00` weekdays, `09:00–18:00` Saturday) and `120-minute` limit work well, while exam weeks prompt Sunday opening and duration extension requests. | Confirms baseline `SR-04`, `SR-06`, and `SR-07` (`SRR-24`, pending merge in `PR #27`) for MVP; logs exam-week extended hours as a future Change Request candidate. | `SRR-23`, `SRR-24` (`PR #27`), `SR-04`, `SR-06`, `SR-07` |
| FB-02 | Immediate `409 Conflict` rejection prevents room disputes and zero-buffer adjacent slots (`10:00–11:00` / `11:00–12:00`) avoid idle room gaps. | Validates strict overlap rejection (`SR-02`, `SR-03`) and adjacent-slot assumption (`A-01`). | `SRR-34`, `ADR-002`, `SR-02`, `SR-03` |
| FB-03 | User requests a visual availability timeline and single-step slot selection on the booking screen. | Basic reservation form and live booking table delivered in `SRR-20` (`PR #32`); interactive visual timeline noted as UI enhancement backlog item. | `SRR-20` (`PR #32`) |
| FB-04 | Lack of a daily/consecutive booking quota or cooldown could let one student monopolize a room, and reminders would reduce missed slots. | Reinforces `CR-1` weekly/daily quota (`RC-06`) and identifies pre-booking reminder notifications for future release planning. | `CR-1`, `Interview-01` (`RC-06`) |