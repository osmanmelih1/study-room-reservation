# Non-Functional Requirement Verification Results (`NFR-01`)

- **Requirement ID:** `NFR-01` (Response Time / Concurrency Latency)
- **Jira Issue:** `SRR-44`
- **Target Criterion:** Under a concurrent burst of 50 simultaneous API requests with up to 1,000 stored reservation records, the 95th-percentile ($p_{95}$) response time must remain $\le 300\text{ ms}$.
- **Test Class:** `com.group25.reservation.PerformanceNfr01Test#p95LatencyRemainsUnder300MsFor50ConcurrentRequests` (`@Tag("performance")`)
- **Commit Tested:** `0ec279c`
- **Execution Date:** 2026-12-13

---

## 1. Test Setup & Workload

- **Pre-seeded Dataset:** 950 existing reservations persisted in the H2 in-memory database (`SEED-ROOM-0` through `SEED-ROOM-19`), plus 1 warm-up `POST` and 25 concurrent `POST` requests (**976 total records** in H2 after the burst).
- **Warm-up Phase:** One unmeasured `GET /api/reservations` and one `POST /api/reservations` request executed prior to measurement to initialize `DispatcherServlet`, Jackson serialization, and H2 query paths.
- **Concurrent Workload:** 50 simultaneous client threads synchronized via `java.util.concurrent.CyclicBarrier` (`ExecutorService` fixed thread pool of size 50):
  - 25 concurrent `POST /api/reservations` booking requests (expecting HTTP `201 Created`)
  - 25 concurrent `GET /api/reservations` listing requests (expecting HTTP `200 OK`)

---

## 2. Measured Latency Results (Baseline Run — `0ec279c`)

- **Environment:** Developer Laptop (Windows 11, 20 logical threads, OpenJDK `25.0.5.1`)

| Metric | Measured Value | Target / Threshold | Status |
| :--- | :--- | :--- | :--- |
| **Total Concurrent Requests** | 50 (`25 POST` + `25 GET`) | 50 simultaneous requests | **Pass** |
| **Database Volume** | 950 seeded (`976` after warm-up + burst) | $\le 1,000$ records | **Pass** |
| **$p_{50}$ (Median) Latency** | `153 ms` | — | Recorded |
| **$p_{95}$ Latency** | **`209 ms`** | **$\le 300\text{ ms}$** | **Pass** |
| **Maximum Latency** | `214 ms` | — | Recorded |
| **HTTP Error Rate** | `0%` (`50/50` expected `201`/`200`) | `0%` | **Pass** |

---

## 3. Console Output Evidence

    [NFR-01] Concurrent requests=50, existing records=950 -> p50=153 ms, p95=209 ms (threshold <= 300 ms), max=214 ms
    Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in com.group25.reservation.PerformanceNfr01Test

---

## 4. Cross-Environment Runs & Variability Note

Additional verification runs (on commit `0ec279c` unless noted) showed that $p_{95}$ latency depends on host CPU capacity and JVM runtime:

| Run / Environment | Hardware & OS | Java Version | Measured $p_{95}$ | Outcome ($\le 300\text{ ms}$) |
| :--- | :--- | :--- | :--- | :--- |
| **Developer Workstation** | Windows 11 (20 logical threads) | Java `25.0.5.1` | `209 ms` | Pass |
| **GitHub Actions CI Runner** | `ubuntu-latest` (GitHub-hosted runner) | Temurin Java `25` | $\le 300\text{ ms}$ | Pass |
| **İkranur's Laptop (2026-12-25, `SRR-55` release branch)** | Windows (20 logical threads) | Java `25.0.5.1` | `632 ms` | Exceeded |
| **4-Core Linux Machine (Run 1–4)** | 4-core Linux host | Java `21` | `377 ms`, `406 ms`, `178 ms`, `335 ms` | 1/4 Pass, 3/4 Exceeded |

**Variability & Architectural Observation:**
- Under 50 simultaneous threads (`25 GET` + `25 POST`), `GET /api/reservations` currently fetches and serializes all ~976 stored records on every request, saturating CPU/JSON serialization on 4-core hosts.
- Adding query filtering (`SR-09` in `SRR-47`) will reduce payload size for room/date lookups, and tagging `PerformanceNfr01Test` with `@Tag("performance")` isolates it into a dedicated non-blocking CI step so hardware jitter does not cause false-negative builds on unrelated PRs.