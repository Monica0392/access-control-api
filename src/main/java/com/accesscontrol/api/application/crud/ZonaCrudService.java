package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ZonaRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ZonaResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.ZonaEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.ZonaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ZonaCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final ZonaJpaRepository repository;
    private final PermisoZonaCrudService permisoZonaCrudService;

    @Transactional(readOnly = true)
    public PageResponse<ZonaResponse> list(UUID conjuntoId, Integer page, Integer size, String search) {
        Page<ZonaResponse> result = repository.search(conjuntoId, PageSupport.like(search), PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ZonaResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public ZonaResponse create(ZonaRequest request) {
        ZonaEntity entity = new ZonaEntity();
        apply(entity, request);
        entity = repository.save(entity);
        // Matriz zona × estado de cuenta (PAGADO permitido por defecto)
        permisoZonaCrudService.ensureDefaultMatrixForZona(entity.getId());
        return toResponse(entity);
    }

    @Transactional
    public ZonaResponse update(UUID id, ZonaRequest request) {
        ZonaEntity entity = find(id);
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Zona no encontrada: " + id);
        }
        permisoZonaCrudService.deleteByZonaId(id);
        repository.deleteById(id);
    }

    private ZonaEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona no encontrada: " + id));
    }

    private void apply(ZonaEntity entity, ZonaRequest request) {
        entity.setConjuntoId(request.conjuntoId());
        entity.setNombre(request.nombre());
        entity.setDescripcion(request.descripcion());
        entity.setHorarioApertura(request.horarioApertura());
        entity.setHorarioCierre(request.horarioCierre());
        entity.setActivo(StatusMapper.fromEntityStatus(request.estado()));
    }

    private ZonaResponse toResponse(ZonaEntity e) {
        String now = LocalDateTime.now().format(ISO);
        return new ZonaResponse(
                e.getId().toString(),
                e.getConjuntoId().toString(),
                e.getNombre(),
                nullToEmpty(e.getDescripcion()),
                nullToEmpty(e.getHorarioApertura()),
                nullToEmpty(e.getHorarioCierre()),
                StatusMapper.toEntityStatus(e.getActivo()),
                now,
                now
        );
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
