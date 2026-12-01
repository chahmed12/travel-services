package com.demo.flight.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Entité métier du microservice Vols.
 * Une seule table métier : "vol". Aucune gestion de dates ni de réservations (V1).
 */
@Entity
@Table(
        name = "vol",
        uniqueConstraints = @UniqueConstraint(name = "uk_vol_numero", columnNames = "numero")
)
public class Vol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true, length = 50)
    private String numero;

    @Column(name = "nombre_sieges_disponibles", nullable = false)
    private Integer nombreSiegesDisponibles;

    public Vol() {
    }

    public Vol(Long id, String numero, Integer nombreSiegesDisponibles) {
        this.id = id;
        this.numero = numero;
        this.nombreSiegesDisponibles = nombreSiegesDisponibles;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Integer getNombreSiegesDisponibles() {
        return nombreSiegesDisponibles;
    }

    public void setNombreSiegesDisponibles(Integer nombreSiegesDisponibles) {
        this.nombreSiegesDisponibles = nombreSiegesDisponibles;
    }
}
