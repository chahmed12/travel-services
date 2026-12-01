package com.demo.hotel.repository;

import com.demo.hotel.entity.Chambre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Accès aux données pour l'entité Chambre.
 */
@Repository
public interface ChambreRepository extends JpaRepository<Chambre, Long> {
}
