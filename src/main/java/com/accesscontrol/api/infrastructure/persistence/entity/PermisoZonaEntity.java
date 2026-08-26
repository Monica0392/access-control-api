package com.accesscontrol.api.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "permiso_zona",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_permiso_zona_estado",
                columnNames = {"zona_id", "estado_cartera_id"}
        )
)
public class PermisoZonaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "zona_id", nullable = false)
    private UUID zonaId;

    @Column(name = "estado_cartera_id", nullable = false)
    private Short estadoCarteraId;

    @Column(nullable = false)
    private boolean permitido;
}
