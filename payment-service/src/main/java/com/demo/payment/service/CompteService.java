package com.demo.payment.service;

import com.demo.payment.dto.CompteRequest;
import com.demo.payment.dto.CompteResponse;
import com.demo.payment.entity.Compte;
import com.demo.payment.exception.DuplicateResourceException;
import com.demo.payment.exception.ResourceNotFoundException;
import com.demo.payment.repository.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Couche service : contient les règles métier et orchestre le repository.
 * Aucune notion HTTP ici (pas de ResponseEntity, pas de statut) : le service reste réutilisable.
 */
@Service
@Transactional(readOnly = true)
public class CompteService {

    private final CompteRepository repository;

    /**
     * Injection par constructeur : dépendance explicite, testable, immuable.
     */
    public CompteService(CompteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CompteResponse create(CompteRequest request) {
        if (repository.existsByNumero(request.getNumero())) {
            throw new DuplicateResourceException(
                    "Un compte avec le numéro '" + request.getNumero() + "' existe déjà");
        }
        Compte compte = new Compte(null, request.getNumero(), request.getSolde());
        Compte saved = repository.save(compte);
        return toResponse(saved);
    }

    public List<CompteResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public CompteResponse findById(Long id) {
        return toResponse(getCompteOrThrow(id));
    }

    @Transactional
    public CompteResponse update(Long id, CompteRequest request) {
        Compte compte = getCompteOrThrow(id);

        if (repository.existsByNumeroAndIdNot(request.getNumero(), id)) {
            throw new DuplicateResourceException(
                    "Un autre compte porte déjà le numéro '" + request.getNumero() + "'");
        }

        compte.setNumero(request.getNumero());
        compte.setSolde(request.getSolde());
        Compte updated = repository.save(compte);
        return toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        Compte compte = getCompteOrThrow(id);
        repository.delete(compte);
    }

    private Compte getCompteOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun compte trouvé avec l'id " + id));
    }

    private CompteResponse toResponse(Compte compte) {
        return new CompteResponse(compte.getId(), compte.getNumero(), compte.getSolde());
    }
}
