package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.TorreEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface TorreJpaRepository extends JpaRepository<TorreEntity, UUID> {

    @Query("""
            SELECT t FROM TorreEntity t
            WHERE (:conjuntoId IS NULL OR t.conjuntoId = :conjuntoId)
              AND (:q IS NULL OR LOWER(t.nombre) LIKE :q)
            """)
    Page<TorreEntity> search(@Param("conjuntoId") UUID conjuntoId, @Param("q") String q, Pageable pageable);
}
