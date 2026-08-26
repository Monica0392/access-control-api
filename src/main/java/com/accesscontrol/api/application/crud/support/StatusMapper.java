package com.accesscontrol.api.application.crud.support;

public final class StatusMapper {

    private StatusMapper() {
    }

    public static String toEntityStatus(Boolean activo) {
        return Boolean.FALSE.equals(activo) ? "INACTIVO" : "ACTIVO";
    }

    public static String toCredencialStatus(Boolean activa) {
        return Boolean.FALSE.equals(activa) ? "BLOQUEADO" : "ACTIVO";
    }

    public static Boolean fromEntityStatus(String estado) {
        if (estado == null) {
            return true;
        }
        return switch (estado.toUpperCase()) {
            case "INACTIVO", "BLOQUEADO" -> false;
            default -> true;
        };
    }

    public static String toCarteraStatus(String codigo) {
        if (codigo == null) {
            return "MORA";
        }
        return switch (codigo.toUpperCase()) {
            case "PAGADO" -> "AL_DIA";
            case "SUSPENDIDO" -> "PREJURIDICO";
            default -> "MORA";
        };
    }

    public static short estadoCarteraIdFromFront(String estadoCartera) {
        if (estadoCartera == null) {
            return 2;
        }
        return switch (estadoCartera.toUpperCase()) {
            case "AL_DIA" -> 1;
            case "PREJURIDICO" -> 4;
            default -> 2;
        };
    }

    public static String[] splitName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return new String[]{"", ""};
        }
        String[] parts = fullName.trim().split("\\s+", 2);
        if (parts.length == 1) {
            return new String[]{parts[0], ""};
        }
        return parts;
    }

    public static String joinName(String nombres, String apellidos) {
        String n = nombres == null ? "" : nombres.trim();
        String a = apellidos == null ? "" : apellidos.trim();
        if (n.isEmpty()) {
            return a;
        }
        if (a.isEmpty()) {
            return n;
        }
        return n + " " + a;
    }
}
