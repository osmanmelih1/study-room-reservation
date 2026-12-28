# Independent Setup Attempt — SRR-63

- **Date:** 2026-12-29 (repeat run with recorded outputs; the first attempt on 2026-12-25 is summarised in the PR #61 description)
- **Tester:** Hayrunisa Öztürk (independent setup check — did not set up Docker originally)
- **Target version:** `v1.0.0` (tag on commit `ba696e8`, merge of PR #60)
- **Machine / Environment:** Windows (PowerShell), Java 25.0.1, Docker not installed
- **Guides followed:** `README.md`, `docs/setup.md`
- **Total duration:** under 5 minutes from clone to web page. Maven dependencies were already cached on this machine, so a first setup on a clean machine will take longer.
- **AI assistance:** Claude listed the commands from the guides and formatted this report; Hayrunisa ran every command, and the outputs below are from her machine.

## Steps Executed

### 1. Clone and check out the release

Cloned into a new folder and checked out the `v1.0.0` tag.

```powershell
git clone https://github.com/osmanmelih1/study-room-reservation.git srr-setup-test-2
cd srr-setup-test-2
git checkout v1.0.0
git log -1 --oneline
```

```text
ba696e8 (HEAD, tag: v1.0.0, origin/main, origin/HEAD, main) Merge pull request #60 from osmanmelih1/SRR-55-release-1.0.0
```

### 2. Java and Docker check

```powershell
java -version
docker --version
```

```text
java version "25.0.1" 2025-10-21 LTS
docker : The term 'docker' is not recognized as the name of a cmdlet, function, script file, or operable program.
```

Docker is not installed, so the "Run the app without Docker" section of `README.md` was followed.

### 3. Start on the default port 8080

```powershell
.\mvnw.cmd spring-boot:run
```

```text
Tomcat started on port 8080 (http) with context path '/'
Started App in 3.077 seconds (process running for 3.376)
```

### 4. Health check and web page

```powershell
curl.exe -s http://localhost:8080/actuator/health
```

```text
{"groups":["liveness","readiness"],"status":"UP"}
```

`http://localhost:8080/` showed the "Study Room & Laboratory Reservation" page with the New Reservation form and an empty Current Reservations list ("No reservations recorded yet.").

### 5. Port conflict check (deliberate)

To check the port workaround in `docs/setup.md` section 8, a second copy was started on purpose while the first one was still running on 8080.

```powershell
.\mvnw.cmd spring-boot:run
```

```text
APPLICATION FAILED TO START
Web server failed to start. Port 8080 was already in use.
```

The documented workaround was then used:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

```text
Tomcat started on port 8081 (http) with context path '/'
Started App in 2.736 seconds (process running for 3.014)
```

## Findings

| Finding | Effect | Status |
|---|---|---|
| Docker is not installed on this machine | Docker path could not be used | Solved with the Maven wrapper (`README.md`) |
| Port 8080 already in use when a second copy is started | Second copy does not start | Solved with port 8081 (`docs/setup.md` section 8); `README.md` does not mention it |
| Health output also contains `"groups":["liveness","readiness"]`, but the guides show only `{"status":"UP"}` | Small documentation difference; the status is still `UP` | Open, documentation only |
| At 02:24 on 2026-12-29 the booking form suggested 2026-12-28, because `index.html` takes the default date in UTC | Between 00:00 and 03:00 Turkish time the default date is the previous day; the user can change it | Open, minor |

## Result

**Successful.** `v1.0.0` was built and started from a new clone with the commands in `README.md` and `docs/setup.md`; the health check returned `UP` and the web page opened.

The Docker path was not tested in this attempt.
