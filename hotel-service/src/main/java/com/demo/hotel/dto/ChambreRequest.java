package com.demo.hotel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO d'entrée pour créer/modifier une chambre, portant les règles de validation.
 */
@Schema(description = "Données pour créer ou modifier une chambre")
public class ChambreRequest {

    @Schema(description = "Type de chambre", example = "Double")
    @NotBlank(message = "Le type est obligatoire")
    @Size(max = 50, message = "Le type ne doit pas dépasser 50 caractères")
    private String type;

    @Schema(description = "Capacité (strictement positive)", example = "2")
    @NotNull(message = "La capacité est obligatoire")
    @Positive(message = "La capacité doit être strictement positive")
    private Integer capacite;

    @Schema(description = "Nombre de chambres disponibles (>= 0)", example = "5")
    @NotNull(message = "Le nombre disponible est obligatoire")
    @PositiveOrZero(message = "Le nombre disponible doit être supérieur ou égal à 0")
    private Integer nombreDisponible;

    public ChambreRequest() {
    }

    public ChambreRequest(String type, Integer capacite, Integer nombreDisponible) {
        this.type = type;
        this.capacite = capacite;
        this.nombreDisponible = nombreDisponible;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getCapacite() {
        return capacite;
    }

    public void setCapacite(Integer capacite) {
        this.capacite = capacite;
    }

    public Integer getNombreDisponible() {
        return nombreDisponible;
    }

    public void setNombreDisponible(Integer nombreDisponible) {
        this.nombreDisponible = nombreDisponible;
    }
}
