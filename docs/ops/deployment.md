# Test Deployment and Recovery Rehearsal

| Item | Value |
|---|---|
| Card | `SRR-49` |
| Date | 2026-12-15, 18:10–18:22 (Europe/Istanbul) |
| Performed by | Osman Melih Karadağ |
| Source commit | `e590690` (`main`, after PR #45) |
| Image | `study-room-reservation:0.1.0-e590690` |
| Environment | Windows, PowerShell 5.1, Docker Desktop (Docker 29.10.2, Compose v5.8.1, WSL 2 backend) |

This is the first test deployment of the application from a versioned container image, followed by a recovery rehearsal. All commands and outputs below are from the real run on the date above (outputs shortened only where marked with `...`).

## 1. Versioned image

The image tag follows the same scheme as the CI pipeline (`.github/workflows/ci.yml`): `<pom version>-<short commit SHA>`. CI builds and smoke-tests this image on every push but does not publish it to a registry, so the test deployment builds the image locally from the same commit.

```powershell
git checkout -b SRR-49-test-deployment   # from main at e590690
$sha = git rev-parse --short=7 HEAD
$tag = "0.1.0-$sha"                      # 0.1.0-e590690
docker build --build-arg APP_VERSION=$tag -t "study-room-reservation:$tag" .
```

```text
[+] Building 85.0s (17/17) FINISHED
 => [build 5/7] RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -B -q dependency:go-offline   64.6s
 => [build 7/7] RUN ./mvnw -B -q package -DskipTests                                                4.1s
 => => naming to docker.io/library/study-room-reservation:0.1.0-e590690
```

The version is stored as an image label:

```powershell
docker image inspect "study-room-reservation:$tag" --format '{{json .Config.Labels}}'
```

```text
{...,"org.opencontainers.image.title":"study-room-reservation","org.opencontainers.image.version":"0.1.0-e590690"}
```

## 2. Test deployment

```powershell
docker run -d --name srr-test -p 8080:8080 "study-room-reservation:$tag"
Start-Sleep 40
docker ps --filter name=srr-test
Invoke-RestMethod http://localhost:8080/actuator/health
Invoke-RestMethod -Method Post http://localhost:8080/api/reservations -ContentType 'application/json' -Body '{"roomName":"A101","studentId":"S100","start":"2026-12-17T10:00:00","end":"2026-12-17T12:00:00"}'
Invoke-RestMethod http://localhost:8080/api/reservations | ConvertTo-Json
```

```text
CONTAINER ID   IMAGE                                  STATUS                    PORTS                    NAMES
d2125f033c43   study-room-reservation:0.1.0-e590690   Up 40 seconds (healthy)   0.0.0.0:8080->8080/tcp   srr-test

groups                status
{liveness, readiness} UP

roomName : A101 / studentId : S100 / start : 2026-12-17T10:00:00 / end : 2026-12-17T12:00:00 / id : 1 / status : ACTIVE

{ "value": [ { "roomName": "A101", "studentId": "S100", ..., "id": 1, "status": "ACTIVE" } ], "Count": 1 }
```

Result: **Pass.** The container reached Docker health status `healthy` (Dockerfile `HEALTHCHECK` on `/actuator/health`), the health endpoint returned `UP`, a reservation was created (`201`, id 1) and listed.

## 3. Recovery rehearsal

### 3.1 Crash and restart of the same container

Simulates a crash of the running process (`SIGKILL`).

```powershell
docker kill srr-test                     # 18:19:43
docker ps -a --filter name=srr-test
docker start srr-test
Start-Sleep 40
docker ps --filter name=srr-test
Invoke-RestMethod http://localhost:8080/actuator/health
Invoke-RestMethod http://localhost:8080/api/reservations | ConvertTo-Json   # 18:20:24
```

```text
d2125f033c43   ...   Exited (137) Less than a second ago             srr-test
d2125f033c43   ...   Up 40 seconds (healthy)   0.0.0.0:8080->8080/tcp   srr-test
{liveness, readiness} UP
{ "value": [ ], "Count": 0 }
```

Result: **Pass with known data loss.** The service came back `healthy`/`UP`; the reservation created before the crash was lost (see section 4).

### 3.2 Remove the container and redeploy the same version

Simulates replacing a broken container by redeploying the known-good image tag (the same path is used to roll back to an earlier tag). Time to `UP` was measured by polling the health endpoint every second.

```powershell
docker rm -f srr-test
$t0 = Get-Date
docker run -d --name srr-test -p 8080:8080 "study-room-reservation:$tag"
do { Start-Sleep 1; try { $h = (Invoke-RestMethod http://localhost:8080/actuator/health).status } catch { $h = "DOWN" } } until ($h -eq "UP")
"UP after {0:N1} s" -f ((Get-Date) - $t0).TotalSeconds
docker logs srr-test 2>&1 | Select-String "Started App"
Start-Sleep 30
docker ps --filter name=srr-test
```

```text
UP after 4,9 s
... com.group25.reservation.App : Started App in 3.234 seconds (process running for 3.569)
e7ce6660defb   study-room-reservation:0.1.0-e590690   Up About a minute (healthy)   0.0.0.0:8080->8080/tcp   srr-test
```

Result: **Pass.** Measured recovery time (container start to health `UP`) was **4.9 s** on this machine; Spring Boot reported startup in 3.2 s. Docker marks the container `healthy` after its first successful health check (interval 10 s, start period 30 s).

## 4. Findings and known limitations

| # | Finding | Impact | Decision |
|---|---|---|---|
| 1 | H2 runs in memory (`jdbc:h2:mem:srr`, ADR-001), so every restart or redeploy loses all reservations. | Acceptable for the course MVP and demo; not acceptable for real use. | Keep for MVP (ADR-001). A file-based H2 URL or PostgreSQL with a Docker volume would be the next step. |
| 2 | No restart policy is set; after a crash the container stays `Exited` until someone runs `docker start`. | Recovery is manual. | Manual restart is documented above; `--restart unless-stopped` (or `restart:` in `docker-compose.yml`) can be added later. Not tested in this rehearsal. |
| 3 | The CI image is not pushed to a registry; deployment rebuilds the same tag locally from the same commit. | The deployed image is rebuilt, not the exact CI artifact. | Acceptable for the course; publishing to GitHub Container Registry is out of scope. |

`docker-compose.yml` (`docker compose up --build`) remains the simplest local start; it uses the tag `study-room-reservation:local` and was not used for this versioned deployment.
