package com.eventospro.eventos.dto;

import java.time.LocalDate;
import java.util.List;

public record ReporteEventos(
		long ingresosTotales,
		long ocupacion,
		int totalEventos,
		int totalConflictos,
		List<Conflicto> conflictos,
		List<Rendimiento> rendimiento,
		List<ProximoEvento> proximosEventos) {

	public record Conflicto(
			String salonCodigo,
			String salonNombre,
			LocalDate fecha,
			int cantidad,
			List<String> eventos) {
	}

	public record Rendimiento(
			String salonCodigo,
			String salonNombre,
			int eventos,
			long ingresos,
			double porcentaje) {
	}

	public record ProximoEvento(
			String id,
			String cliente,
			String salonCodigo,
			LocalDate fecha,
			String hora,
			long total,
			String estado) {
	}

}
