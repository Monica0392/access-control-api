package com.accesscontrol.api.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "torre")
public class TorreEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conjunto_id", nullable = false)
    private UUID conjuntoId;

    @Column(nullable = false, length = 30)
    private String nombre;

    @Column(nullable = false)
    private Integer pisos = 0;

    @Column(nullable = false)
    private Boolean activo = true;
}
