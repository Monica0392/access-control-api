package com.accesscontrol.api.controller;

import com.accesscontrol.api.application.port.in.ValidateAccessUseCase;
import com.accesscontrol.api.controller.dto.AccessValidationRequest;
import com.accesscontrol.api.controller.dto.AccessValidationResponse;
import com.accesscontrol.api.domain.model.AccessValidationResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/access")
@RequiredArgsConstructor
@Tag(name = "Access Control", description = "Validación de acceso mediante credenciales NFC")
public class AccessController {

    private final ValidateAccessUseCase validateAccessUseCase;

    @PostMapping(
            value = "/validate",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Validar acceso NFC",
            description = """
                    Valida una credencial NFC contra el estado de cartera del residente
                    y los permisos de zona del dispositivo. Siempre registra el intento
                    en la tabla acceso.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Validación procesada",
                    content = @Content(schema = @Schema(implementation = AccessValidationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Solicitud inválida",
                    content = @Content(schema = @Schema(implementation = com.accesscontrol.api.controller.dto.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno",
                    content = @Content(schema = @Schema(implementation = com.accesscontrol.api.controller.dto.ErrorResponse.class))
            )
    })
    public ResponseEntity<AccessValidationResponse> validate(@Valid @RequestBody AccessValidationRequest request) {
        AccessValidationResult result = validateAccessUseCase.validate(request.getUid(), request.getDeviceId());
        return ResponseEntity.ok(toResponse(result));
    }

    private AccessValidationResponse toResponse(AccessValidationResult result) {
        return AccessValidationResponse.builder()
                .authorized(result.isAuthorized())
                .reason(result.getReasonMessage())
                .residentName(result.getResidentName())
                .apartment(result.getApartment())
                .zoneName(result.getZoneName())
                .portfolioStatus(result.getPortfolioStatus())
                .build();
    }
}
