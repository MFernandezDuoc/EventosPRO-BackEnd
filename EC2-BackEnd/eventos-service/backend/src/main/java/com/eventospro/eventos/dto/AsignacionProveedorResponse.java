package com.eventospro.eventos.dto;

import java.time.LocalDate;

public record AsignacionProveedorResponse(
		String idAsignacion,
		String eventoId,
		String cliente,
		String servicioCodigo,
		String servicioNombre,
		int asistentes,
		LocalDate fecha,
		String detalle,
		String estado) {
}
