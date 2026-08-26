package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ResidenteRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ResidenteResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.ApartamentoEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.ResidenteEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.ApartamentoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.ResidenteJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ResidenteCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final ResidenteJpaRepository repository;
    private final ApartamentoJpaRepository apartamentoRepository;

    @Transactional(readOnly = true)
    public PageResponse<ResidenteResponse> list(UUID conjuntoId, Integer page, Integer size, String search) {
        Page<ResidenteResponse> result = repository.search(conjuntoId, PageSupport.like(search), PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ResidenteResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public ResidenteResponse create(ResidenteRequest request) {
        ResidenteEntity entity = new ResidenteEntity();
        apply(entity, request);
        entity.setCreatedAt(LocalDateTime.now());
        return toResponse(repository.save(entity));
    }

    @Transactional
    public ResidenteResponse update(UUID id, ResidenteRequest request) {
        ResidenteEntity entity = find(id);
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Residente no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    private ResidenteEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Residente no encontrado: " + id));
    }

    private void apply(ResidenteEntity entity, ResidenteRequest request) {
        entity.setConjuntoId(request.conjuntoId());
        ApartamentoEntity apartamento = apartamentoRepository.findById(request.apartamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Apartamento no encontrado: " + request.apartamentoId()));
        entity.setApartamento(apartamento);
        entity.setNombre(StatusMapper.joinName(request.nombres(), request.apellidos()));
        entity.setDocumento(request.documento());
        entity.setEmail(request.correo());
        entity.setTelefono(request.telefono());
        entity.setFotografia(request.fotografia());
        entity.setActivo(StatusMapper.fromEntityStatus(request.estado()));
    }

    private ResidenteResponse toResponse(ResidenteEntity e) {
        String created = e.getCreatedAt() != null ? e.getCreatedAt().format(ISO) : LocalDateTime.now().format(ISO);
        String[] names = StatusMapper.splitName(e.getNombre());
        return new ResidenteResponse(
                e.getId().toString(),
                e.getConjuntoId().toString(),
                e.getApartamento() != null ? e.getApartamento().getId().toString() : "",
                names[0],
                names[1],
                nullToEmpty(e.getDocumento()),
                nullToEmpty(e.getEmail()),
                nullToEmpty(e.getTelefono()),
                nullToEmpty(e.getFotografia()),
                StatusMapper.toEntityStatus(e.getActivo()),
                created,
                created
        );
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
