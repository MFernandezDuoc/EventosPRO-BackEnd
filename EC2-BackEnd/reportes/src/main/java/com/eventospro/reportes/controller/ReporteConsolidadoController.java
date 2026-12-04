package com.eventospro.reportes.controller;

import com.eventospro.reportes.service.ReporteConsolidadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/reportes/consolidado")
@Tag(name = "Reportes consolidados", description = "Indicadores de tienda y eventos en una sola respuesta")
public class ReporteConsolidadoController {

    private final ReporteConsolidadoService servicio;

    public ReporteConsolidadoController(ReporteConsolidadoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reporte consolidado de tienda y eventos (ADMIN)")
    public Map<String, Object> consolidado(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return servicio.consolidado(authorization);
    }

    @GetMapping("/salud")
    @Operation(summary = "Estado del servicio de reportes")
    public Map<String, Object> salud() {
        return Map.of("servicio", "reportes", "estado", "OK");
    }
}
