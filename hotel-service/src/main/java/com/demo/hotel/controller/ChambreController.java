package com.demo.hotel.controller;

import com.demo.hotel.dto.ChambreRequest;
import com.demo.hotel.dto.ChambreResponse;
import com.demo.hotel.service.ChambreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Couche REST du microservice Hôtel : traduction HTTP, aucune règle métier.
 */
@RestController
@RequestMapping("/api/chambres")
@Tag(name = "Chambres", description = "Gestion des chambres d'hôtel (CRUD V1)")
public class ChambreController {

    private final ChambreService service;

    public ChambreController(ChambreService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Ajouter une chambre", description = "Retourne 201 Created et l'en-tête Location.")
    public ResponseEntity<ChambreResponse> create(@Valid @RequestBody ChambreRequest request) {
        ChambreResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/chambres/" + created.getId()))
                .body(created);
    }

    @GetMapping
    @Operation(summary = "Lister toutes les chambres")
    public List<ChambreResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une chambre par son id")
    public ChambreResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une chambre existante")
    public ChambreResponse update(@PathVariable Long id, @Valid @RequestBody ChambreRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une chambre")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
