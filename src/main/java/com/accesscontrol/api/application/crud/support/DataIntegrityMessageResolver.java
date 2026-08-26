package com.accesscontrol.api.application.crud.support;

import org.springframework.dao.DataIntegrityViolationException;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Traduce violaciones de integridad PostgreSQL a mensajes entendibles para el usuario.
 */
public final class DataIntegrityMessageResolver {

    private static final Pattern DETAIL_KEY_PATTERN =
            Pattern.compile("Key \\(([^)]+)\\)=\\(([^)]*)\\)", Pattern.CASE_INSENSITIVE);

    private DataIntegrityMessageResolver() {
    }

    public static String resolve(DataIntegrityViolationException ex) {
        String message = extractMessage(ex);
        String constraint = extractConstraint(message);
        String detail = extractDetail(message);

        if (constraint != null) {
            String byConstraint = mapConstraint(constraint, detail);
            if (byConstraint != null) {
                return byConstraint;
            }
        }

        if (message.contains("duplicate key") || message.contains("already exists")) {
            return "Ya existe un registro con los mismos datos únicos";
        }
        if (message.contains("foreign key") || message.contains("violates foreign key constraint")) {
            if (message.contains("is not present") || message.contains("is still referenced")) {
                return mapForeignKey(message, detail);
            }
            return "No se puede completar la operación porque hay referencias inválidas";
        }
        if (message.contains("not-null constraint")) {
            return "Faltan campos obligatorios para guardar el registro";
        }

        return "Conflicto de integridad de datos";
    }

    private static String mapConstraint(String constraint, String detail) {
        return switch (constraint.toLowerCase(Locale.ROOT)) {
            case "dispositivo_serial_key" -> "Ya existe un dispositivo con el serial "
                    + valueFromDetail(detail, "serial", "indicado");
            case "credencial_nfc_uid_nfc_key", "idx_uid" -> "Ya existe una credencial NFC con el UID "
                    + valueFromDetail(detail, "uid_nfc", "indicado");
            case "usuario_correo_key" -> "Ya existe un usuario con el correo "
                    + valueFromDetail(detail, "correo", "indicado");
            case "uk_apartamento" -> "Ya existe un apartamento con la misma torre y número en este conjunto";
            case "uk_permiso_zona_estado" -> "Ya existe un permiso para esa zona y estado de cartera";
            case "estado_cartera_codigo_key" -> "Ya existe un estado de cartera con ese código";
            case "cartera_apartamento_id_key" -> "Este apartamento ya tiene una cartera asociada";
            default -> null;
        };
    }

    private static String mapForeignKey(String message, String detail) {
        String lower = message.toLowerCase(Locale.ROOT);
        if (lower.contains("dispositivo_zona_id_fkey")) {
            return "La zona seleccionada no existe";
        }
        if (lower.contains("dispositivo_conjunto_id_fkey")) {
            return "El conjunto seleccionado no existe";
        }
        if (lower.contains("residente_apartamento_id_fkey")) {
            return "El apartamento seleccionado no existe";
        }
        if (lower.contains("credencial_nfc_residente_id_fkey")) {
            return "El residente seleccionado no existe";
        }
        if (lower.contains("acceso_dispositivo_id_fkey")
                || lower.contains("acceso_credencial_id_fkey")
                || lower.contains("acceso_conjunto_id_fkey")) {
            return "No se puede eliminar el registro porque tiene accesos asociados";
        }
        if (lower.contains("is still referenced")) {
            return "No se puede eliminar el registro porque está siendo utilizado";
        }
        if (lower.contains("is not present")) {
            return "Uno de los datos relacionados no existe";
        }
        return "No se puede completar la operación porque hay referencias inválidas";
    }

    private static String valueFromDetail(String detail, String column, String fallback) {
        if (detail == null || detail.isBlank()) {
            return fallback;
        }
        Matcher matcher = DETAIL_KEY_PATTERN.matcher(detail);
        if (matcher.find()) {
            String columns = matcher.group(1);
            String values = matcher.group(2);
            if (columns != null && values != null) {
                String[] columnParts = columns.split(",\\s*");
                String[] valueParts = values.split(",\\s*");
                for (int i = 0; i < columnParts.length && i < valueParts.length; i++) {
                    if (columnParts[i].equalsIgnoreCase(column)) {
                        String value = valueParts[i].trim();
                        return value.isEmpty() ? fallback : value;
                    }
                }
                if (valueParts.length == 1 && !valueParts[0].isBlank()) {
                    return valueParts[0].trim();
                }
            }
        }
        return fallback;
    }

    private static String extractMessage(DataIntegrityViolationException ex) {
        Throwable root = ex.getMostSpecificCause();
        if (root != null && root.getMessage() != null) {
            return root.getMessage();
        }
        return ex.getMessage() != null ? ex.getMessage() : "";
    }

    private static String extractConstraint(String message) {
        int idx = message.indexOf("constraint \"");
        if (idx >= 0) {
            int start = idx + "constraint \"".length();
            int end = message.indexOf('"', start);
            if (end > start) {
                return message.substring(start, end);
            }
        }
        return null;
    }

    private static String extractDetail(String message) {
        int idx = message.toLowerCase(Locale.ROOT).indexOf("detail:");
        if (idx >= 0) {
            return message.substring(idx + "detail:".length()).trim();
        }
        return null;
    }
}
