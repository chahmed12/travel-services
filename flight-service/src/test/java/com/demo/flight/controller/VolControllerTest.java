package com.demo.flight.controller;

import com.demo.flight.dto.VolRequest;
import com.demo.flight.dto.VolResponse;
import com.demo.flight.exception.DuplicateResourceException;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.service.VolService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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
 * Tests de la couche web Vols (MockMvc), service mocké.
 */
@WebMvcTest(VolController.class)
class VolControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VolService service;

    @Test
    void create_shouldReturn201_withLocation() throws Exception {
        VolRequest request = new VolRequest("AF-1234", 150);
        when(service.create(any(VolRequest.class)))
                .thenReturn(new VolResponse(1L, "AF-1234", 150));

        mockMvc.perform(post("/api/vols")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/vols/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numero").value("AF-1234"))
                .andExpect(jsonPath("$.nombreSiegesDisponibles").value(150));
    }

    @Test
    void create_shouldReturn400_whenBodyInvalid() throws Exception {
        VolRequest invalid = new VolRequest("", -10);

        mockMvc.perform(post("/api/vols")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.numero").exists())
                .andExpect(jsonPath("$.details.nombreSiegesDisponibles").exists());
    }

    @Test
    void create_shouldReturn409_whenDuplicate() throws Exception {
        VolRequest request = new VolRequest("AF-1234", 150);
        when(service.create(any(VolRequest.class)))
                .thenThrow(new DuplicateResourceException("existe déjà"));

        mockMvc.perform(post("/api/vols")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void findAll_shouldReturn200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new VolResponse(1L, "AF-1234", 150)));

        mockMvc.perform(get("/api/vols"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value("AF-1234"));
    }

    @Test
    void findById_shouldReturn200_whenExists() throws Exception {
        when(service.findById(1L)).thenReturn(new VolResponse(1L, "AF-1234", 150));

        mockMvc.perform(get("/api/vols/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void findById_shouldReturn404_whenMissing() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("introuvable"));

        mockMvc.perform(get("/api/vols/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void update_shouldReturn200_whenValid() throws Exception {
        VolRequest request = new VolRequest("AF-9999", 80);
        when(service.update(eq(1L), any(VolRequest.class)))
                .thenReturn(new VolResponse(1L, "AF-9999", 80));

        mockMvc.perform(put("/api/vols/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("AF-9999"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/vols/{id}", 1L))
                .andExpect(status().isNoContent());
    }
}
