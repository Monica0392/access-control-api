package com.accesscontrol.api.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Resultado de la validación de acceso")
public class AccessValidationResponse {

    @Schema(description = "Indica si el acceso fue autorizado", example = "true")
    private boolean authorized;

    @Schema(description = "Motivo de la decisión", example = "Acceso autorizado")
    private String reason;

    @Schema(description = "Nombre del residente, si aplica", example = "Ana Pérez")
    private String residentName;

    @Schema(description = "Apartamento asociado", example = "A-101")
    private String apartment;

    @Schema(description = "Nombre de la zona del dispositivo", example = "Gimnasio")
    private String zoneName;

    @Schema(description = "Estado de cartera del residente", example = "PAGADO")
    private String portfolioStatus;
}
