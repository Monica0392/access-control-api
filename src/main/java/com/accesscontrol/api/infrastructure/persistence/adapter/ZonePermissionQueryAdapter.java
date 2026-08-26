package com.accesscontrol.api.infrastructure.persistence.adapter;

import com.accesscontrol.api.application.port.out.ZonePermissionQueryPort;
import com.accesscontrol.api.infrastructure.persistence.repository.PermisoZonaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ZonePermissionQueryAdapter implements ZonePermissionQueryPort {

    private final PermisoZonaJpaRepository permisoZonaJpaRepository;

    @Override
    public boolean isZoneAllowed(Short portfolioStatusId, UUID zoneId) {
        if (portfolioStatusId == null || zoneId == null) {
            return false;
        }
        return permisoZonaJpaRepository.existsByEstadoCarteraIdAndZonaIdAndPermitidoTrue(portfolioStatusId, zoneId);
    }
}
