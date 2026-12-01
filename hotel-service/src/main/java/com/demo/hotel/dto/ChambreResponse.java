package com.demo.hotel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de sortie représentant une chambre renvoyée au client.
 */
@Schema(description = "Représentation d'une chambre renvoyée par l'API")
public class ChambreResponse {

    @Schema(description = "Identifiant technique", example = "1")
    private Long id;

    @Schema(description = "Type de chambre", example = "Double")
    private String type;

    @Schema(description = "Capacité", example = "2")
    private Integer capacite;

    @Schema(description = "Nombre de chambres disponibles", example = "5")
    private Integer nombreDisponible;

    public ChambreResponse() {
    }

    public ChambreResponse(Long id, String type, Integer capacite, Integer nombreDisponible) {
        this.id = id;
        this.type = type;
        this.capacite = capacite;
        this.nombreDisponible = nombreDisponible;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public Integer getCapacite() {
        return capacite;
    }

    public Integer getNombreDisponible() {
        return nombreDisponible;
    }
}
