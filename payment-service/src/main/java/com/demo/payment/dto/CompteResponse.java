package com.demo.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * DTO de sortie : représentation d'un compte renvoyée au client.
 * Découple l'API de l'entité JPA.
 */
@Schema(description = "Représentation d'un compte renvoyée par l'API")
public class CompteResponse {

    @Schema(description = "Identifiant technique", example = "1")
    private Long id;

    @Schema(description = "Numéro du compte", example = "ACC-0001")
    private String numero;

    @Schema(description = "Solde du compte", example = "1500.00")
    private BigDecimal solde;

    public CompteResponse() {
    }

    public CompteResponse(Long id, String numero, BigDecimal solde) {
        this.id = id;
        this.numero = numero;
        this.solde = solde;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public BigDecimal getSolde() {
        return solde;
    }
}
