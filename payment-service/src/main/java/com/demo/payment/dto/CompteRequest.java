package com.demo.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO d'entrée : données envoyées par le client pour créer/modifier un compte.
 * Il ne contient pas l'id (généré par la base). Il porte les règles de validation.
 */
@Schema(description = "Données pour créer ou modifier un compte")
public class CompteRequest {

    @Schema(description = "Numéro unique du compte", example = "ACC-0001")
    @NotBlank(message = "Le numéro est obligatoire")
    @Size(max = 50, message = "Le numéro ne doit pas dépasser 50 caractères")
    private String numero;

    @Schema(description = "Solde du compte (>= 0)", example = "1500.00")
    @NotNull(message = "Le solde est obligatoire")
    @DecimalMin(value = "0.0", message = "Le solde doit être supérieur ou égal à 0")
    @Digits(integer = 17, fraction = 2, message = "Le solde doit avoir au maximum 2 décimales")
    private BigDecimal solde;

    public CompteRequest() {
    }

    public CompteRequest(String numero, BigDecimal solde) {
        this.numero = numero;
        this.solde = solde;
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
