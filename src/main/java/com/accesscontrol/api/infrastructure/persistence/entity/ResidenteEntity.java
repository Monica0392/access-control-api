package com.accesscontrol.api.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "residente")
public class ResidenteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conjunto_id", nullable = false)
    private UUID conjuntoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "apartamento_id", nullable = false)
    private ApartamentoEntity apartamento;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 30)
    private String documento;

    @Column(length = 30)
    private String telefono;

    @Column(length = 150)
    private String email;

    @Column
    private Boolean activo = true;

    @Column(length = 500)
    private String fotografia;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
