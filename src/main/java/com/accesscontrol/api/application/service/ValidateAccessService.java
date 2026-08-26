package com.accesscontrol.api.application.service;

import com.accesscontrol.api.application.port.in.ValidateAccessUseCase;
import com.accesscontrol.api.application.port.out.AccessLogCommandPort;
import com.accesscontrol.api.application.port.out.CredentialQueryPort;
import com.accesscontrol.api.application.port.out.DeviceQueryPort;
import com.accesscontrol.api.application.port.out.ZonePermissionQueryPort;
import com.accesscontrol.api.domain.enums.DenialReason;
import com.accesscontrol.api.domain.model.AccessAttempt;
import com.accesscontrol.api.domain.model.AccessValidationResult;
import com.accesscontrol.api.domain.model.CredentialContext;
import com.accesscontrol.api.domain.model.DeviceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValidateAccessService implements ValidateAccessUseCase {

    private final CredentialQueryPort credentialQueryPort;
    private final DeviceQueryPort deviceQueryPort;
    private final ZonePermissionQueryPort zonePermissionQueryPort;
    private final AccessLogCommandPort accessLogCommandPort;

    @Override
    @Transactional
    public AccessValidationResult validate(String uid, String deviceId) {
        long startedAt = System.currentTimeMillis();

        Optional<CredentialContext> credentialOpt = credentialQueryPort.findActiveByUid(uid);
        Optional<DeviceContext> deviceOpt = deviceQueryPort.findActiveByDeviceId(deviceId);

        if (credentialOpt.isEmpty()) {
            return denyAndLog(uid, deviceId, DenialReason.CREDENTIAL_NOT_FOUND, null, deviceOpt.orElse(null), startedAt);
        }

        CredentialContext credential = credentialOpt.get();

        if (!credential.isResidentActive()) {
            return denyAndLog(uid, deviceId, DenialReason.RESIDENT_INACTIVE, credential, deviceOpt.orElse(null), startedAt);
        }

        if (deviceOpt.isEmpty()) {
            return denyAndLog(uid, deviceId, DenialReason.DEVICE_NOT_FOUND, credential, null, startedAt);
        }

        DeviceContext device = deviceOpt.get();

        // El acceso a zona se decide por match: estado de cuenta (cartera) + zona.
        if (credential.getPortfolioStatusId() == null || credential.getPortfolioStatus() == null) {
            return denyAndLog(uid, deviceId, DenialReason.PORTFOLIO_NOT_PAID, credential, device, startedAt);
        }

        boolean zoneAllowed = zonePermissionQueryPort.isZoneAllowed(
                credential.getPortfolioStatusId(),
                device.getZoneId()
        );

        if (!zoneAllowed) {
            return denyAndLog(uid, deviceId, DenialReason.ZONE_NOT_ALLOWED, credential, device, startedAt);
        }

        AccessValidationResult result = AccessValidationResult.builder()
                .authorized(true)
                .reason(DenialReason.AUTHORIZED)
                .residentName(credential.getResidentName())
                .apartment(formatApartment(credential))
                .zoneName(device.getZoneName())
                .portfolioStatus(credential.getPortfolioStatus().name())
                .build();

        persistAttempt(uid, deviceId, true, DenialReason.AUTHORIZED, credential, device, startedAt);
        log.info(
                "Access authorized uid={} deviceId={} apartment={} zone={} portfolioStatus={}",
                uid,
                deviceId,
                result.getApartment(),
                device.getZoneName(),
                credential.getPortfolioStatus()
        );
        return result;
    }

    private AccessValidationResult denyAndLog(
            String uid,
            String deviceId,
            DenialReason reason,
            CredentialContext credential,
            DeviceContext device,
            long startedAt
    ) {
        persistAttempt(uid, deviceId, false, reason, credential, device, startedAt);

        AccessValidationResult.AccessValidationResultBuilder builder = AccessValidationResult.builder()
                .authorized(false)
                .reason(reason);

        if (credential != null) {
            builder.residentName(credential.getResidentName())
                    .apartment(formatApartment(credential))
                    .portfolioStatus(
                            credential.getPortfolioStatus() != null
                                    ? credential.getPortfolioStatus().name()
                                    : null
                    );
        }
        if (device != null) {
            builder.zoneName(device.getZoneName());
        }

        AccessValidationResult result = builder.build();
        log.info("Access denied uid={} deviceId={} reason={}", uid, deviceId, reason);
        return result;
    }

    private void persistAttempt(
            String uid,
            String deviceId,
            boolean authorized,
            DenialReason reason,
            CredentialContext credential,
            DeviceContext device,
            long startedAt
    ) {
        UUID conjuntoId = resolveConjuntoId(credential, device);

        AccessAttempt attempt = AccessAttempt.builder()
                .conjuntoId(conjuntoId)
                .uid(uid)
                .deviceSerial(deviceId)
                .authorized(authorized)
                .reason(reason)
                .credentialId(credential != null ? credential.getCredentialId() : null)
                .deviceId(device != null ? device.getDeviceId() : null)
                .responseTimeMs((int) (System.currentTimeMillis() - startedAt))
                .attemptedAt(Instant.now())
                .build();

        if (!attempt.canPersist()) {
            log.warn(
                    "Access attempt not persisted (schema requires conjunto/credencial/dispositivo). uid={} deviceId={} reason={}",
                    uid, deviceId, reason
            );
            return;
        }

        accessLogCommandPort.save(attempt);
    }

    private static UUID resolveConjuntoId(CredentialContext credential, DeviceContext device) {
        if (credential != null && credential.getConjuntoId() != null) {
            return credential.getConjuntoId();
        }
        if (device != null) {
            return device.getConjuntoId();
        }
        return null;
    }

    private static String formatApartment(CredentialContext credential) {
        String tower = credential.getApartmentTower();
        if (tower == null || tower.isBlank()) {
            return credential.getApartmentNumber();
        }
        return tower + "-" + credential.getApartmentNumber();
    }
}
