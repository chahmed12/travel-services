package com.demo.flight.service;

import com.demo.flight.dto.VolRequest;
import com.demo.flight.dto.VolResponse;
import com.demo.flight.entity.Vol;
import com.demo.flight.exception.DuplicateResourceException;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.repository.VolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Couche service du microservice Vols : règles métier (unicité du numéro, not-found), aucune notion HTTP.
 */
@Service
@Transactional(readOnly = true)
public class VolService {

    private final VolRepository repository;

    public VolService(VolRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public VolResponse create(VolRequest request) {
        if (repository.existsByNumero(request.getNumero())) {
            throw new DuplicateResourceException(
                    "Un vol avec le numéro '" + request.getNumero() + "' existe déjà");
        }
        Vol vol = new Vol(null, request.getNumero(), request.getNombreSiegesDisponibles());
        Vol saved = repository.save(vol);
        return toResponse(saved);
    }

    public List<VolResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public VolResponse findById(Long id) {
        return toResponse(getVolOrThrow(id));
    }

    @Transactional
    public VolResponse update(Long id, VolRequest request) {
        Vol vol = getVolOrThrow(id);

        if (repository.existsByNumeroAndIdNot(request.getNumero(), id)) {
            throw new DuplicateResourceException(
                    "Un autre vol porte déjà le numéro '" + request.getNumero() + "'");
        }

        vol.setNumero(request.getNumero());
        vol.setNombreSiegesDisponibles(request.getNombreSiegesDisponibles());
        Vol updated = repository.save(vol);
        return toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        Vol vol = getVolOrThrow(id);
        repository.delete(vol);
    }

    private Vol getVolOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun vol trouvé avec l'id " + id));
    }

    private VolResponse toResponse(Vol vol) {
        return new VolResponse(vol.getId(), vol.getNumero(), vol.getNombreSiegesDisponibles());
    }
}
