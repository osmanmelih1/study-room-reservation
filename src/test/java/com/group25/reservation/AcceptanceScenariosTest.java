package com.group25.reservation;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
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
class AcceptanceScenariosTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void scenario1_AC01_happyPathBookingReturns201AndAppearsInList() throws Exception {
        String payload = """
            {"roomName":"A101","studentId":"S1",
             "start":"2026-12-18T10:00:00","end":"2026-12-18T11:00:00"}
            """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.roomName").value("A101"))
            .andExpect(jsonPath("$.studentId").value("S1"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(get("/api/reservations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].roomName").value("A101"))
            .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void scenario2_AC05_overlappingActiveBookingReturns409Conflict() throws Exception {
        String firstBooking = """
            {"roomName":"A101","studentId":"S1",
             "start":"2026-12-18T10:00:00","end":"2026-12-18T11:00:00"}
            """;
        String overlappingBooking = """
            {"roomName":"A101","studentId":"S2",
             "start":"2026-12-18T10:30:00","end":"2026-12-18T11:30:00"}
            """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(firstBooking))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(overlappingBooking))
            .andExpect(status().isConflict());

        mockMvc.perform(get("/api/reservations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].studentId").value("S1"))
            .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void scenario6_AC03_bookingOutsideOperatingHoursReturns400BadRequest() throws Exception {
        String sundayBooking = """
            {"roomName":"A101","studentId":"S1",
             "start":"2026-12-20T10:00:00","end":"2026-12-20T11:00:00"}
            """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sundayBooking))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/reservations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));
    }
}