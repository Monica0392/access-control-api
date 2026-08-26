package com.accesscontrol.api.controller.crud;

import com.accesscontrol.api.application.crud.ZonaCrudService;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ZonaRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.ZonaResponse;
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
@RequestMapping("/api/v1/zonas")
@RequiredArgsConstructor
@Tag(name = "Zonas")
public class ZonaController {

    private final ZonaCrudService service;

    @GetMapping
    public PageResponse<ZonaResponse> list(
            @RequestParam(required = false) UUID conjuntoId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String search
    ) {
        return service.list(conjuntoId, page, size, search);
    }

    @GetMapping("/{id}")
    public ZonaResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ZonaResponse create(@Valid @RequestBody ZonaRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ZonaResponse update(@PathVariable UUID id, @Valid @RequestBody ZonaRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
