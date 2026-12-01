package com.demo.payment.controller;

import com.demo.payment.dto.CompteRequest;
import com.demo.payment.dto.CompteResponse;
import com.demo.payment.exception.DuplicateResourceException;
import com.demo.payment.exception.ResourceNotFoundException;
import com.demo.payment.service.CompteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests de la couche web (MockMvc) : le service est mocké.
 * Vérifie les codes HTTP et le contrat JSON.
 */
@WebMvcTest(CompteController.class)
class CompteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CompteService service;

    @Test
    void create_shouldReturn201_withLocation() throws Exception {
        CompteRequest request = new CompteRequest("ACC-001", new BigDecimal("100.00"));
        when(service.create(any(CompteRequest.class)))
                .thenReturn(new CompteResponse(1L, "ACC-001", new BigDecimal("100.00")));

        mockMvc.perform(post("/api/comptes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/comptes/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numero").value("ACC-001"))
                .andExpect(jsonPath("$.solde").value(100.00));
    }

    @Test
    void create_shouldReturn400_whenBodyInvalid() throws Exception {
        CompteRequest invalid = new CompteRequest("", new BigDecimal("-5.00"));

        mockMvc.perform(post("/api/comptes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.numero").exists())
                .andExpect(jsonPath("$.details.solde").exists());
    }

    @Test
    void create_shouldReturn409_whenDuplicate() throws Exception {
        CompteRequest request = new CompteRequest("ACC-001", new BigDecimal("100.00"));
        when(service.create(any(CompteRequest.class)))
                .thenThrow(new DuplicateResourceException("existe déjà"));

        mockMvc.perform(post("/api/comptes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void findAll_shouldReturn200() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new CompteResponse(1L, "ACC-001", new BigDecimal("100.00"))));

        mockMvc.perform(get("/api/comptes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value("ACC-001"));
    }

    @Test
    void findById_shouldReturn200_whenExists() throws Exception {
        when(service.findById(1L)).thenReturn(new CompteResponse(1L, "ACC-001", new BigDecimal("100.00")));

        mockMvc.perform(get("/api/comptes/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void findById_shouldReturn404_whenMissing() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("introuvable"));

        mockMvc.perform(get("/api/comptes/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void update_shouldReturn200_whenValid() throws Exception {
        CompteRequest request = new CompteRequest("ACC-002", new BigDecimal("250.00"));
        when(service.update(eq(1L), any(CompteRequest.class)))
                .thenReturn(new CompteResponse(1L, "ACC-002", new BigDecimal("250.00")));

        mockMvc.perform(put("/api/comptes/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("ACC-002"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/comptes/{id}", 1L))
                .andExpect(status().isNoContent());
    }
}
