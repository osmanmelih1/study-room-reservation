# ADR-001: Spring Boot with an H2 in-memory database

- **Status:** Accepted
- **Date:** 2026-12-08 (records the decision taken on 2026-12-02 in SRR-13)
- **Jira:** SRR-29 (decision made in SRR-13)

## Context

The brief requires Java with Maven and JUnit and a CI pipeline. The team started late (R-01) and has four members with different experience. We need a REST API, persistence and fast tests from week 1. Nobody should have to install a database server to run the tests, and CI should run without extra services.

## Options considered

| Option | Pros | Cons |
|---|---|---|
| A. Plain Java + JDBC, no framework | Few dependencies, everything visible | Much hand-written code for HTTP, JSON and SQL; slow for a 4-person team in 6 weeks |
| B. Spring Boot + PostgreSQL | Production-like database, real constraints | Every member and CI need a PostgreSQL server (or Docker) from day 1; slower test setup |
| C. Spring Boot + H2 in-memory | Zero setup, the DB starts inside the test JVM, same JPA code as option B, H2 console for debugging | Data lost on restart; H2 behaves differently from a production DB in some SQL details |

## Decision

Option C: Spring Boot 4.2 (starter parent in `pom.xml`) with Spring Data JPA and H2 in memory (`jdbc:h2:mem:srr`), Java 25 (Temurin), Maven Wrapper so Maven does not need to be installed.

## Consequences

- Positive: `.\mvnw.cmd test` works on every machine and in CI without other services; tests with the full Spring context (`ReservationControllerTest`) start in seconds.
- Positive: the persistence code uses JPA only, so switching to PostgreSQL later means adding a driver and changing `application.properties`, not rewriting the repository.
- Negative: data is lost when the application stops (risk R-04). For the demo we will use synthetic seed data.
- Negative: database-level features we may want later (for example a PostgreSQL exclusion constraint against overlapping intervals, see ADR-002) are not available in H2.
- Review trigger: if the client needs data to survive restarts, or the Docker delivery needs a persistent database, revisit this ADR and add PostgreSQL in Docker Compose.
