package com.accesscontrol.api.infrastructure.persistence.mapper;

import com.accesscontrol.api.domain.enums.PortfolioStatus;
import com.accesscontrol.api.domain.model.AccessAttempt;
import com.accesscontrol.api.domain.model.CredentialContext;
import com.accesscontrol.api.domain.model.DeviceContext;
import com.accesscontrol.api.infrastructure.persistence.entity.AccesoEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.CarteraEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.CredencialNfcEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.DispositivoEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.EstadoCarteraEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
public class AccessPersistenceMapper {

    public CredentialContext toCredentialContext(CredencialNfcEntity entity) {
        var residente = entity.getResidente();
        var apartamento = residente.getApartamento();
        var torre = apartamento.getTorre();
        CarteraEntity cartera = apartamento.getCartera();
        EstadoCarteraEntity estadoCartera = cartera != null ? cartera.getEstadoCartera() : null;

        return CredentialContext.builder()
                .credentialId(entity.getId())
                .uid(entity.getUidNfc())
                .active(Boolean.TRUE.equals(entity.getActiva()))
                .conjuntoId(residente.getConjuntoId())
                .residentId(residente.getId())
                .residentName(residente.getNombre())
                .residentActive(residente.getActivo() == null || residente.getActivo())
                .apartmentId(apartamento.getId())
                .apartmentTower(torre != null ? torre.getNombre() : null)
                .apartmentNumber(apartamento.getNumero())
                .portfolioStatusId(estadoCartera != null ? estadoCartera.getId() : null)
                .portfolioStatus(estadoCartera != null ? PortfolioStatus.valueOf(estadoCartera.getCodigo()) : null)
                .build();
    }

    public DeviceContext toDeviceContext(DispositivoEntity entity) {
        var zona = entity.getZona();

        return DeviceContext.builder()
                .deviceId(entity.getId())
                .conjuntoId(entity.getConjuntoId())
                .externalDeviceId(entity.getSerial())
                .deviceName(entity.getNombre())
                .active(entity.getActivo() == null || entity.getActivo())
                .zoneId(zona.getId())
                .zoneName(zona.getNombre())
                .build();
    }

    public AccesoEntity toAccesoEntity(AccessAttempt attempt) {
        AccesoEntity entity = new AccesoEntity();
        entity.setConjuntoId(attempt.getConjuntoId());
        entity.setCredencialId(attempt.getCredentialId());
        entity.setDispositivoId(attempt.getDeviceId());
        entity.setAutorizado(attempt.isAuthorized());
        entity.setMotivo(truncate(attempt.getReasonMessage(), 200));
        entity.setFecha(
                attempt.getAttemptedAt() != null
                        ? LocalDateTime.ofInstant(attempt.getAttemptedAt(), ZoneOffset.UTC)
                        : LocalDateTime.now()
        );
        entity.setTiempoRespuestaMs(attempt.getResponseTimeMs());
        return entity;
    }

    private static String truncate(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
