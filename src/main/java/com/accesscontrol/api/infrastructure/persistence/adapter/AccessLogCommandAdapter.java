package com.accesscontrol.api.infrastructure.persistence.adapter;

import com.accesscontrol.api.application.port.out.AccessLogCommandPort;
import com.accesscontrol.api.domain.model.AccessAttempt;
import com.accesscontrol.api.infrastructure.persistence.mapper.AccessPersistenceMapper;
import com.accesscontrol.api.infrastructure.persistence.repository.AccesoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccessLogCommandAdapter implements AccessLogCommandPort {

    private final AccesoJpaRepository accesoJpaRepository;
    private final AccessPersistenceMapper mapper;

    @Override
    public void save(AccessAttempt attempt) {
        accesoJpaRepository.save(mapper.toAccesoEntity(attempt));
    }
}
