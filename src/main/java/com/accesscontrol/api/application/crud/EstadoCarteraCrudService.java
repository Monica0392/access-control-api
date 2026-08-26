package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.EstadoCarteraRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.EstadoCarteraResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.EstadoCarteraEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.EstadoCarteraJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstadoCarteraCrudService {

    private final EstadoCarteraJpaRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<EstadoCarteraResponse> list(Integer page, Integer size) {
        if (page == null && size == null) {
            List<EstadoCarteraResponse> all = repository.findAll().stream().map(this::toResponse).toList();
            return new PageResponse<>(all, all.size(), 1, 0, all.isEmpty() ? 0 : all.size());
        }
        Page<EstadoCarteraResponse> result = repository.findAll(PageSupport.of(page, size)).map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public EstadoCarteraResponse get(Short id) {
        return toResponse(find(id));
    }

    @Transactional
    public EstadoCarteraResponse create(EstadoCarteraRequest request) {
        EstadoCarteraEntity entity = new EstadoCarteraEntity();
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public EstadoCarteraResponse update(Short id, EstadoCarteraRequest request) {
        EstadoCarteraEntity entity = find(id);
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(Short id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Estado de cartera no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    private EstadoCarteraEntity find(Short id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Estado de cartera no encontrado: " + id));
    }

    private void apply(EstadoCarteraEntity entity, EstadoCarteraRequest request) {
        entity.setCodigo(request.codigo());
        entity.setDescripcion(request.descripcion());
    }

    private EstadoCarteraResponse toResponse(EstadoCarteraEntity e) {
        return new EstadoCarteraResponse(e.getId(), e.getCodigo(), e.getDescripcion());
    }
}
