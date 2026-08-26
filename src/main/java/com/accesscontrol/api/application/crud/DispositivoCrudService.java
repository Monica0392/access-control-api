package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.DispositivoRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.DispositivoResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.DispositivoEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.ZonaEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.DispositivoJpaRepository;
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
public class DispositivoCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final DispositivoJpaRepository repository;
    private final ZonaJpaRepository zonaRepository;

    @Transactional(readOnly = true)
    public PageResponse<DispositivoResponse> list(UUID conjuntoId, Integer page, Integer size, String search) {
        Page<DispositivoResponse> result = repository.search(conjuntoId, PageSupport.like(search), PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public DispositivoResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public DispositivoResponse create(DispositivoRequest request) {
        DispositivoEntity entity = new DispositivoEntity();
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public DispositivoResponse update(UUID id, DispositivoRequest request) {
        DispositivoEntity entity = find(id);
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Dispositivo no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    private DispositivoEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dispositivo no encontrado: " + id));
    }

    private void apply(DispositivoEntity entity, DispositivoRequest request) {
        entity.setConjuntoId(request.conjuntoId());
        ZonaEntity zona = zonaRepository.findById(request.zonaId())
                .orElseThrow(() -> new ResourceNotFoundException("Zona no encontrada: " + request.zonaId()));
        entity.setZona(zona);
        entity.setNombre(request.nombre());
        entity.setIp(request.ip());
        entity.setSerial(request.serial());
        entity.setActivo(StatusMapper.fromEntityStatus(request.estado()));
        if (entity.getUltimaConexion() == null) {
            entity.setUltimaConexion(LocalDateTime.now());
        }
    }

    private DispositivoResponse toResponse(DispositivoEntity e) {
        String now = LocalDateTime.now().format(ISO);
        String ultima = e.getUltimaConexion() != null ? e.getUltimaConexion().format(ISO) : now;
        return new DispositivoResponse(
                e.getId().toString(),
                e.getConjuntoId().toString(),
                e.getZona() != null ? e.getZona().getId().toString() : "",
                nullToEmpty(e.getNombre()),
                nullToEmpty(e.getIp()),
                nullToEmpty(e.getSerial()),
                StatusMapper.toEntityStatus(e.getActivo()),
                ultima,
                now,
                now
        );
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
