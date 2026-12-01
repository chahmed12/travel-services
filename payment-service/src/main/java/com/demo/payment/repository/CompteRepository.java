package com.demo.payment.repository;

import com.demo.payment.entity.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Accès aux données pour l'entité Compte.
 * Spring Data JPA génère l'implémentation à l'exécution à partir de cette interface.
 */
@Repository
public interface CompteRepository extends JpaRepository<Compte, Long> {

    boolean existsByNumero(String numero);

    boolean existsByNumeroAndIdNot(String numero, Long id);
}
