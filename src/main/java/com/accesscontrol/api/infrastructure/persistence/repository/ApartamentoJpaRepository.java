package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.ApartamentoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ApartamentoJpaRepository extends JpaRepository<ApartamentoEntity, UUID> {

    @Query("""
            SELECT a FROM ApartamentoEntity a
            LEFT JOIN FETCH a.torre
            LEFT JOIN FETCH a.cartera c
            LEFT JOIN FETCH c.estadoCartera
            WHERE a.id = :id
            """)
    Optional<ApartamentoEntity> findDetailedById(@Param("id") UUID id);

    @Query(
            value = """
                    SELECT a FROM ApartamentoEntity a
                    LEFT JOIN FETCH a.torre
                    LEFT JOIN FETCH a.cartera c
                    LEFT JOIN FETCH c.estadoCartera
                    WHERE (:conjuntoId IS NULL OR a.conjuntoId = :conjuntoId)
                      AND (:q IS NULL OR LOWER(a.numero) LIKE :q
                           OR LOWER(COALESCE(a.torre.nombre, '')) LIKE :q)
                    """,
            countQuery = """
                    SELECT COUNT(a) FROM ApartamentoEntity a
                    LEFT JOIN a.torre t
                    WHERE (:conjuntoId IS NULL OR a.conjuntoId = :conjuntoId)
                      AND (:q IS NULL OR LOWER(a.numero) LIKE :q
                           OR LOWER(COALESCE(t.nombre, '')) LIKE :q)
                    """
    )
    Page<ApartamentoEntity> search(@Param("conjuntoId") UUID conjuntoId, @Param("q") String q, Pageable pageable);
}
