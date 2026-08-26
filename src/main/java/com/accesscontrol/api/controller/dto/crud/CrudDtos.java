package com.accesscontrol.api.controller.dto.crud;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public final class CrudDtos {

    private CrudDtos() {}

    public record ConjuntoResponse(
            String id, String nombre, String ciudad, String direccion, String nit,
            String telefono, String correo, String estado, String createdAt, String updatedAt) {}

    public record ConjuntoRequest(
            @NotBlank String nombre, String ciudad, String direccion, String nit,
            String telefono, String correo, String estado) {}

    public record TorreResponse(
            String id, String conjuntoId, String nombre, int pisos, String estado,
            String createdAt, String updatedAt) {}

    public record TorreRequest(
            @NotNull UUID conjuntoId, @NotBlank String nombre, Integer pisos, String estado) {}

    public record CarteraResponse(
            String id, String apartamentoId, double saldo, String estado, String ultimaActualizacion) {}

    public record ApartamentoResponse(
            String id, String conjuntoId, String torreId, String numero, int piso, double areaM2,
            String estado, CarteraResponse cartera, String createdAt, String updatedAt) {}

    public record ApartamentoRequest(
            @NotNull UUID conjuntoId, UUID torreId, @NotBlank String numero,
            Integer piso, Double areaM2, String estado, Double saldo, String estadoCartera) {}

    public record CarteraRequest(
            @NotNull UUID apartamentoId, @NotNull Short estadoCarteraId, BigDecimal saldo) {}

    public record ResidenteResponse(
            String id, String conjuntoId, String apartamentoId, String nombres, String apellidos,
            String documento, String correo, String telefono, String fotografia, String estado,
            String createdAt, String updatedAt) {}

    public record ResidenteRequest(
            @NotNull UUID conjuntoId, @NotNull UUID apartamentoId,
            @NotBlank String nombres, String apellidos, String documento,
            String correo, String telefono, String fotografia, String estado) {}

    public record CredencialResponse(
            String id, String conjuntoId, String residenteId, String codigo, String tipo,
            String estado, String fechaExpiracion, String createdAt, String updatedAt) {}

    public record CredencialRequest(
            UUID conjuntoId, @NotNull UUID residenteId, @NotBlank String codigo,
            String tipo, String estado, String fechaExpiracion) {}

    public record ZonaResponse(
            String id, String conjuntoId, String nombre, String descripcion,
            String horarioApertura, String horarioCierre, String estado,
            String createdAt, String updatedAt) {}

    public record ZonaRequest(
            @NotNull UUID conjuntoId, @NotBlank String nombre, String descripcion,
            String horarioApertura, String horarioCierre, String estado) {}

    public record DispositivoResponse(
            String id, String conjuntoId, String zonaId, String nombre, String ip, String serial,
            String estado, String ultimaConexion, String createdAt, String updatedAt) {}

    public record DispositivoRequest(
            @NotNull UUID conjuntoId, @NotNull UUID zonaId, String nombre,
            String ip, String serial, String estado) {}

    public record UsuarioResponse(
            String id, String nombres, String apellidos, String correo, String telefono,
            String rol, String conjuntoId, String estado, String createdAt, String updatedAt) {}

    public record UsuarioRequest(
            @NotBlank String nombres, String apellidos, @NotBlank @Email String correo,
            String telefono, @NotBlank String rol, UUID conjuntoId, String estado, String password) {}

    public record AccesoResponse(
            String id, String conjuntoId, String residenteId, String apartamentoId, String zonaId,
            String dispositivoId, String credencialId, String resultado, String motivoRechazo,
            Integer tiempoRespuestaMs, String fechaHora) {}

    public record AccesoRequest(
            @NotNull UUID conjuntoId, @NotNull UUID dispositivoId, @NotNull UUID credencialId,
            Boolean autorizado, String motivo, Integer tiempoRespuestaMs) {}

    public record EstadoCarteraResponse(Short id, String codigo, String descripcion) {}

    public record EstadoCarteraRequest(@NotBlank String codigo, @NotBlank String descripcion) {}

    public record PermisoZonaResponse(
            Long id,
            String zonaId,
            String zonaNombre,
            Short estadoCarteraId,
            String estadoCarteraCodigo,
            String estadoCarteraDescripcion,
            boolean permitido) {}

    public record PermisoZonaRequest(
            @NotNull UUID zonaId, @NotNull Short estadoCarteraId, @NotNull Boolean permitido) {}

    public record LoginRequest(@NotBlank String correo, @NotBlank String password) {}

    public record AuthUser(
            String id, String nombres, String apellidos, String correo, String rol,
            String conjuntoId, String conjuntoNombre) {}

    public record LoginResponse(String token, AuthUser user) {}

    public record DashboardStats(
            long conjuntos, long torres, long apartamentos, long residentes, long credenciales,
            long puertas, long accesosHoy, long intentosFallidos, long morosos) {}
}
