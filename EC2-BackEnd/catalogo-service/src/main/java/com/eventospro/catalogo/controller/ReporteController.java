package com.eventospro.catalogo.controller;

import com.eventospro.catalogo.dto.ReporteTienda;
import com.eventospro.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Reportes de la tienda")
public class ReporteController {

    private final CatalogoService catalogoService;

    public ReporteController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/tienda")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener el reporte de la tienda (ADMIN)")
    public ReporteTienda tienda() {
        return catalogoService.reporteTienda();
    }
}
