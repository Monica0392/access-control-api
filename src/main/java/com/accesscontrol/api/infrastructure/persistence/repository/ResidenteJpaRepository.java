package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.ResidenteEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ResidenteJpaRepository extends JpaRepository<ResidenteEntity, UUID> {

    @Query("""
            SELECT r FROM ResidenteEntity r
            WHERE (:conjuntoId IS NULL OR r.conjuntoId = :conjuntoId)
              AND (:q IS NULL OR LOWER(r.nombre) LIKE :q
                   OR LOWER(COALESCE(r.documento, '')) LIKE :q
                   OR LOWER(COALESCE(r.email, '')) LIKE :q)
            """)
    Page<ResidenteEntity> search(@Param("conjuntoId") UUID conjuntoId, @Param("q") String q, Pageable pageable);
}
