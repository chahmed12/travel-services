package com.demo.payment.controller;

import com.demo.payment.dto.CompteRequest;
import com.demo.payment.dto.CompteResponse;
import com.demo.payment.service.CompteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
 * Couche REST : traduit le protocole HTTP (URL, méthode, JSON, statuts) vers les appels au service.
 * Aucune règle métier ici.
 */
@RestController
@RequestMapping("/api/comptes")
@Tag(name = "Comptes", description = "Gestion des comptes bancaires (CRUD V1)")
public class CompteController {

    private final CompteService service;

    public CompteController(CompteService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Créer un compte", description = "Retourne 201 Created et l'en-tête Location.")
    public ResponseEntity<CompteResponse> create(@Valid @RequestBody CompteRequest request) {
        CompteResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/comptes/" + created.getId()))
                .body(created);
    }

    @GetMapping
    @Operation(summary = "Lister tous les comptes")
    public List<CompteResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un compte par son id")
    public CompteResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un compte existant")
    public CompteResponse update(@PathVariable Long id, @Valid @RequestBody CompteRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un compte")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
