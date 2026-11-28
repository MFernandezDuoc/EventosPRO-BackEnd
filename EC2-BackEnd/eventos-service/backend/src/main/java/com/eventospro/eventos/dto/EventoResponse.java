package com.eventospro.eventos.dto;

import java.time.LocalDate;
import java.util.List;

public record EventoResponse(
		String id,
		String cliente,
		String email,
		String salonCodigo,
		LocalDate fecha,
		String hora,
		int asistentes,
		List<String> servicios,
		long total,
		String estado) {
}
