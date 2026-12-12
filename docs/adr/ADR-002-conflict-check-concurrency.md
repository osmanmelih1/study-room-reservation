# ADR-002: Overlap check in the service layer, serialised per room

- **Status:** Accepted. The overlap check is implemented (SRR-16, SRR-27); the per-room lock and its concurrency test are implemented in SRR-34 (PR #25, 2026-12-09); R-06 is mitigated.
- **Date:** 2026-12-08
- **Jira:** SRR-29

## Context

UR-03, SR-02 and NFR-02 require that two `ACTIVE` reservations for the same room never overlap, also when requests arrive at the same time. Today `ReservationService.book()` does:

1. load all reservations of the room (`findByRoomName`),
2. throw `ReservationConflictException` if an `ACTIVE` one overlaps,
3. otherwise `save` the new reservation.

Steps 1–3 are "check then act". Two requests for the same room can both pass step 2 before either reaches step 3, so both are saved (risk R-06). There is no concurrency test yet.

## Options considered

**Where the rule lives**

| Option | Pros | Cons |
|---|---|---|
| A. In the controller | Close to the HTTP request | Rule duplicated by every future entry point; harder to unit test |
| B. In the service layer | One place for all business rules, unit testable without HTTP (`ReservationServiceTest`) | Needs extra care for concurrency |
| C. Only in the database (constraint/trigger) | Strongest guarantee | Not possible in H2 for interval overlap; rule hidden from Java tests |

**How to stop simultaneous double bookings**

| Option | Pros | Cons |
|---|---|---|
| 1. Do nothing | Simple | Violates NFR-02 |
| 2. `synchronized` on the whole `book()` method | Very simple, correct for one instance | Serialises all rooms, not only the same room |
| 3. One lock per room name inside the service (for example `ConcurrentHashMap<String, ReentrantLock>`), holding the lock around check + save | Correct for one instance; different rooms do not block each other | Does not protect when more than one application instance runs |
| 4. Pessimistic DB lock (`SELECT ... FOR UPDATE`) | Works across instances | Locks only existing rows; an empty room has no row to lock unless rooms become a table |
| 5. DB exclusion constraint (PostgreSQL) | Strongest, also across instances | Needs PostgreSQL (see ADR-001) |

## Decision

- The overlap rule stays in the service layer (option B), with the interval logic in `Reservation.overlapsWith` and the `ACTIVE`-only filter in `ReservationService.book` (from CR-2 / SRR-27).
- For the MVP, which runs as a single instance (deployment view in architecture.md), `book()` will hold a per-room lock around steps 1–3 (option 3). The `save` must be committed before the lock is released, so the lock wraps the whole check-and-save and `book()` must not start a longer transaction around it.
- This will be implemented test-first: a concurrency test that starts 10 threads booking the same room and slot at once and expects exactly 1 success and 9 `ReservationConflictException` (the NFR-02 condition). The test should fail on the current code before the lock is added.

## Consequences

- Positive: closes R-06 for the MVP deployment and gives NFR-02 a real automated test.
- Positive: bookings for different rooms still run in parallel.
- Negative: the guarantee holds only for one running instance. If we ever run several instances or move to PostgreSQL, switch to option 4 (with a room table) or option 5, and update this ADR.
- Negative: the lock map grows with the number of room names; acceptable for a campus-sized room list.
