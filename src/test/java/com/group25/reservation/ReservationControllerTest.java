package com.group25.reservation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationService service;

    private final LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
    private final LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 0);

    @Test
    void createsReservationViaPost() throws Exception {
        String json = """
            {"roomName":"A101","studentId":"S1",
             "start":"2026-12-10T10:00:00","end":"2026-12-10T12:00:00"}
            """;
        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.roomName").value("A101"));
    }

    @Test
    void listsReservationsViaGet() throws Exception {
        service.book("A101", "S1", start, end);
        mockMvc.perform(get("/api/reservations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].roomName").value("A101"));
    }
    
    @Test
    void rejectsOverlappingReservationWith409() throws Exception {
        service.book("A101", "S1", start, end);
        String json = """
            {"roomName":"A101","studentId":"S2",
             "start":"2026-12-10T11:00:00","end":"2026-12-10T13:00:00"}
            """;
        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isConflict());
    }

    @Test
    void rejectsSundayReservationWith400() throws Exception {
        String json = """
            {"roomName":"A101","studentId":"S1",
             "start":"2026-12-13T10:00:00","end":"2026-12-13T11:00:00"}
            """;
        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.emptyString())));
    }

    @Test
    void cancelsReservationViaDeleteAndShowsCancelledInGet() throws Exception {
        Reservation saved = service.book("A101", "S1", start, end);

        mockMvc.perform(delete("/api/reservations/{id}", saved.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/reservations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(saved.getId()))
            .andExpect(jsonPath("$[0].status").value("CANCELLED"));
    }

    @Test
    void returns404WhenCancellingNonExistentReservation() throws Exception {
        mockMvc.perform(delete("/api/reservations/{id}", 99999L))
            .andExpect(status().isNotFound())
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.emptyString())));
    }
}