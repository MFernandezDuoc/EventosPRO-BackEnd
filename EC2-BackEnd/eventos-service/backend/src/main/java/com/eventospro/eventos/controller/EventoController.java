package com.eventospro.eventos.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eventospro.eventos.dto.DisponibilidadRequest;
import com.eventospro.eventos.dto.EventoRequest;
import com.eventospro.eventos.dto.EventoResponse;
import com.eventospro.eventos.model.Salon;
import com.eventospro.eventos.model.Servicio;
import com.eventospro.eventos.service.EventoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/eventos")
@Tag(name = "Eventos", description = "Gestión de eventos, salones y servicios")
public class EventoController {

	private final EventoService eventoService;

	public EventoController(EventoService eventoService) {
		this.eventoService = eventoService;
	}

	@GetMapping
	@Operation(summary = "Listar todos los eventos")
	public ResponseEntity<List<EventoResponse>> listar() {
		return ResponseEntity.ok(eventoService.listar());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obtener un evento por id")
	public ResponseEntity<EventoResponse> obtener(@PathVariable String id) {
		return ResponseEntity.ok(eventoService.obtener(id));
	}

	@PostMapping
	@Operation(summary = "Crear un evento (total y estado calculados por el backend)")
	public ResponseEntity<EventoResponse> crear(@RequestBody EventoRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.crear(request));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Actualizar un evento")
	public ResponseEntity<EventoResponse> actualizar(@PathVariable String id,
			@RequestBody EventoRequest request) {
		return ResponseEntity.ok(eventoService.actualizar(id, request));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Eliminar un evento")
	public ResponseEntity<Void> eliminar(@PathVariable String id) {
		eventoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/siguiente-estado")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Avanzar el estado del evento a la siguiente etapa")
	public ResponseEntity<EventoResponse> siguienteEstado(@PathVariable String id) {
		return ResponseEntity.ok(eventoService.siguienteEstado(id));
	}

	@PostMapping("/disponibilidad")
	@Operation(summary = "Consultar disponibilidad de un salón en una fecha")
	public ResponseEntity<Map<String, Boolean>> disponibilidad(@RequestBody DisponibilidadRequest request) {
		return ResponseEntity.ok(eventoService.disponibilidad(request));
	}

	@GetMapping("/salones")
	@Operation(summary = "Listar salones disponibles")
	public ResponseEntity<List<Salon>> salones() {
		return ResponseEntity.ok(eventoService.salones());
	}

	@GetMapping("/servicios")
	@Operation(summary = "Listar servicios adicionales")
	public ResponseEntity<List<Servicio>> servicios() {
		return ResponseEntity.ok(eventoService.servicios());
	}

}
