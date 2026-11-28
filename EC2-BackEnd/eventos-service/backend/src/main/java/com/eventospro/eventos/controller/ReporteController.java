package com.eventospro.eventos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eventospro.eventos.dto.ReporteEventos;
import com.eventospro.eventos.service.ReporteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/reportes/eventos")
@Tag(name = "Reportes de eventos", description = "Indicadores de eventos y reinicio de datos demo")
public class ReporteController {

	private final ReporteService reporteService;

	public ReporteController(ReporteService reporteService) {
		this.reporteService = reporteService;
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Obtener reporte de ingresos, ocupación, conflictos y rendimiento")
	public ResponseEntity<ReporteEventos> reporte() {
		return ResponseEntity.ok(reporteService.reporte());
	}

	@PostMapping("/reiniciar")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Reiniciar los eventos demo y los estados de proveedores")
	public ResponseEntity<Void> reiniciar() {
		reporteService.reiniciar();
		return ResponseEntity.noContent().build();
	}

}
