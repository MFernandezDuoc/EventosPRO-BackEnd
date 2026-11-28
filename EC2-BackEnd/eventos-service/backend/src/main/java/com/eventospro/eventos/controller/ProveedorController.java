package com.eventospro.eventos.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eventospro.eventos.dto.AsignacionProveedorResponse;
import com.eventospro.eventos.dto.EstadoProveedorRequest;
import com.eventospro.eventos.service.ProveedorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/proveedores")
@Tag(name = "Proveedores", description = "Asignaciones de proveedores derivadas de los servicios de los eventos")
public class ProveedorController {

	private final ProveedorService proveedorService;

	public ProveedorController(ProveedorService proveedorService) {
		this.proveedorService = proveedorService;
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'PROVEEDOR')")
	@Operation(summary = "Listar asignaciones de proveedores")
	public ResponseEntity<List<AsignacionProveedorResponse>> listar() {
		return ResponseEntity.ok(proveedorService.listar());
	}

	@PutMapping("/{idAsignacion}/estado")
	@PreAuthorize("hasAnyRole('ADMIN', 'PROVEEDOR')")
	@Operation(summary = "Confirmar o rechazar una asignación de proveedor")
	public ResponseEntity<AsignacionProveedorResponse> cambiarEstado(
			@PathVariable String idAsignacion,
			@RequestBody EstadoProveedorRequest request) {
		return ResponseEntity.ok(proveedorService.cambiarEstado(idAsignacion, request));
	}

}
