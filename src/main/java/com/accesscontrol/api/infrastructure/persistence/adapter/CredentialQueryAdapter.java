package com.accesscontrol.api.infrastructure.persistence.adapter;

import com.accesscontrol.api.application.port.out.CredentialQueryPort;
import com.accesscontrol.api.domain.model.CredentialContext;
import com.accesscontrol.api.infrastructure.persistence.mapper.AccessPersistenceMapper;
import com.accesscontrol.api.infrastructure.persistence.repository.CredencialNfcJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CredentialQueryAdapter implements CredentialQueryPort {

    private final CredencialNfcJpaRepository credencialNfcJpaRepository;
    private final AccessPersistenceMapper mapper;

    @Override
    public Optional<CredentialContext> findActiveByUid(String uid) {
        return credencialNfcJpaRepository.findActiveByUid(uid).map(mapper::toCredentialContext);
    }
}
