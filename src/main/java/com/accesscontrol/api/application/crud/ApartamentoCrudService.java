package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ApartamentoRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ApartamentoResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.CarteraResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.ApartamentoEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.CarteraEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.EstadoCarteraEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.TorreEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.ApartamentoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.CarteraJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.EstadoCarteraJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.TorreJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApartamentoCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final ApartamentoJpaRepository repository;
    private final TorreJpaRepository torreRepository;
    private final CarteraJpaRepository carteraRepository;
    private final EstadoCarteraJpaRepository estadoCarteraRepository;

    @Transactional(readOnly = true)
    public PageResponse<ApartamentoResponse> list(UUID conjuntoId, Integer page, Integer size, String search) {
        Page<ApartamentoResponse> result = repository.search(conjuntoId, PageSupport.like(search), PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ApartamentoResponse get(UUID id) {
        return toResponse(findDetailed(id));
    }

    @Transactional
    public ApartamentoResponse create(ApartamentoRequest request) {
        ApartamentoEntity entity = new ApartamentoEntity();
        apply(entity, request);
        entity.setCreatedAt(LocalDateTime.now());
        entity = repository.save(entity);
        upsertCartera(entity, request);
        return toResponse(findDetailed(entity.getId()));
    }

    @Transactional
    public ApartamentoResponse update(UUID id, ApartamentoRequest request) {
        ApartamentoEntity entity = find(id);
        apply(entity, request);
        entity = repository.save(entity);
        upsertCartera(entity, request);
        return toResponse(findDetailed(entity.getId()));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Apartamento no encontrado: " + id);
        }
        carteraRepository.findByApartamentoId(id).ifPresent(carteraRepository::delete);
        repository.deleteById(id);
    }

    private ApartamentoEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartamento no encontrado: " + id));
    }

    private ApartamentoEntity findDetailed(UUID id) {
        return repository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartamento no encontrado: " + id));
    }

    private void apply(ApartamentoEntity entity, ApartamentoRequest request) {
        entity.setConjuntoId(request.conjuntoId());
        entity.setNumero(request.numero());
        entity.setPiso(request.piso() != null ? request.piso() : 0);
        entity.setAreaM2(
                request.areaM2() != null ? BigDecimal.valueOf(request.areaM2()) : BigDecimal.ZERO);
        entity.setActivo(StatusMapper.fromEntityStatus(request.estado()));
        if (request.torreId() != null) {
            TorreEntity torre = torreRepository.findById(request.torreId())
                    .orElseThrow(() -> new ResourceNotFoundException("Torre no encontrada: " + request.torreId()));
            entity.setTorre(torre);
        } else {
            entity.setTorre(null);
        }
    }

    private void upsertCartera(ApartamentoEntity apartamento, ApartamentoRequest request) {
        CarteraEntity cartera = carteraRepository.findByApartamentoId(apartamento.getId())
                .orElseGet(CarteraEntity::new);
        cartera.setApartamento(apartamento);

        short estadoId = StatusMapper.estadoCarteraIdFromFront(request.estadoCartera());
        EstadoCarteraEntity estado = estadoCarteraRepository.findById(estadoId)
                .orElseThrow(() -> new ResourceNotFoundException("Estado de cartera no encontrado: " + estadoId));
        cartera.setEstadoCartera(estado);

        BigDecimal saldo = request.saldo() != null
                ? BigDecimal.valueOf(request.saldo())
                : (cartera.getSaldo() != null ? cartera.getSaldo() : BigDecimal.ZERO);
        cartera.setSaldo(saldo);
        cartera.setFechaActualizacion(LocalDateTime.now());
        carteraRepository.save(cartera);
    }

    private ApartamentoResponse toResponse(ApartamentoEntity e) {
        String created = e.getCreatedAt() != null ? e.getCreatedAt().format(ISO) : LocalDateTime.now().format(ISO);
        String torreId = e.getTorre() != null ? e.getTorre().getId().toString() : "";
        return new ApartamentoResponse(
                e.getId().toString(),
                e.getConjuntoId().toString(),
                torreId,
                e.getNumero(),
                e.getPiso() != null ? e.getPiso() : 0,
                e.getAreaM2() != null ? e.getAreaM2().doubleValue() : 0,
                StatusMapper.toEntityStatus(e.getActivo()),
                toCarteraResponse(e.getCartera()),
                created,
                created
        );
    }

    private CarteraResponse toCarteraResponse(CarteraEntity c) {
        if (c == null) {
            return null;
        }
        String updated = c.getFechaActualizacion() != null
                ? c.getFechaActualizacion().format(ISO)
                : LocalDateTime.now().format(ISO);
        String codigo = c.getEstadoCartera() != null ? c.getEstadoCartera().getCodigo() : null;
        return new CarteraResponse(
                c.getId().toString(),
                c.getApartamento() != null ? c.getApartamento().getId().toString() : "",
                c.getSaldo() != null ? c.getSaldo().doubleValue() : 0,
                StatusMapper.toCarteraStatus(codigo),
                updated
        );
    }
}
