package com.group25.reservation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

        // RED adımı için kasıtlı olarak 201 yerine 202 (isAccepted) bekliyoruz:
        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isAccepted());
    }
}