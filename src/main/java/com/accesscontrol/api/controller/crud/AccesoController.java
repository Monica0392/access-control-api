package com.accesscontrol.api.controller.crud;

import com.accesscontrol.api.application.crud.AccesoCrudService;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.AccesoRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.AccesoResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accesos")
@RequiredArgsConstructor
@Tag(name = "Accesos")
public class AccesoController {

    private final AccesoCrudService service;

    @GetMapping
    public PageResponse<AccesoResponse> list(
            @RequestParam(required = false) UUID conjuntoId,
            @RequestParam(required = false) UUID dispositivoId,
            @RequestParam(required = false) UUID credencialId,
            @RequestParam(required = false) String resultado,
            @RequestParam(required = false) String fechaDesde,
            @RequestParam(required = false) String fechaHasta,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return service.list(conjuntoId, dispositivoId, credencialId, resultado, fechaDesde, fechaHasta, page, size);
    }

    @GetMapping("/{id}")
    public AccesoResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccesoResponse create(@Valid @RequestBody AccesoRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AccesoResponse update(@PathVariable Long id, @Valid @RequestBody AccesoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
