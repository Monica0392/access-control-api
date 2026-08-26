package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ConjuntoRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ConjuntoResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.ConjuntoEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.ConjuntoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConjuntoCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final ConjuntoJpaRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<ConjuntoResponse> list(Integer page, Integer size, String search) {
        Page<ConjuntoResponse> result = repository.search(PageSupport.like(search), PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ConjuntoResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public ConjuntoResponse create(ConjuntoRequest request) {
        ConjuntoEntity entity = new ConjuntoEntity();
        apply(entity, request);
        entity.setCreatedAt(LocalDateTime.now());
        return toResponse(repository.save(entity));
    }

    @Transactional
    public ConjuntoResponse update(UUID id, ConjuntoRequest request) {
        ConjuntoEntity entity = find(id);
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Conjunto no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    private ConjuntoEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conjunto no encontrado: " + id));
    }

    private void apply(ConjuntoEntity entity, ConjuntoRequest request) {
        entity.setNombre(request.nombre());
        entity.setCiudad(request.ciudad());
        entity.setDireccion(request.direccion());
        entity.setNit(request.nit());
        entity.setTelefono(request.telefono());
        entity.setEmail(request.correo());
        entity.setActivo(StatusMapper.fromEntityStatus(request.estado()));
    }

    private ConjuntoResponse toResponse(ConjuntoEntity e) {
        String created = e.getCreatedAt() != null ? e.getCreatedAt().format(ISO) : LocalDateTime.now().format(ISO);
        return new ConjuntoResponse(
                e.getId().toString(),
                e.getNombre(),
                nullToEmpty(e.getCiudad()),
                nullToEmpty(e.getDireccion()),
                nullToEmpty(e.getNit()),
                nullToEmpty(e.getTelefono()),
                nullToEmpty(e.getEmail()),
                StatusMapper.toEntityStatus(e.getActivo()),
                created,
                created
        );
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
