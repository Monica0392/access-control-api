package com.accesscontrol.api.application.crud;

import com.accesscontrol.api.application.crud.support.PageSupport;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.DashboardStats;
import com.accesscontrol.api.infrastructure.persistence.repository.AccesoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.ApartamentoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.CarteraJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.ConjuntoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.CredencialNfcJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.DispositivoJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.ResidenteJpaRepository;
import com.accesscontrol.api.infrastructure.persistence.repository.TorreJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ConjuntoJpaRepository conjuntoRepository;
    private final TorreJpaRepository torreRepository;
    private final ApartamentoJpaRepository apartamentoRepository;
    private final ResidenteJpaRepository residenteRepository;
    private final CredencialNfcJpaRepository credencialRepository;
    private final DispositivoJpaRepository dispositivoRepository;
    private final AccesoJpaRepository accesoRepository;
    private final CarteraJpaRepository carteraRepository;

    @Transactional(readOnly = true)
    public DashboardStats stats(UUID conjuntoId) {
        Pageable one = PageSupport.of(0, 1);
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        long conjuntos = conjuntoId == null
                ? conjuntoRepository.count()
                : (conjuntoRepository.existsById(conjuntoId) ? 1L : 0L);
        long torres = torreRepository.search(conjuntoId, null, one).getTotalElements();
        long apartamentos = apartamentoRepository.search(conjuntoId, null, one).getTotalElements();
        long residentes = residenteRepository.search(conjuntoId, null, one).getTotalElements();
        long credenciales = credencialRepository.search(conjuntoId, null, one).getTotalElements();
        long puertas = dispositivoRepository.search(conjuntoId, null, one).getTotalElements();
        long accesosHoy = accesoRepository.search(conjuntoId, null, null, true, startOfDay, null, one).getTotalElements();
        long intentosFallidos = accesoRepository.search(conjuntoId, null, null, false, startOfDay, null, one).getTotalElements();
        long morosos = carteraRepository.countMorosos(conjuntoId);

        return new DashboardStats(
                conjuntos, torres, apartamentos, residentes, credenciales,
                puertas, accesosHoy, intentosFallidos, morosos
        );
    }
}
