package com.demo.payment;

import com.demo.payment.dto.CompteRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test d'intégration CRUD complet : contexte Spring réel + base H2 réelle.
 * Parcourt POST → GET → PUT → DELETE → GET (404).
 */
@SpringBootTest
@AutoConfigureMockMvc
class CompteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullCrudFlow() throws Exception {
        CompteRequest createRequest = new CompteRequest("IT-ACCT-001", new BigDecimal("200.00"));

        String createBody = mockMvc.perform(post("/api/comptes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.numero").value("IT-ACCT-001"))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(createBody).get("id").asLong();

        mockMvc.perform(get("/api/comptes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("IT-ACCT-001"))
                .andExpect(jsonPath("$.solde").value(200.00));

        CompteRequest updateRequest = new CompteRequest("IT-ACCT-001", new BigDecimal("350.50"));
        mockMvc.perform(put("/api/comptes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solde").value(350.50));

        mockMvc.perform(delete("/api/comptes/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/comptes/{id}", id))
                .andExpect(status().isNotFound());
    }
}
