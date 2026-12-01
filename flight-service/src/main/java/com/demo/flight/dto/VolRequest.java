package com.demo.flight.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO d'entrée pour créer/modifier un vol, portant les règles de validation.
 */
@Schema(description = "Données pour créer ou modifier un vol")
public class VolRequest {

    @Schema(description = "Numéro unique du vol", example = "AF-1234")
    @NotBlank(message = "Le numéro est obligatoire")
    @Size(max = 50, message = "Le numéro ne doit pas dépasser 50 caractères")
    private String numero;

    @Schema(description = "Nombre de sièges disponibles (>= 0)", example = "150")
    @NotNull(message = "Le nombre de sièges disponibles est obligatoire")
    @PositiveOrZero(message = "Le nombre de sièges disponibles doit être supérieur ou égal à 0")
    private Integer nombreSiegesDisponibles;

    public VolRequest() {
    }

    public VolRequest(String numero, Integer nombreSiegesDisponibles) {
        this.numero = numero;
        this.nombreSiegesDisponibles = nombreSiegesDisponibles;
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
