package com.demo.flight.repository;

import com.demo.flight.entity.Vol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Accès aux données pour l'entité Vol.
 */
@Repository
public interface VolRepository extends JpaRepository<Vol, Long> {

    boolean existsByNumero(String numero);

    boolean existsByNumeroAndIdNot(String numero, Long id);
}
