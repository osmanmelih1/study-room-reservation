# Architecture Description: Study Room Reservation System

- **Version:** 1.0 (2026-12-08)
- **Jira:** SRR-29
- **Scope:** describes the code on `main` as of 2026-12-08 (after PR #22). Planned parts are marked **(planned)**.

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
│ business rules               │  overlap check, opening hours (PR #17, planned),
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

**Current:**

```
Developer PC (Windows, JDK 25)          GitHub
┌───────────────────────────┐          ┌──────────────────────────────┐
│ .\mvnw.cmd spring-boot:run│  push →  │ GitHub Actions "CI"          │
│  └ JVM: Spring Boot app   │          │  build-and-test job:         │
│     ├ embedded Tomcat :8080│          │  Temurin 25, mvn -B verify   │
│     └ H2 in-memory DB     │          │  required check on main      │
└───────────────────────────┘          └──────────────────────────────┘
```

One process holds the web server, the application and the database. Data is lost on restart (R-04).

**Planned (delivery/ops part of the brief):** a Dockerfile that packages the Spring Boot jar, and a Docker Compose file to start it for the demo. If a persistent database is needed, PostgreSQL would be added as a second container; ADR-001 lists what would change.

## 5. Architecture decisions

| ID | Decision | Status |
|---|---|---|
| [ADR-001](adr/ADR-001-spring-boot-h2.md) | Spring Boot with an H2 in-memory database | Accepted |
| [ADR-002](adr/ADR-002-conflict-check-concurrency.md) | Overlap check in the service layer, serialised per room | Accepted (concurrency part planned) |

## 6. Traceability

| Requirement | Where it is handled |
|---|---|
| SR-01, SR-09 (POST/GET endpoints) | REST layer |
| SR-02, SR-03 (overlap, adjacent slots) | `Reservation.overlapsWith`, `ReservationService.book` |
| SR-10 (cancel = CANCELLED) | `ReservationService.cancel`, `Reservation.cancel` |
| NFR-02 (no double booking under concurrency) | ADR-002 |
| NFR-04 (CI, coverage) | GitHub Actions; JaCoCo planned (SRR-32) |
