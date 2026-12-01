package com.demo.hotel.service;

import com.demo.hotel.dto.ChambreRequest;
import com.demo.hotel.dto.ChambreResponse;
import com.demo.hotel.entity.Chambre;
import com.demo.hotel.exception.ResourceNotFoundException;
import com.demo.hotel.repository.ChambreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Couche service du microservice Hôtel : règles métier, aucune notion HTTP.
 */
@Service
@Transactional(readOnly = true)
public class ChambreService {

    private final ChambreRepository repository;

    public ChambreService(ChambreRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ChambreResponse create(ChambreRequest request) {
        Chambre chambre = new Chambre(null, request.getType(), request.getCapacite(), request.getNombreDisponible());
        Chambre saved = repository.save(chambre);
        return toResponse(saved);
    }

    public List<ChambreResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ChambreResponse findById(Long id) {
        return toResponse(getChambreOrThrow(id));
    }

    @Transactional
    public ChambreResponse update(Long id, ChambreRequest request) {
        Chambre chambre = getChambreOrThrow(id);
        chambre.setType(request.getType());
        chambre.setCapacite(request.getCapacite());
        chambre.setNombreDisponible(request.getNombreDisponible());
        Chambre updated = repository.save(chambre);
        return toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        Chambre chambre = getChambreOrThrow(id);
        repository.delete(chambre);
    }

    private Chambre getChambreOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune chambre trouvée avec l'id " + id));
    }

    private ChambreResponse toResponse(Chambre chambre) {
        return new ChambreResponse(
                chambre.getId(),
                chambre.getType(),
                chambre.getCapacite(),
                chambre.getNombreDisponible()
        );
    }
}
