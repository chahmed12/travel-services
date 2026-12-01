package com.demo.hotel;

import com.demo.hotel.dto.ChambreRequest;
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
 * Test d'intégration CRUD complet sur H2 réel pour le microservice Hôtel.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ChambreIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullCrudFlow() throws Exception {
        ChambreRequest createRequest = new ChambreRequest("Double", 2, 5);

        String createBody = mockMvc.perform(post("/api/chambres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.type").value("Double"))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(createBody).get("id").asLong();

        mockMvc.perform(get("/api/chambres/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Double"))
                .andExpect(jsonPath("$.capacite").value(2));

        ChambreRequest updateRequest = new ChambreRequest("Suite", 4, 2);
        mockMvc.perform(put("/api/chambres/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Suite"))
                .andExpect(jsonPath("$.nombreDisponible").value(2));

        mockMvc.perform(delete("/api/chambres/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/chambres/{id}", id))
                .andExpect(status().isNotFound());
    }
}
