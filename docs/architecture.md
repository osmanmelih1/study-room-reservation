# Architecture Description: Study Room Reservation System

- **Version:** 1.1 (2026-12-10): deployment view updated for Docker (SRR-35), per-room lock (SRR-34) and opening hours (SRR-23) implemented
- **Jira:** SRR-29 (v1.0), SRR-36 (v1.1)
- **Scope:** describes the code on `main` as of 2026-12-10 (after PR #17, PR #24, PR #25 and PR #26). Planned parts are marked **(planned)**.

## 1. Goals and constraints

| Driver | Source | Effect on the architecture |
|---|---|---|
| Java with Maven and JUnit, CI pipeline as code | Course brief | Spring Boot on Java 25, Maven Wrapper, GitHub Actions (`.github/workflows/ci.yml`) |
| Small team (4), late start (R-01), 6-week schedule | risk-register.md | One deployable unit, no microservices, in-memory DB for fast feedback (ADR-001) |
| No double bookings (UR-03, SR-02, NFR-02) | srs.md | Conflict rule lives in one place, the service layer (ADR-002) |
| Testable with TDD | test-strategy.md | Layers with constructor injection, so each layer can be tested on its own or end to end |

## 2. Logical view (layers)

```
HTTP client (browser, curl, tests)
        │  JSON over HTTP
        ▼
┌──────────────────────────────┐
│ REST layer                   │  ReservationController, ReservationRequest
│ /api/reservations            │  maps exceptions to HTTP status codes
└──────────────┬───────────────┘
               ▼
┌──────────────────────────────┐
│ Service layer                │  ReservationService
│ business rules               │  overlap check, opening hours (SRR-23),
│                              │  cancel = status CANCELLED
└──────────────┬───────────────┘
               ▼
┌──────────────────────────────┐
│ Domain model                 │  Reservation (JPA entity), ReservationStatus,
│                              │  Room (plain domain class, not persisted yet)
└──────────────┬───────────────┘
               ▼
┌──────────────────────────────┐
│ Persistence layer            │  ReservationRepository (Spring Data JPA)
└──────────────┬───────────────┘
               ▼
        H2 in-memory database (jdbc:h2:mem:srr)
```

Rule: a layer only calls the layer directly below it. The controller never uses the repository directly.

### Mapping to the code (`src/main/java/com/group25/reservation`)

| Layer | Classes | Tests |
|---|---|---|
| Application entry point | `App` (`@SpringBootApplication`) | `AppTest` (context loads) |
| REST | `ReservationController`, `ReservationRequest` (record) | `ReservationControllerTest` (MockMvc, full Spring context) |
| Service | `ReservationService`, `ReservationConflictException`, `ReservationNotFoundException` | `ReservationServiceTest` |
| Domain | `Reservation`, `ReservationStatus`, `Room` | `ReservationTest`, `RoomTest` |
| Persistence | `ReservationRepository` | `ReservationRepositoryTest` (`@DataJpaTest`) |

All classes are in one package for now. Splitting into `web`, `service`, `domain`, `repository` packages is possible later; it does not change the layer rules above.

### REST interface (current)

| Method and path | Success | Errors |
|---|---|---|
| `POST /api/reservations` | 201 Created + reservation JSON | 409 Conflict on overlap (`ReservationConflictException`) |
| `GET /api/reservations` | 200 OK + list | none |

Known gap: rule violations from the domain/service layer throw `IllegalArgumentException`, which the controller does not map yet, so the API answers 500 instead of the 400 required by SR-04/06/07/08. Tracked as a follow-up card. Cancel has no endpoint yet (service method only).

## 3. Runtime view

See the sequence diagrams in `docs/uml/` (SRR-22): booking with the 201 and 409 paths, and listing. The state diagram (SRR-21) shows the reservation lifecycle; `ACTIVE` and `CANCELLED` are implemented (SRR-27), `COMPLETED` is planned.

## 4. Deployment view

**Demo and delivery (Docker, SRR-35):**

```
Any machine with Docker                    GitHub
┌─────────────────────────────────┐        ┌───────────────────────────────────┐
│ docker compose up --build       │ push → │ GitHub Actions "CI"               │
│  └ container "app"              │        │  build-and-test job (required):   │
│     image study-room-reservation│        │   Temurin 25, mvn -B verify       │
│     eclipse-temurin:25-jre,     │        │   docker build                    │
│     non-root user               │        │   smoke test: run container,      │
│     └ JVM: Spring Boot app      │        │   POST + GET /api/reservations    │
│        ├ embedded Tomcat :8080 ─┼─ host port 8080                            │
│        └ H2 in-memory DB        │        └───────────────────────────────────┘
└─────────────────────────────────┘
```

- The `Dockerfile` is multi-stage: the build stage (`eclipse-temurin:25-jdk`) runs the Maven Wrapper to package the jar, and the runtime stage (`eclipse-temurin:25-jre`) only holds the jar and runs it as a non-root user.
- `docker-compose.yml` starts the single `app` service and maps port 8080. There is no database container: H2 runs inside the application process (ADR-001), so data is lost when the container stops (R-04).
- CI builds the same image on every push and pull request and smoke-tests it, so the delivered image is checked by the pipeline, not only on a developer PC.

**Development (without Docker):** `.\mvnw.cmd spring-boot:run` on a developer PC with JDK 25 starts the same single process (embedded Tomcat on 8080 + H2).

**Possible later change:** if persistent data is needed, PostgreSQL would be added as a second Compose service; ADR-001 lists what would change, and ADR-002 notes that the per-room lock then has to move to the database.

## 5. Architecture decisions

| ID | Decision | Status |
|---|---|---|
| [ADR-001](adr/ADR-001-spring-boot-h2.md) | Spring Boot with an H2 in-memory database | Accepted |
| [ADR-002](adr/ADR-002-conflict-check-concurrency.md) | Overlap check in the service layer, serialised per room | Accepted, implemented (SRR-16, SRR-27, SRR-34) |

## 6. Traceability

| Requirement | Where it is handled |
|---|---|
| SR-01, SR-09 (POST/GET endpoints) | REST layer |
| SR-02, SR-03 (overlap, adjacent slots) | `Reservation.overlapsWith`, `ReservationService.book` |
| SR-10 (cancel = CANCELLED) | `ReservationService.cancel`, `Reservation.cancel` |
| NFR-02 (no double booking under concurrency) | ADR-002, per-room lock in `ReservationService.book`, `ConcurrentBookingTest` (SRR-34) |
| NFR-04 (CI, coverage) | GitHub Actions; JaCoCo planned (SRR-32) |
