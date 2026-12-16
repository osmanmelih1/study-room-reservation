package com.group25.reservation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CancellationRulesTest {
    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(Instant.parse("2026-12-16T09:45:00Z"), ZoneId.of("Europe/Istanbul"));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationRepository repository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private Long reservationId;

    private long extractId(MvcResult res) throws Exception {
        JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    @BeforeEach
    void setUp() throws Exception {
        repository.deleteAll();
        String payload = """
            {"roomName":"A101","studentId":"S101",
             "start":"2026-12-16T13:00:00","end":"2026-12-16T14:00:00"}
            """;
        MvcResult res = mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andReturn();
        reservationId = extractId(res);
    }

    @Test
    void studentCanCancelOwnReservationExactly15MinutesBeforeStart() throws Exception {
        String payload = """
            {"roomName":"B102","studentId":"S101",
             "start":"2026-12-16T13:00:00","end":"2026-12-16T14:00:00"}
            """;
        MvcResult res = mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andReturn();
        long id = extractId(res);

        mockMvc.perform(delete("/api/reservations/{id}", id)
                .header("X-Student-Id", "S101")
                .header("X-User-Role", "STUDENT"))
            .andExpect(status().isNoContent());
    }

    @Test
    void studentCannotCancelWithin14Minutes59SecondsOfStart() throws Exception {
        String payload = """
            {"roomName":"B103","studentId":"S101",
             "start":"2026-12-16T12:59:59","end":"2026-12-16T13:59:59"}
            """;
        MvcResult res = mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andReturn();
        long id = extractId(res);

        mockMvc.perform(delete("/api/reservations/{id}", id)
                .header("X-Student-Id", "S101")
                .header("X-User-Role", "STUDENT"))
            .andExpect(status().isForbidden());
    }

    @Test
    void studentCannotCancelAnotherStudentsReservation() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                .header("X-Student-Id", "S999")
                .header("X-User-Role", "STUDENT"))
            .andExpect(status().isForbidden());
    }

    @Test
    void missingXUserRoleDefaultsToStudentRules() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                .header("X-Student-Id", "S999"))
            .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                .header("X-Student-Id", "S101"))
            .andExpect(status().isNoContent());
    }

    @Test
    void missingOrBlankXStudentIdReturns403ForStudent() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                .header("X-User-Role", "STUDENT"))
            .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                .header("X-Student-Id", "   ")
                .header("X-User-Role", "STUDENT"))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCancelAnyReservationEvenWithin15Minutes() throws Exception {
        String payload = """
            {"roomName":"B104","studentId":"S202",
             "start":"2026-12-16T12:50:00","end":"2026-12-16T13:50:00"}
            """;
        MvcResult res = mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andReturn();
        long id = extractId(res);

        mockMvc.perform(delete("/api/reservations/{id}", id)
                .header("X-User-Role", "ADMIN"))
            .andExpect(status().isNoContent());
    }

    @Test
    void cancellingAlreadyCancelledReservationReturns409Conflict() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                .header("X-Student-Id", "S101")
                .header("X-User-Role", "STUDENT"))
            .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/reservations/{id}", reservationId)
                .header("X-Student-Id", "S101")
                .header("X-User-Role", "STUDENT"))
            .andExpect(status().isConflict());
    }
}
