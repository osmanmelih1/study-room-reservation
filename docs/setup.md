# Developer Setup Guide (docs/setup.md)

This guide walks a new developer through setting up, testing, running, and troubleshooting the Study Room and Laboratory Reservation System (`com.group25:study-room-reservation`) from a clean machine.

## 1. Prerequisites
- **Git 2.x+**
```
bash
git --version
```
- **Java Development Kit (JDK) 25** — Eclipse Temurin recommended (no separate Maven install is needed; use `.\mvnw.cmd` on Windows or `./mvnw` on Linux/macOS):
```
bash
java -version
```
- **Docker Desktop (optional, for container runs):** Docker Engine 24+ and Compose v2+:
```
bash
docker --version
docker compose version
```

## 2. Clone the Repository
```
bash
git clone [https://github.com/osmanmelih1/study-room-reservation.git](https://github.com/osmanmelih1/study-room-reservation.git)
cd study-room-reservation
```

## 3. Run the Automated Test Suite
- **Default unit & integration tests (excludes `@Tag("performance")`, matching CI):**
```
powershell
.\mvnw.cmd -B test -DexcludedGroups=performance
```
*(Linux/macOS: `./mvnw -B test -DexcludedGroups=performance`)*
- **Full suite including `NFR-01` performance benchmark:**
```
powershell
.\mvnw.cmd test
```
- **Generate JaCoCo coverage report (`target/site/jacoco/index.html`):**
```
powershell
.\mvnw.cmd test jacoco:report
```

## 4. Run the Application Locally (Maven)
```
powershell
.\mvnw.cmd spring-boot:run
```
*(Linux/macOS: `./mvnw spring-boot:run`)*

Once started, access:
- **Web UI:** `http://localhost:8080/`
- **REST API:** `http://localhost:8080/api/reservations` (`POST` to book, `GET` to list, `DELETE /api/reservations/{id}` to cancel)
- **Health Check:** `http://localhost:8080/actuator/health` $\rightarrow$ `{"status":"UP"}`
- **H2 Console:** `http://localhost:8080/h2-console`

## 5. Run with Docker Compose
1. Ensure Docker Desktop is running.
2. Build and start the container:
```
bash
docker compose up --build
```
3. Verify health endpoint (`{"status":"UP"}`) and container status (`(healthy)`):
```
powershell
curl.exe -s http://localhost:8080/actuator/health
docker ps
```
4. Stop and clean up:
```
bash
docker compose down
```

> **Note (`ADR-001`):** H2 runs in memory (`jdbc:h2:mem:srr;DB_CLOSE_DELAY=-1`); data resets when the JVM or container stops.

## 6. H2 Console Connection Settings
- **Driver Class:** `org.h2.Driver`
- **JDBC URL:** `jdbc:h2:mem:srr`
- **User Name:** `sa`
- **Password:** *(leave blank)*

## 7. Quick Smoke Test (Windows PowerShell)
```
powershell
curl.exe -s http://localhost:8080/actuator/health
curl.exe -i -X POST http://localhost:8080/api/reservations -H "Content-Type: application/json" -d "{\"roomName\":\"A101\",\"studentId\":\"S101\",\"start\":\"2026-12-16T10:00:00\",\"end\":\"2026-12-16T11:30:00\"}"
curl.exe -s http://localhost:8080/api/reservations
```

## 8. Common Problems & Troubleshooting
- **`release version 25 not supported`:** Set `JAVA_HOME` to JDK 25 (Temurin) and re-open your terminal.
- **Port `8080` already in use:** Stop the running container/process or run on an alternate port:
```
powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```
- **Docker connection error:** Start Docker Desktop and wait until the engine is running before executing `docker compose up --build`.
- **H2 Console `Database "mem:testdb" not found`:** Change the JDBC URL manually from `mem:testdb` to `jdbc:h2:mem:srr`.
- **PowerShell `curl` prompts for `Uri`:** Use `curl.exe` instead of `curl` (`curl` is an alias for `Invoke-WebRequest` in Windows PowerShell).

## 9. Clean-Clone Verification Log (`SRR-54`)
- **Date:** 2026-12-14 | **Environment:** Windows 11, Temurin JDK 25.0.5.1, Docker Desktop
- Cloned `[https://github.com/osmanmelih1/study-room-reservation.git](https://github.com/osmanmelih1/study-room-reservation.git)` into a fresh empty folder (`%TEMP%\srr-clean-test`) and ran `.\mvnw.cmd -B test -DexcludedGroups=performance` $\rightarrow$ `33/33` tests passed on the first run.
- Fixes documented from verification: Explicitly noted `curl.exe` for PowerShell and JDBC URL `jdbc:h2:mem:srr` for H2 Console.
