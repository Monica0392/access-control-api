package com.accesscontrol.api.controller.crud;

import com.accesscontrol.api.application.crud.CredencialCrudService;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.CredencialRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.CredencialResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/v1/credenciales")
@RequiredArgsConstructor
@Tag(name = "Credenciales")
public class CredencialController {

    private final CredencialCrudService service;

    @GetMapping
    public PageResponse<CredencialResponse> list(
            @RequestParam(required = false) UUID conjuntoId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String search
    ) {
        return service.list(conjuntoId, page, size, search);
    }

    @GetMapping("/{id}")
    public CredencialResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CredencialResponse create(@Valid @RequestBody CredencialRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CredencialResponse update(@PathVariable UUID id, @Valid @RequestBody CredencialRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/bloquear")
    public CredencialResponse bloquear(@PathVariable UUID id) {
        return service.bloquear(id);
    }

    @PatchMapping("/{id}/desbloquear")
    public CredencialResponse desbloquear(@PathVariable UUID id) {
        return service.desbloquear(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
