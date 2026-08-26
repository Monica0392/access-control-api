package com.accesscontrol.api.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud de validación de acceso NFC")
public class AccessValidationRequest {

    @NotBlank(message = "uid es obligatorio")
    @Size(max = 100, message = "uid no puede superar 100 caracteres")
    @Schema(description = "UID de la credencial NFC", example = "04A1B2C3D4E5F6", requiredMode = Schema.RequiredMode.REQUIRED)
    private String uid;

    @NotBlank(message = "deviceId es obligatorio")
    @Size(max = 100, message = "deviceId no puede superar 100 caracteres")
    @Schema(description = "Serial del dispositivo lector", example = "GYM-001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String deviceId;
}
