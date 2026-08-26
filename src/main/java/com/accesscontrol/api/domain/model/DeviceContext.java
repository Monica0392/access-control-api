package com.accesscontrol.api.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class DeviceContext {

    private final UUID deviceId;
    private final UUID conjuntoId;
    private final String externalDeviceId;
    private final String deviceName;
    private final boolean active;
    private final UUID zoneId;
    private final String zoneName;
}
