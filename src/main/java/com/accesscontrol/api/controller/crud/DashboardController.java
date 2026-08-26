package com.accesscontrol.api.controller.crud;

import com.accesscontrol.api.application.crud.DashboardService;
import com.accesscontrol.api.controller.dto.crud.CrudDtos.DashboardStats;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard")
public class DashboardController {

    private final DashboardService service;

    @GetMapping("/stats")
    public DashboardStats stats(@RequestParam(required = false) UUID conjuntoId) {
        return service.stats(conjuntoId);
    }
}
