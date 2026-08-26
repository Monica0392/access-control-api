package com.accesscontrol.api.infrastructure.persistence.adapter;

import com.accesscontrol.api.application.port.out.DeviceQueryPort;
import com.accesscontrol.api.domain.model.DeviceContext;
import com.accesscontrol.api.infrastructure.persistence.mapper.AccessPersistenceMapper;
import com.accesscontrol.api.infrastructure.persistence.repository.DispositivoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeviceQueryAdapter implements DeviceQueryPort {

    private final DispositivoJpaRepository dispositivoJpaRepository;
    private final AccessPersistenceMapper mapper;

    @Override
    public Optional<DeviceContext> findActiveByDeviceId(String deviceId) {
        return dispositivoJpaRepository.findActiveBySerial(deviceId).map(mapper::toDeviceContext);
    }
}
