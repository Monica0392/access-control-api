package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.AccesoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface AccesoJpaRepository extends JpaRepository<AccesoEntity, Long> {

    /**
     * Uses SpEL null-checks so PostgreSQL does not fail with
     * "could not determine data type of parameter" on optional filters.
     */
    @Query("""
            SELECT a FROM AccesoEntity a
            WHERE (:#{#conjuntoId == null} = true OR a.conjuntoId = :conjuntoId)
              AND (:#{#dispositivoId == null} = true OR a.dispositivoId = :dispositivoId)
              AND (:#{#credencialId == null} = true OR a.credencialId = :credencialId)
              AND (:#{#autorizado == null} = true OR a.autorizado = :autorizado)
              AND (:#{#desde == null} = true OR a.fecha >= :desde)
              AND (:#{#hasta == null} = true OR a.fecha <= :hasta)
            """)
    Page<AccesoEntity> search(
            @Param("conjuntoId") UUID conjuntoId,
            @Param("dispositivoId") UUID dispositivoId,
            @Param("credencialId") UUID credencialId,
            @Param("autorizado") Boolean autorizado,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            Pageable pageable
    );

    long countByAutorizadoTrueAndFechaGreaterThanEqual(LocalDateTime desde);

    long countByAutorizadoFalseAndFechaGreaterThanEqual(LocalDateTime desde);
}
