# study-room-reservation

Study Room and Laboratory Reservation System (Group 25, SWE Fall 2026).

## Run the tests

```
.\mvnw.cmd test      # Windows
./mvnw test          # Linux / macOS
```

## Run the app with Docker

Requires Docker (Docker Desktop on Windows).

```
docker compose up --build
```

The API is then available at http://localhost:8080/api/reservations (POST to book, GET to list). Data is kept in memory and is lost when the container stops (see docs/adr/ADR-001).

Health check: http://localhost:8080/actuator/health returns `{"status":"UP"}` when the service is ready. The image has a Docker `HEALTHCHECK` on this endpoint, so `docker ps` shows `(healthy)`. In CI the image is tagged with the project version and the short commit SHA (for example `study-room-reservation:0.1.0-1a2b3c4`).

## Run the app without Docker

```
.\mvnw.cmd spring-boot:run
```
