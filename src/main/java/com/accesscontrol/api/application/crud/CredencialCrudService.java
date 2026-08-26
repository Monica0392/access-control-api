package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.CredencialRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.CredencialResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.CredencialNfcEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.ResidenteEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.CredencialNfcJpaRepository;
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
public class CredencialCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final CredencialNfcJpaRepository repository;
    private final ResidenteJpaRepository residenteRepository;

    @Transactional(readOnly = true)
    public PageResponse<CredencialResponse> list(UUID conjuntoId, Integer page, Integer size, String search) {
        Page<CredencialResponse> result = repository.search(conjuntoId, PageSupport.like(search), PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public CredencialResponse get(UUID id) {
        return toResponse(findDetailed(id));
    }

    @Transactional
    public CredencialResponse create(CredencialRequest request) {
        CredencialNfcEntity entity = new CredencialNfcEntity();
        apply(entity, request);
        entity.setFechaAsignacion(LocalDateTime.now());
        return toResponse(repository.save(entity));
    }

    @Transactional
    public CredencialResponse update(UUID id, CredencialRequest request) {
        CredencialNfcEntity entity = findDetailed(id);
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public CredencialResponse bloquear(UUID id) {
        CredencialNfcEntity entity = findDetailed(id);
        entity.setActiva(false);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public CredencialResponse desbloquear(UUID id) {
        CredencialNfcEntity entity = findDetailed(id);
        entity.setActiva(true);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Credencial no encontrada: " + id);
        }
        repository.deleteById(id);
    }

    private CredencialNfcEntity findDetailed(UUID id) {
        return repository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Credencial no encontrada: " + id));
    }

    private void apply(CredencialNfcEntity entity, CredencialRequest request) {
        ResidenteEntity residente = residenteRepository.findById(request.residenteId())
                .orElseThrow(() -> new ResourceNotFoundException("Residente no encontrado: " + request.residenteId()));
        entity.setResidente(residente);
        entity.setUidNfc(request.codigo());
        entity.setTipo(request.tipo());
        entity.setActiva(StatusMapper.fromEntityStatus(request.estado()));
        entity.setFechaExpiracion(parseDateTime(request.fechaExpiracion()));
    }

    private CredencialResponse toResponse(CredencialNfcEntity e) {
        String created = e.getFechaAsignacion() != null
                ? e.getFechaAsignacion().format(ISO)
                : LocalDateTime.now().format(ISO);
        String expiracion = e.getFechaExpiracion() != null ? e.getFechaExpiracion().format(ISO) : "";
        String conjuntoId = e.getResidente() != null && e.getResidente().getConjuntoId() != null
                ? e.getResidente().getConjuntoId().toString()
                : "";
        String residenteId = e.getResidente() != null ? e.getResidente().getId().toString() : "";
        return new CredencialResponse(
                e.getId().toString(),
                conjuntoId,
                residenteId,
                nullToEmpty(e.getUidNfc()),
                nullToEmpty(e.getTipo()),
                StatusMapper.toCredencialStatus(e.getActiva()),
                expiracion,
                created,
                created
        );
    }

    private static LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.length() == 10) {
            normalized = normalized + "T23:59:59";
        }
        return LocalDateTime.parse(normalized, ISO);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
