package com.eventospro.eventos.dto;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EventoRequest(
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
