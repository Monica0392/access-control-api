package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.TorreRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.TorreResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.TorreEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.TorreJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TorreCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final TorreJpaRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<TorreResponse> list(UUID conjuntoId, Integer page, Integer size, String search) {
        Page<TorreResponse> result = repository.search(conjuntoId, PageSupport.like(search), PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public TorreResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public TorreResponse create(TorreRequest request) {
        TorreEntity entity = new TorreEntity();
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public TorreResponse update(UUID id, TorreRequest request) {
        TorreEntity entity = find(id);
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Torre no encontrada: " + id);
        }
        repository.deleteById(id);
    }

    private TorreEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Torre no encontrada: " + id));
    }

    private void apply(TorreEntity entity, TorreRequest request) {
        entity.setConjuntoId(request.conjuntoId());
        entity.setNombre(request.nombre());
        entity.setPisos(request.pisos() != null ? request.pisos() : 0);
        entity.setActivo(StatusMapper.fromEntityStatus(request.estado()));
    }

    private TorreResponse toResponse(TorreEntity e) {
        String now = LocalDateTime.now().format(ISO);
        return new TorreResponse(
                e.getId().toString(),
                e.getConjuntoId().toString(),
                e.getNombre(),
                e.getPisos() != null ? e.getPisos() : 0,
                StatusMapper.toEntityStatus(e.getActivo()),
                now,
                now
        );
    }
}
