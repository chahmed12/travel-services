package com.demo.hotel.controller;

import com.demo.hotel.dto.ChambreRequest;
import com.demo.hotel.dto.ChambreResponse;
import com.demo.hotel.exception.ResourceNotFoundException;
import com.demo.hotel.service.ChambreService;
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
 * Tests de la couche web Hôtel (MockMvc), service mocké.
 */
@WebMvcTest(ChambreController.class)
class ChambreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChambreService service;

    @Test
    void create_shouldReturn201_withLocation() throws Exception {
        ChambreRequest request = new ChambreRequest("Double", 2, 5);
        when(service.create(any(ChambreRequest.class)))
                .thenReturn(new ChambreResponse(1L, "Double", 2, 5));

        mockMvc.perform(post("/api/chambres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/chambres/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.type").value("Double"))
                .andExpect(jsonPath("$.nombreDisponible").value(5));
    }

    @Test
    void create_shouldReturn400_whenBodyInvalid() throws Exception {
        ChambreRequest invalid = new ChambreRequest("", 0, -1);

        mockMvc.perform(post("/api/chambres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details.type").exists())
                .andExpect(jsonPath("$.details.capacite").exists())
                .andExpect(jsonPath("$.details.nombreDisponible").exists());
    }

    @Test
    void findAll_shouldReturn200() throws Exception {
        when(service.findAll()).thenReturn(List.of(new ChambreResponse(1L, "Double", 2, 5)));

        mockMvc.perform(get("/api/chambres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("Double"));
    }

    @Test
    void findById_shouldReturn200_whenExists() throws Exception {
        when(service.findById(1L)).thenReturn(new ChambreResponse(1L, "Double", 2, 5));

        mockMvc.perform(get("/api/chambres/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void findById_shouldReturn404_whenMissing() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("introuvable"));

        mockMvc.perform(get("/api/chambres/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void update_shouldReturn200_whenValid() throws Exception {
        ChambreRequest request = new ChambreRequest("Suite", 4, 2);
        when(service.update(eq(1L), any(ChambreRequest.class)))
                .thenReturn(new ChambreResponse(1L, "Suite", 4, 2));

        mockMvc.perform(put("/api/chambres/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Suite"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/chambres/{id}", 1L))
                .andExpect(status().isNoContent());
    }
}
