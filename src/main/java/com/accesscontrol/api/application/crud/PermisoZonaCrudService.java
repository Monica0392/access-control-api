package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.PermisoZonaRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.PermisoZonaResponse;
import com.accesscontrol.api.domain.exception.DomainException;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.EstadoCarteraEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.PermisoZonaEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.ZonaEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.EstadoCarteraJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.PermisoZonaJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.ZonaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PermisoZonaCrudService {

    private final PermisoZonaJpaRepository repository;
    private final ZonaJpaRepository zonaRepository;
    private final EstadoCarteraJpaRepository estadoCarteraRepository;

    @Transactional(readOnly = true)
    public PageResponse<PermisoZonaResponse> list(UUID zonaId, Short estadoCarteraId, Integer page, Integer size) {
        Page<PermisoZonaResponse> result = repository.search(zonaId, estadoCarteraId, PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public PermisoZonaResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public PermisoZonaResponse create(PermisoZonaRequest request) {
        ensureZonaAndEstadoExist(request.zonaId(), request.estadoCarteraId());
        if (repository.existsByZonaIdAndEstadoCarteraId(request.zonaId(), request.estadoCarteraId())) {
            throw new DomainException("Ya existe un permiso para esa zona y estado de cuenta");
        }
        PermisoZonaEntity entity = new PermisoZonaEntity();
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public PermisoZonaResponse update(Long id, PermisoZonaRequest request) {
        PermisoZonaEntity entity = find(id);
        ensureZonaAndEstadoExist(request.zonaId(), request.estadoCarteraId());
        repository.findByZonaIdAndEstadoCarteraId(request.zonaId(), request.estadoCarteraId())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DomainException("Ya existe un permiso para esa zona y estado de cuenta");
                });
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void deleteByZonaId(UUID zonaId) {
        repository.deleteByZonaId(zonaId);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Permiso de zona no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    /**
     * Crea la matriz zona × estado de cuenta.
     * Por defecto solo PAGADO (id=1) queda permitido.
     */
    @Transactional
    public void ensureDefaultMatrixForZona(UUID zonaId) {
        List<EstadoCarteraEntity> estados = estadoCarteraRepository.findAll();
        for (EstadoCarteraEntity estado : estados) {
            if (repository.existsByZonaIdAndEstadoCarteraId(zonaId, estado.getId())) {
                continue;
            }
            PermisoZonaEntity permiso = new PermisoZonaEntity();
            permiso.setZonaId(zonaId);
            permiso.setEstadoCarteraId(estado.getId());
            permiso.setPermitido(estado.getId() != null && estado.getId() == 1);
            repository.save(permiso);
        }
    }

    private void ensureZonaAndEstadoExist(UUID zonaId, Short estadoCarteraId) {
        if (!zonaRepository.existsById(zonaId)) {
            throw new ResourceNotFoundException("Zona no encontrada: " + zonaId);
        }
        if (!estadoCarteraRepository.existsById(estadoCarteraId)) {
            throw new ResourceNotFoundException("Estado de cuenta no encontrado: " + estadoCarteraId);
        }
    }

    private PermisoZonaEntity find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permiso de zona no encontrado: " + id));
    }

    private void apply(PermisoZonaEntity entity, PermisoZonaRequest request) {
        entity.setZonaId(request.zonaId());
        entity.setEstadoCarteraId(request.estadoCarteraId());
        entity.setPermitido(Boolean.TRUE.equals(request.permitido()));
    }

    private PermisoZonaResponse toResponse(PermisoZonaEntity e) {
        ZonaEntity zona = zonaRepository.findById(e.getZonaId()).orElse(null);
        EstadoCarteraEntity estado = estadoCarteraRepository.findById(e.getEstadoCarteraId()).orElse(null);
        return new PermisoZonaResponse(
                e.getId(),
                e.getZonaId().toString(),
                zona != null ? zona.getNombre() : "",
                e.getEstadoCarteraId(),
                estado != null ? estado.getCodigo() : "",
                estado != null ? estado.getDescripcion() : "",
                e.isPermitido()
        );
    }
}
