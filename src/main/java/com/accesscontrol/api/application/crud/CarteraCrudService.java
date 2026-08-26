package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.application.crud.support.StatusMapper;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.CarteraRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.CarteraResponse;
import com.accesscontrol.api.domain.exception.ResourceNotFoundException;
import com.accesscontrol.api.infrastructure.persistence.entity.ApartamentoEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.CarteraEntity;
import com.accesscontrol.api.infrastructure.persistence.entity.EstadoCarteraEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.ApartamentoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.CarteraJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.EstadoCarteraJpaRepository;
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
public class CarteraCrudService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final CarteraJpaRepository repository;
    private final ApartamentoJpaRepository apartamentoRepository;
    private final EstadoCarteraJpaRepository estadoCarteraRepository;

    @Transactional(readOnly = true)
    public PageResponse<CarteraResponse> list(UUID apartamentoId, Integer page, Integer size) {
        Page<CarteraResponse> result = repository.search(apartamentoId, PageSupport.of(page, size))
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public CarteraResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public CarteraResponse create(CarteraRequest request) {
        CarteraEntity entity = new CarteraEntity();
        apply(entity, request);
        entity.setFechaActualizacion(LocalDateTime.now());
        return toResponse(repository.save(entity));
    }

    @Transactional
    public CarteraResponse update(UUID id, CarteraRequest request) {
        CarteraEntity entity = find(id);
        apply(entity, request);
        entity.setFechaActualizacion(LocalDateTime.now());
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Cartera no encontrada: " + id);
        }
        repository.deleteById(id);
    }

    private CarteraEntity find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cartera no encontrada: " + id));
    }

    private void apply(CarteraEntity entity, CarteraRequest request) {
        ApartamentoEntity apartamento = apartamentoRepository.findById(request.apartamentoId())
                .orElseThrow(() -> new ResourceNotFoundException("Apartamento no encontrado: " + request.apartamentoId()));
        EstadoCarteraEntity estado = estadoCarteraRepository.findById(request.estadoCarteraId())
                .orElseThrow(() -> new ResourceNotFoundException("Estado de cartera no encontrado: " + request.estadoCarteraId()));
        entity.setApartamento(apartamento);
        entity.setEstadoCartera(estado);
        entity.setSaldo(request.saldo() != null ? request.saldo() : BigDecimal.ZERO);
    }

    private CarteraResponse toResponse(CarteraEntity e) {
        String updated = e.getFechaActualizacion() != null
                ? e.getFechaActualizacion().format(ISO)
                : LocalDateTime.now().format(ISO);
        String codigo = e.getEstadoCartera() != null ? e.getEstadoCartera().getCodigo() : null;
        return new CarteraResponse(
                e.getId().toString(),
                e.getApartamento() != null ? e.getApartamento().getId().toString() : "",
                e.getSaldo() != null ? e.getSaldo().doubleValue() : 0,
                StatusMapper.toCarteraStatus(codigo),
                updated
        );
    }
}
