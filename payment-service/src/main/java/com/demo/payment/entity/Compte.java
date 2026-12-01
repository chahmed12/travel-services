package com.demo.payment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

/**
 * Entité métier du microservice Paiement.
 * Une seule table métier : "compte".
 */
@Entity
@Table(
        name = "compte",
        uniqueConstraints = @UniqueConstraint(name = "uk_compte_numero", columnNames = "numero")
)
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true, length = 50)
    private String numero;

    @Column(name = "solde", nullable = false, precision = 19, scale = 2)
    private BigDecimal solde;

    public Compte() {
    }

    public Compte(Long id, String numero, BigDecimal solde) {
        this.id = id;
        this.numero = numero;
        this.solde = solde;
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

    public BigDecimal getSolde() {
        return solde;
    }

    public void setSolde(BigDecimal solde) {
        this.solde = solde;
    }
}
