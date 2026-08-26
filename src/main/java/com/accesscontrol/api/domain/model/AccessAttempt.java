package com.accesscontrol.api.domain.model;

import com.accesscontrol.api.domain.enums.DenialReason;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class AccessAttempt {

    private final UUID conjuntoId;
    private final String uid;
    private final String deviceSerial;
    private final boolean authorized;
    private final DenialReason reason;
    private final UUID credentialId;
    private final UUID deviceId;
    private final Integer responseTimeMs;
    private final Instant attemptedAt;

    public String getReasonMessage() {
        return reason.getMessage();
    }

    public boolean canPersist() {
        return conjuntoId != null && credentialId != null && deviceId != null;
    }
}
