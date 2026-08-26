package com.accesscontrol.api.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
@Schema(description = "Respuesta de error estandarizada")
public class ErrorResponse {

    @Schema(example = "2026-07-27T20:00:00Z")
    private Instant timestamp;

    @Schema(example = "400")
    private int status;

    @Schema(example = "Bad Request")
    private String error;

    @Schema(example = "Errores de validación en la solicitud")
    private String message;

    @Schema(example = "/api/v1/access/validate")
    private String path;

    @Schema(description = "Detalle de errores de validación")
    private List<String> details;
}
