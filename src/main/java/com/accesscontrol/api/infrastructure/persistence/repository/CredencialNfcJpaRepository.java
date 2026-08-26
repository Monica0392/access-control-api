package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.CredencialNfcEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CredencialNfcJpaRepository extends JpaRepository<CredencialNfcEntity, UUID> {

    @Query("""
            SELECT c FROM CredencialNfcEntity c
            JOIN FETCH c.residente r
            JOIN FETCH r.apartamento a
            LEFT JOIN FETCH a.torre t
            LEFT JOIN FETCH a.cartera ca
            LEFT JOIN FETCH ca.estadoCartera e
            WHERE c.uidNfc = :uid AND COALESCE(c.activa, true) = true
            """)
    Optional<CredencialNfcEntity> findActiveByUid(@Param("uid") String uid);

    @Query(
            value = """
                    SELECT c FROM CredencialNfcEntity c
                    JOIN FETCH c.residente r
                    WHERE (:conjuntoId IS NULL OR r.conjuntoId = :conjuntoId)
                      AND (:q IS NULL OR LOWER(c.uidNfc) LIKE :q
                           OR LOWER(COALESCE(c.tipo, '')) LIKE :q
                           OR LOWER(r.nombre) LIKE :q)
                    """,
            countQuery = """
                    SELECT COUNT(c) FROM CredencialNfcEntity c
                    JOIN c.residente r
                    WHERE (:conjuntoId IS NULL OR r.conjuntoId = :conjuntoId)
                      AND (:q IS NULL OR LOWER(c.uidNfc) LIKE :q
                           OR LOWER(COALESCE(c.tipo, '')) LIKE :q
                           OR LOWER(r.nombre) LIKE :q)
                    """
    )
    Page<CredencialNfcEntity> search(@Param("conjuntoId") UUID conjuntoId, @Param("q") String q, Pageable pageable);

    @Query("""
            SELECT c FROM CredencialNfcEntity c
            JOIN FETCH c.residente r
            WHERE c.id = :id
            """)
    Optional<CredencialNfcEntity> findDetailedById(@Param("id") UUID id);
}
