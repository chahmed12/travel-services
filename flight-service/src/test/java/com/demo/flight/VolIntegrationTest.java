package com.demo.flight;

import com.demo.flight.dto.VolRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test d'intégration CRUD complet sur H2 réel pour le microservice Vols.
 */
@SpringBootTest
@AutoConfigureMockMvc
class VolIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullCrudFlow() throws Exception {
        VolRequest createRequest = new VolRequest("IT-VOL-001", 180);

        String createBody = mockMvc.perform(post("/api/vols")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.numero").value("IT-VOL-001"))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(createBody).get("id").asLong();

        mockMvc.perform(get("/api/vols/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("IT-VOL-001"))
                .andExpect(jsonPath("$.nombreSiegesDisponibles").value(180));

        VolRequest updateRequest = new VolRequest("IT-VOL-001", 90);
        mockMvc.perform(put("/api/vols/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreSiegesDisponibles").value(90));

        mockMvc.perform(delete("/api/vols/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/vols/{id}", id))
                .andExpect(status().isNotFound());
    }
}
