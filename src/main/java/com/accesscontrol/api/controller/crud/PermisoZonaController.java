package com.accesscontrol.api.controller.crud;

import com.accesscontrol.api.application.crud.PermisoZonaCrudService;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.PermisoZonaRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.PermisoZonaResponse;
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
@RequestMapping("/api/v1/permisos-zona")
@RequiredArgsConstructor
@Tag(name = "Permisos Zona")
public class PermisoZonaController {

    private final PermisoZonaCrudService service;

    @GetMapping
    public PageResponse<PermisoZonaResponse> list(
            @RequestParam(required = false) UUID zonaId,
            @RequestParam(required = false) Short estadoCarteraId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return service.list(zonaId, estadoCarteraId, page, size);
    }

    @GetMapping("/{id}")
    public PermisoZonaResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PermisoZonaResponse create(@Valid @RequestBody PermisoZonaRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public PermisoZonaResponse update(@PathVariable Long id, @Valid @RequestBody PermisoZonaRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
