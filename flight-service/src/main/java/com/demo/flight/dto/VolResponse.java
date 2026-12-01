package com.demo.flight.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de sortie représentant un vol renvoyé au client.
 */
@Schema(description = "Représentation d'un vol renvoyée par l'API")
public class VolResponse {

    @Schema(description = "Identifiant technique", example = "1")
    private Long id;

    @Schema(description = "Numéro du vol", example = "AF-1234")
    private String numero;

    @Schema(description = "Nombre de sièges disponibles", example = "150")
    private Integer nombreSiegesDisponibles;

    public VolResponse() {
    }

    public VolResponse(Long id, String numero, Integer nombreSiegesDisponibles) {
        this.id = id;
        this.numero = numero;
        this.nombreSiegesDisponibles = nombreSiegesDisponibles;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public Integer getNombreSiegesDisponibles() {
        return nombreSiegesDisponibles;
    }
}
