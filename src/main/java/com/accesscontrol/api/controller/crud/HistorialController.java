package com.accesscontrol.api.controller.crud;

import com.accesscontrol.api.application.crud.AccesoCrudService;
import com.accesscontrol.api.controller.dto.common.PageResponse;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.AccesoResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/historial")
@RequiredArgsConstructor
@Tag(name = "Historial")
public class HistorialController {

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
}
