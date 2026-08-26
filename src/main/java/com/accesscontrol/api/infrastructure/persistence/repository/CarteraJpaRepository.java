package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.CarteraEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CarteraJpaRepository extends JpaRepository<CarteraEntity, UUID> {

    Optional<CarteraEntity> findByApartamentoId(UUID apartamentoId);

    @Query("""
            SELECT c FROM CarteraEntity c
            JOIN FETCH c.apartamento a
            JOIN FETCH c.estadoCartera e
            WHERE (:apartamentoId IS NULL OR a.id = :apartamentoId)
            """)
    Page<CarteraEntity> search(@Param("apartamentoId") UUID apartamentoId, Pageable pageable);

    @Query("""
            SELECT COUNT(c) FROM CarteraEntity c
            JOIN c.estadoCartera e
            JOIN c.apartamento a
            WHERE UPPER(e.codigo) <> 'PAGADO'
              AND (:conjuntoId IS NULL OR a.conjuntoId = :conjuntoId)
            """)
    long countMorosos(@Param("conjuntoId") UUID conjuntoId);
}
