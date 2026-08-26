package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.PermisoZonaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PermisoZonaJpaRepository extends JpaRepository<PermisoZonaEntity, Long> {

    boolean existsByEstadoCarteraIdAndZonaIdAndPermitidoTrue(Short estadoCarteraId, UUID zonaId);

    boolean existsByZonaIdAndEstadoCarteraId(UUID zonaId, Short estadoCarteraId);

    Optional<PermisoZonaEntity> findByZonaIdAndEstadoCarteraId(UUID zonaId, Short estadoCarteraId);

    @Query("""
            SELECT p FROM PermisoZonaEntity p
            WHERE (:#{#zonaId == null} = true OR p.zonaId = :zonaId)
              AND (:#{#estadoCarteraId == null} = true OR p.estadoCarteraId = :estadoCarteraId)
            """)
    Page<PermisoZonaEntity> search(
            @Param("zonaId") UUID zonaId,
            @Param("estadoCarteraId") Short estadoCarteraId,
            Pageable pageable
    );

    void deleteByZonaId(UUID zonaId);
}
