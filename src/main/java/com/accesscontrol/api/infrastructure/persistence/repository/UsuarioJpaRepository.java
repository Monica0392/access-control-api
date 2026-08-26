package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, UUID> {

    Optional<UsuarioEntity> findByCorreoIgnoreCase(String correo);

    @Query("""
            SELECT u FROM UsuarioEntity u
            WHERE (:q IS NULL OR LOWER(COALESCE(u.nombre, '')) LIKE :q
                   OR LOWER(COALESCE(u.correo, '')) LIKE :q
                   OR LOWER(COALESCE(u.rol, '')) LIKE :q)
            """)
    Page<UsuarioEntity> search(@Param("q") String q, Pageable pageable);
}
