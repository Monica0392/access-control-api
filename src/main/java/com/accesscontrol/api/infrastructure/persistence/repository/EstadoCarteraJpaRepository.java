package com.accesscontrol.api.infrastructure.persistence.repository;

import com.accesscontrol.api.infrastructure.persistence.entity.EstadoCarteraEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoCarteraJpaRepository extends JpaRepository<EstadoCarteraEntity, Short> {

    Optional<EstadoCarteraEntity> findByCodigoIgnoreCase(String codigo);
}
