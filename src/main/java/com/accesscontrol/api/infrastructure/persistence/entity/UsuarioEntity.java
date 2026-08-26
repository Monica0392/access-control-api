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
@Table(name = "usuario")
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conjunto_id")
    private UUID conjuntoId;

    @Column(length = 150)
    private String nombre;

    @Column(length = 150, unique = true)
    private String correo;

    @Column(length = 255)
    private String password;

    @Column(length = 30)
    private String rol;

    @Column(length = 30)
    private String telefono;

    @Column
    private Boolean activo = true;
}
