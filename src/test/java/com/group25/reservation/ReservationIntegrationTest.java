package com.group25.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        repository.deleteAll();
    }

    @Test
    void booksReservationViaPostAndListsItViaGet() throws Exception {
        String payload = """
            {"roomName":"A101","studentId":"S101",
             "start":"2026-12-10T10:00:00","end":"2026-12-10T12:00:00"}
            """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.roomName").value("A101"))
            .andExpect(jsonPath("$.studentId").value("S101"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(get("/api/reservations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].roomName").value("A101"))
            .andExpect(jsonPath("$[0].studentId").value("S101"))
            .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        assertEquals(1L, repository.count());
    }

    @Test
    void cancelsReservationViaDeleteAndRebooksSameSlot() throws Exception {
        String firstBooking = """
            {"roomName":"B202","studentId":"S201",
             "start":"2026-12-11T14:00:00","end":"2026-12-11T16:00:00"}
            """;

        MvcResult createdResult = mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(firstBooking))
            .andExpect(status().isCreated())
            .andReturn();

        String body = createdResult.getResponse().getContentAsString();
        long reservationId = Long.parseLong(body.replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(delete("/api/reservations/{id}", reservationId).header("X-User-Role", "ADMIN"))
            .andExpect(status().isNoContent());

        String rebookSameSlot = """
            {"roomName":"B202","studentId":"S202",
             "start":"2026-12-11T14:00:00","end":"2026-12-11T16:00:00"}
            """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(rebookSameSlot))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.roomName").value("B202"))
            .andExpect(jsonPath("$.studentId").value("S202"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));

        assertEquals(2L, repository.count());
        long activeCount = repository.findByRoomName("B202").stream()
            .filter(r -> r.getStatus() == ReservationStatus.ACTIVE)
            .count();
        long cancelledCount = repository.findByRoomName("B202").stream()
            .filter(r -> r.getStatus() == ReservationStatus.CANCELLED)
            .count();
        assertEquals(1L, activeCount);
        assertEquals(1L, cancelledCount);
    }

    @Test
    void conflictingBookingReturns409AndCreatesNoNewRow() throws Exception {
        String initialBooking = """
            {"roomName":"LAB-01","studentId":"S301",
             "start":"2026-12-14T09:00:00","end":"2026-12-14T11:00:00"}
            """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(initialBooking))
            .andExpect(status().isCreated());

        assertEquals(1L, repository.count());

        String conflictingBooking = """
            {"roomName":"LAB-01","studentId":"S302",
             "start":"2026-12-14T10:00:00","end":"2026-12-14T12:00:00"}
            """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(conflictingBooking))
            .andExpect(status().isConflict());

        assertEquals(1L, repository.count(), "Conflicting booking must not insert a new row into H2");
    }
}