package com.accesscontrol.api.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "acceso")
public class AccesoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conjunto_id", nullable = false)
    private UUID conjuntoId;

    @Column(name = "dispositivo_id", nullable = false)
    private UUID dispositivoId;

    @Column(name = "credencial_id", nullable = false)
    private UUID credencialId;

    @Column
    private Boolean autorizado;

    @Column(length = 200)
    private String motivo;

    @Column
    private LocalDateTime fecha;

    @Column(name = "tiempo_respuesta_ms")
    private Integer tiempoRespuestaMs;
}
