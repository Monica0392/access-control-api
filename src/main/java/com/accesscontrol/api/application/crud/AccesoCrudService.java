package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.AccesoRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.AccesoResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.AccesoEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.CredencialNfcEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.DispositivoEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.AccesoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.CredencialNfcJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.DispositivoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccesoCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final AccesoJpaRepository repository;
    private final CredencialNfcJpaRepository credencialRepository;
    private final DispositivoJpaRepository dispositivoRepository;

    @Transactional(readOnly = true)
    public PageResponse<AccesoResponse> list(
            UUID conjuntoId,
            UUID dispositivoId,
            UUID credencialId,
            String resultado,
            String fechaDesde,
            String fechaHasta,
            Integer page,
            Integer size
    ) {
        Boolean autorizado = mapResultado(resultado);
        LocalDateTime desde = parseDateTime(fechaDesde);
        LocalDateTime hasta = parseDateTime(fechaHasta);

        Page<AccesoEntity> pageData = repository.search(
                conjuntoId, dispositivoId, credencialId, autorizado, desde, hasta, PageSupport.of(page, size));

        Map<UUID, CredencialNfcEntity> credenciales = loadCredenciales(pageData.getContent());
        Map<UUID, DispositivoEntity> dispositivos = loadDispositivos(pageData.getContent());

        Page<AccesoResponse> mapped = pageData.map(e -> toResponse(e, credenciales.get(e.getCredencialId()), dispositivos.get(e.getDispositivoId())));
        return PageResponse.from(mapped);
    }

    @Transactional(readOnly = true)
    public AccesoResponse get(Long id) {
        AccesoEntity entity = find(id);
        CredencialNfcEntity credencial = credencialRepository.findDetailedById(entity.getCredencialId()).orElse(null);
        DispositivoEntity dispositivo = dispositivoRepository.findById(entity.getDispositivoId()).orElse(null);
        return toResponse(entity, credencial, dispositivo);
    }

    @Transactional
    public AccesoResponse create(AccesoRequest request) {
        AccesoEntity entity = new AccesoEntity();
        apply(entity, request);
        entity.setFecha(LocalDateTime.now());
        AccesoEntity saved = repository.save(entity);
        return get(saved.getId());
    }

    @Transactional
    public AccesoResponse update(Long id, AccesoRequest request) {
        AccesoEntity entity = find(id);
        apply(entity, request);
        repository.save(entity);
        return get(id);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Acceso no encontrado: " + id);
        }
        repository.deleteById(id);
    }

    private AccesoEntity find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Acceso no encontrado: " + id));
    }

    private void apply(AccesoEntity entity, AccesoRequest request) {
        entity.setConjuntoId(request.conjuntoId());
        entity.setDispositivoId(request.dispositivoId());
        entity.setCredencialId(request.credencialId());
        entity.setAutorizado(request.autorizado() == null || Boolean.TRUE.equals(request.autorizado()));
        entity.setMotivo(request.motivo());
        entity.setTiempoRespuestaMs(request.tiempoRespuestaMs());
    }

    private AccesoResponse toResponse(AccesoEntity e, CredencialNfcEntity credencial, DispositivoEntity dispositivo) {
        String residenteId = "";
        String apartamentoId = "";
        if (credencial != null && credencial.getResidente() != null) {
            residenteId = credencial.getResidente().getId().toString();
            if (credencial.getResidente().getApartamento() != null) {
                apartamentoId = credencial.getResidente().getApartamento().getId().toString();
            }
        }
        String zonaId = "";
        if (dispositivo != null && dispositivo.getZona() != null) {
            zonaId = dispositivo.getZona().getId().toString();
        }
        String fechaHora = e.getFecha() != null ? e.getFecha().format(ISO) : LocalDateTime.now().format(ISO);
        String resultado = Boolean.TRUE.equals(e.getAutorizado()) ? "AUTORIZADO" : "RECHAZADO";
        return new AccesoResponse(
                e.getId().toString(),
                e.getConjuntoId().toString(),
                residenteId,
                apartamentoId,
                zonaId,
                e.getDispositivoId().toString(),
                e.getCredencialId().toString(),
                resultado,
                nullToEmpty(e.getMotivo()),
                e.getTiempoRespuestaMs(),
                fechaHora
        );
    }

    private Map<UUID, CredencialNfcEntity> loadCredenciales(List<AccesoEntity> accesos) {
        Set<UUID> ids = accesos.stream().map(AccesoEntity::getCredencialId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<UUID, CredencialNfcEntity> map = new HashMap<>();
        for (UUID id : ids) {
            credencialRepository.findDetailedById(id).ifPresent(c -> map.put(id, c));
        }
        return map;
    }

    private Map<UUID, DispositivoEntity> loadDispositivos(List<AccesoEntity> accesos) {
        Set<UUID> ids = accesos.stream().map(AccesoEntity::getDispositivoId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<UUID, DispositivoEntity> map = new HashMap<>();
        if (!ids.isEmpty()) {
            for (DispositivoEntity d : dispositivoRepository.findAllById(ids)) {
                map.put(d.getId(), d);
            }
        }
        return map;
    }

    private static Boolean mapResultado(String resultado) {
        if (resultado == null || resultado.isBlank()) {
            return null;
        }
        return switch (resultado.toUpperCase()) {
            case "AUTORIZADO" -> true;
            case "RECHAZADO" -> false;
            default -> null;
        };
    }

    private static LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value, ISO);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
