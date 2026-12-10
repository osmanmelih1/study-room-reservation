package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// NFR-02 / ADR-002: simultaneous bookings for the same room and slot must not both succeed.
@SpringBootTest
class ConcurrentBookingTest {

    private static final int THREADS = 10;

    @Autowired
    private ReservationRepository repository;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void onlyOneOfTenSimultaneousBookingsSucceeds() throws Exception {
        // All threads wait here after reading the existing reservations, so every thread
        // finishes its overlap check before any thread saves (the race from risk R-06).
        // The timeout keeps the test from hanging once booking is serialised per room.
        CyclicBarrier afterRead = new CyclicBarrier(THREADS);
        ReservationRepository slowRepository = (ReservationRepository) Proxy.newProxyInstance(
                ReservationRepository.class.getClassLoader(),
                new Class<?>[] {ReservationRepository.class},
                (proxy, method, args) -> {
                    Object result;
                    try {
                        result = method.invoke(repository, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                    if (method.getName().equals("findByRoomName")) {
                        try {
                            afterRead.await(1, TimeUnit.SECONDS);
                        } catch (Exception barrierBrokenOrTimedOut) {
                            // expected when bookings no longer run in parallel
                        }
                    }
                    return result;
                });
        ReservationService service = new ReservationService(slowRepository);

        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 0);
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            String studentId = "S" + i;
            Callable<Boolean> booking = () -> {
                try {
                    service.book("A101", studentId, start, end);
                    return true;
                } catch (ReservationConflictException e) {
                    return false;
                }
            };
            results.add(pool.submit(booking));
        }
        int successes = 0;
        for (Future<Boolean> result : results) {
            if (result.get(10, TimeUnit.SECONDS)) {
                successes++;
            }
        }
        pool.shutdown();

        assertEquals(1, successes, "exactly one booking should succeed");
        assertEquals(1, repository.findByRoomName("A101").size(), "exactly one reservation should be saved");
    }
}
