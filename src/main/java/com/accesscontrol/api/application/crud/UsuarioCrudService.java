package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.UsuarioRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.UsuarioResponse;
import com.accesscontrol.api.domain.exception.DomainException;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.UsuarioEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.UsuarioJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final UsuarioJpaRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<UsuarioResponse> list(Integer page, Integer size, String search) {
        Page<UsuarioResponse> result = repository.search(PageSupport.like(search), PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public UsuarioResponse create(UsuarioRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new DomainException("La contraseña es obligatoria al crear un usuario");
        }
        UsuarioEntity entity = new UsuarioEntity();
        apply(entity, request, true);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public UsuarioResponse update(UUID id, UsuarioRequest request) {
        UsuarioEntity entity = find(id);
        apply(entity, request, false);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    private UsuarioEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }

    private void apply(UsuarioEntity entity, UsuarioRequest request, boolean creating) {
        entity.setNombre(StatusMapper.joinName(request.nombres(), request.apellidos()));
        entity.setCorreo(request.correo());
        entity.setTelefono(request.telefono());
        entity.setRol(request.rol());
        entity.setConjuntoId(request.conjuntoId());
        entity.setActivo(StatusMapper.fromEntityStatus(request.estado()));
        if (creating) {
            entity.setPassword(request.password());
        } else if (request.password() != null && !request.password().isBlank()) {
            entity.setPassword(request.password());
        }
    }

    private UsuarioResponse toResponse(UsuarioEntity e) {
        String now = LocalDateTime.now().format(ISO);
        String[] names = StatusMapper.splitName(e.getNombre());
        return new UsuarioResponse(
                e.getId().toString(),
                names[0],
                names[1],
                nullToEmpty(e.getCorreo()),
                nullToEmpty(e.getTelefono()),
                nullToEmpty(e.getRol()),
                e.getConjuntoId() != null ? e.getConjuntoId().toString() : "",
                StatusMapper.toEntityStatus(e.getActivo()),
                now,
                now
        );
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
