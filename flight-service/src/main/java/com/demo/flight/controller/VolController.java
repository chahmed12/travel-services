package com.demo.flight.controller;

import com.demo.flight.dto.VolRequest;
import com.demo.flight.dto.VolResponse;
import com.demo.flight.service.VolService;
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
 * Couche REST du microservice Vols : traduction HTTP, aucune règle métier.
 */
@RestController
@RequestMapping("/api/vols")
@Tag(name = "Vols", description = "Gestion des vols (CRUD V1)")
public class VolController {

    private final VolService service;

    public VolController(VolService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Ajouter un vol", description = "Retourne 201 Created et l'en-tête Location.")
    public ResponseEntity<VolResponse> create(@Valid @RequestBody VolRequest request) {
        VolResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/vols/" + created.getId()))
                .body(created);
    }

    @GetMapping
    @Operation(summary = "Lister tous les vols")
    public List<VolResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un vol par son id")
    public VolResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un vol existant")
    public VolResponse update(@PathVariable Long id, @Valid @RequestBody VolRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un vol")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
