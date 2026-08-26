package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.ZonaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ZonaJpaRepository extends JpaRepository<ZonaEntity, UUID> {

    @Query("""
            SELECT z FROM ZonaEntity z
            WHERE (:conjuntoId IS NULL OR z.conjuntoId = :conjuntoId)
              AND (:q IS NULL OR LOWER(z.nombre) LIKE :q OR LOWER(COALESCE(z.descripcion, '')) LIKE :q)
            """)
    Page<ZonaEntity> search(@Param("conjuntoId") UUID conjuntoId, @Param("q") String q, Pageable pageable);
}
