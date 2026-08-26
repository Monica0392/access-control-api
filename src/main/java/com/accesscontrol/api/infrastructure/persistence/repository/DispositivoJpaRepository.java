package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.DispositivoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DispositivoJpaRepository extends JpaRepository<DispositivoEntity, UUID> {

    @Query("""
            SELECT d FROM DispositivoEntity d
            JOIN FETCH d.zona z
            WHERE d.serial = :serial AND COALESCE(d.activo, true) = true
            """)
    Optional<DispositivoEntity> findActiveBySerial(@Param("serial") String serial);

    @Query(
            value = """
                    SELECT d FROM DispositivoEntity d
                    JOIN FETCH d.zona z
                    WHERE (:conjuntoId IS NULL OR d.conjuntoId = :conjuntoId)
                      AND (:q IS NULL OR LOWER(COALESCE(d.nombre, '')) LIKE :q
                           OR LOWER(COALESCE(d.serial, '')) LIKE :q
                           OR LOWER(COALESCE(d.ip, '')) LIKE :q)
                    """,
            countQuery = """
                    SELECT COUNT(d) FROM DispositivoEntity d
                    WHERE (:conjuntoId IS NULL OR d.conjuntoId = :conjuntoId)
                      AND (:q IS NULL OR LOWER(COALESCE(d.nombre, '')) LIKE :q
                           OR LOWER(COALESCE(d.serial, '')) LIKE :q
                           OR LOWER(COALESCE(d.ip, '')) LIKE :q)
                    """
    )
    Page<DispositivoEntity> search(@Param("conjuntoId") UUID conjuntoId, @Param("q") String q, Pageable pageable);
}
