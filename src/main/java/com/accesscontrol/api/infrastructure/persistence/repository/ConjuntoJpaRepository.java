package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.ConjuntoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ConjuntoJpaRepository extends JpaRepository<ConjuntoEntity, UUID> {

    @Query("""
            SELECT c FROM ConjuntoEntity c
            WHERE (:q IS NULL OR LOWER(c.nombre) LIKE :q OR LOWER(COALESCE(c.ciudad, '')) LIKE :q
               OR LOWER(COALESCE(c.nit, '')) LIKE :q OR LOWER(COALESCE(c.email, '')) LIKE :q)
            """)
    Page<ConjuntoEntity> search(@Param("q") String q, Pageable pageable);
}
