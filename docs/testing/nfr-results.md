# Non-Functional Requirement Verification Results (`NFR-01`)

- **Requirement ID:** `NFR-01` (Response Time / Concurrency Latency)
- **Jira Issue:** `SRR-44`
- **Target Criterion:** Under a concurrent burst of 50 simultaneous API requests with up to 1,000 stored reservation records, the 95th-percentile ($p_{95}$) response time must remain $\le 300\text{ ms}$.
- **Test Class:** `com.group25.reservation.PerformanceNfr01Test#p95LatencyRemainsUnder300MsFor50ConcurrentRequests`
- **Execution Date:** 2026-12-13

---

## 1. Test Setup & Workload

- **Pre-seeded Dataset:** 950 existing reservations persisted in the H2 in-memory database (`SEED-ROOM-0` through `SEED-ROOM-19`).
- **Warm-up Phase:** One unmeasured `GET /api/reservations` and one `POST /api/reservations` request executed prior to measurement to initialize `DispatcherServlet`, Jackson serialization, and H2 query paths.
- **Concurrent Workload:** 50 simultaneous client threads synchronized via `java.util.concurrent.CyclicBarrier` (`ExecutorService` fixed thread pool of size 50):
  - 25 concurrent `POST /api/reservations` booking requests (expecting HTTP `201 Created`)
  - 25 concurrent `GET /api/reservations` listing requests (expecting HTTP `200 OK`)

---

## 2. Measured Latency Results

| Metric | Measured Value | Target / Threshold | Status |
| :--- | :--- | :--- | :--- |
| **Total Concurrent Requests** | 50 (`25 POST` + `25 GET`) | 50 simultaneous requests | **Pass** |
| **Pre-seeded Database Volume** | 950 records (1,001 after burst) | $\le 1,000$ records | **Pass** |
| **$p_{50}$ (Median) Latency** | `153 ms` | — | Recorded |
| **$p_{95}$ Latency** | **`209 ms`** | **$\le 300\text{ ms}$** | **Pass** |
| **Maximum Latency** | `214 ms` | — | Recorded |
| **HTTP Error Rate** | `0%` (`50/50` expected `201`/`200`) | `0%` | **Pass** |

---

## 3. Console Output Evidence

    [NFR-01] Concurrent requests=50, existing records=950 -> p50=153 ms, p95=209 ms (threshold <= 300 ms), max=214 ms
    Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in com.group25.reservation.PerformanceNfr01Test