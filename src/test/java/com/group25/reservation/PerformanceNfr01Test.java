package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

// NFR-01: p95 response time <= 300 ms under 50 concurrent requests with up to 1,000 stored records.
@Tag("performance")
@SpringBootTest
@AutoConfigureMockMvc
class PerformanceNfr01Test {

    private static final int CONCURRENT_REQUESTS = 50;
    private static final int EXISTING_RECORDS = 950;
    private static final long P95_THRESHOLD_MS = 300L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationRepository repository;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void p95LatencyRemainsUnder300MsFor50ConcurrentRequests() throws Exception {
        seedExistingReservations(EXISTING_RECORDS);

        // Warm up DispatcherServlet, Jackson, and H2 query paths before timed measurement.
        mockMvc.perform(get("/api/reservations")).andReturn();
        String warmUpPayload = """
            {"roomName":"WARMUP-ROOM","studentId":"S-WARM",
             "start":"2026-12-10T10:00:00","end":"2026-12-10T11:00:00"}
            """;
        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(warmUpPayload))
            .andReturn();

        CyclicBarrier startGate = new CyclicBarrier(CONCURRENT_REQUESTS);
        ExecutorService pool = Executors.newFixedThreadPool(CONCURRENT_REQUESTS);
        List<Future<Long>> latencyFutures = new ArrayList<>();

        for (int i = 0; i < CONCURRENT_REQUESTS; i++) {
            final int index = i;
            Callable<Long> task = () -> {
                startGate.await(5, TimeUnit.SECONDS);
                long startedAt = System.nanoTime();
                MvcResult result;
                if (index % 2 == 0) {
                    String payload = String.format(
                        "{\"roomName\":\"PERF-R%02d\",\"studentId\":\"S%03d\",\"start\":\"2026-12-10T10:00:00\",\"end\":\"2026-12-10T11:00:00\"}",
                        index, index);
                    result = mockMvc.perform(post("/api/reservations")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                        .andReturn();
                    assertEquals(201, result.getResponse().getStatus());
                } else {
                    result = mockMvc.perform(get("/api/reservations")).andReturn();
                    assertEquals(200, result.getResponse().getStatus());
                }
                return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
            };
            latencyFutures.add(pool.submit(task));
        }

        List<Long> latenciesMs = new ArrayList<>(CONCURRENT_REQUESTS);
        for (Future<Long> future : latencyFutures) {
            latenciesMs.add(future.get(15, TimeUnit.SECONDS));
        }
        pool.shutdown();

        Collections.sort(latenciesMs);
        long p50LatencyMs = latenciesMs.get((int) Math.ceil(0.50 * latenciesMs.size()) - 1);
        long p95LatencyMs = latenciesMs.get((int) Math.ceil(0.95 * latenciesMs.size()) - 1);
        long maxLatencyMs = latenciesMs.get(latenciesMs.size() - 1);

        System.out.printf(
            "[NFR-01] Concurrent requests=%d, existing records=%d -> p50=%d ms, p95=%d ms (threshold <= %d ms), max=%d ms%n",
            CONCURRENT_REQUESTS, EXISTING_RECORDS, p50LatencyMs, p95LatencyMs, P95_THRESHOLD_MS, maxLatencyMs);

        assertTrue(
            p95LatencyMs <= P95_THRESHOLD_MS,
            String.format("Expected p95 latency <= %d ms under %d concurrent requests, but measured %d ms (all=%s)",
                P95_THRESHOLD_MS, CONCURRENT_REQUESTS, p95LatencyMs, latenciesMs));
    }

    private void seedExistingReservations(int count) {
        List<Reservation> batch = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int dayOffset = i / 20;
            LocalDateTime start = LocalDateTime.of(2026, 11, 2, 9, 0).plusDays(dayOffset);
            LocalDateTime end = start.plusHours(1);
            batch.add(new Reservation("SEED-ROOM-" + (i % 20), "SEED-S" + i, start, end));
        }
        repository.saveAll(batch);
    }
}