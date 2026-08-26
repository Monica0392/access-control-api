package com.accesscontrol.api.controller.crud;

import com.accesscontrol.api.application.crud.EstadoCarteraCrudService;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.EstadoCarteraRequest;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.EstadoCarteraResponse;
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

@RestController
@RequestMapping("/api/v1/estados-cartera")
@RequiredArgsConstructor
@Tag(name = "Estados Cartera")
public class EstadoCarteraController {

    private final EstadoCarteraCrudService service;

    @GetMapping
    public PageResponse<EstadoCarteraResponse> list(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return service.list(page, size);
    }

    @GetMapping("/{id}")
    public EstadoCarteraResponse get(@PathVariable Short id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EstadoCarteraResponse create(@Valid @RequestBody EstadoCarteraRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public EstadoCarteraResponse update(@PathVariable Short id, @Valid @RequestBody EstadoCarteraRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Short id) {
        service.delete(id);
    }
}
