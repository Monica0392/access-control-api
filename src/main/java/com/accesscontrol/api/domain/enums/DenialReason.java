package com.accesscontrol.api.domain.enums;

public enum DenialReason {
    CREDENTIAL_NOT_FOUND("Credencial NFC no encontrada o inactiva"),
    DEVICE_NOT_FOUND("Dispositivo no encontrado o inactivo"),
    RESIDENT_INACTIVE("Residente inactivo"),
    PORTFOLIO_NOT_PAID("No hay estado de cuenta asociado al apartamento"),
    ZONE_NOT_ALLOWED("Zona no permitida para el estado de cuenta"),
    AUTHORIZED("Acceso autorizado");

    private final String message;

    DenialReason(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
