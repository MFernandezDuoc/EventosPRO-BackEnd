package com.eventospro.eventos.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventospro.eventos.config.SeedData;
import com.eventospro.eventos.dto.ReporteEventos;
import com.eventospro.eventos.model.Evento;
import com.eventospro.eventos.model.Salon;
import com.eventospro.eventos.repository.EventoRepository;
import com.eventospro.eventos.repository.SalonRepository;

@Service
public class ReporteService {

	private static final String FINALIZADO = "Finalizado";

	private final EventoRepository eventoRepository;
	private final SalonRepository salonRepository;
	private final SeedData seedData;

	public ReporteService(EventoRepository eventoRepository,
			SalonRepository salonRepository,
			SeedData seedData) {
		this.eventoRepository = eventoRepository;
		this.salonRepository = salonRepository;
		this.seedData = seedData;
	}

	@Transactional(readOnly = true)
	public ReporteEventos reporte() {
		List<Evento> eventos = eventoRepository.findAll();
		List<Salon> salones = salonRepository.findAll();
		Map<String, Salon> salonesPorCodigo = salones.stream()
				.collect(Collectors.toMap(Salon::getCodigo, Function.identity(), (a, b) -> a));

		long ingresosTotales = eventos.stream().mapToLong(Evento::getTotal).sum();
		long salonesOcupados = eventos.stream()
				.map(Evento::getSalonCodigo)
				.filter(Objects::nonNull)
				.distinct()
				.count();
		long ocupacion = salones.isEmpty() ? 0
				: Math.round(100.0 * salonesOcupados / salones.size());

		Map<String, List<Evento>> activosPorSalonFecha = eventos.stream()
				.filter(evento -> !FINALIZADO.equals(evento.getEstado()))
				.filter(evento -> evento.getSalonCodigo() != null && evento.getFecha() != null)
				.collect(Collectors.groupingBy(
						evento -> evento.getSalonCodigo() + "|" + evento.getFecha(),
						LinkedHashMap::new, Collectors.toList()));

		List<ReporteEventos.Conflicto> conflictos = activosPorSalonFecha.entrySet().stream()
				.filter(entrada -> entrada.getValue().size() > 1)
				.map(entrada -> {
					String salonCodigo = entrada.getValue().get(0).getSalonCodigo();
					LocalDate fecha = entrada.getValue().get(0).getFecha();
					Salon salon = salonesPorCodigo.get(salonCodigo);
					List<String> ids = entrada.getValue().stream()
							.map(Evento::getId)
							.sorted()
							.toList();
					return new ReporteEventos.Conflicto(salonCodigo,
							salon == null ? null : salon.getNombre(), fecha, ids.size(), ids);
				})
				.sorted(Comparator.comparing(ReporteEventos.Conflicto::fecha,
							Comparator.nullsLast(LocalDate::compareTo))
						.thenComparing(ReporteEventos.Conflicto::salonCodigo,
							Comparator.nullsLast(String::compareTo)))
				.toList();

		Map<String, List<Evento>> eventosPorSalon = eventos.stream()
				.filter(evento -> evento.getSalonCodigo() != null)
				.collect(Collectors.groupingBy(Evento::getSalonCodigo));

		List<ReporteEventos.Rendimiento> rendimiento = eventosPorSalon.entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.map(entrada -> {
					String salonCodigo = entrada.getKey();
					Salon salon = salonesPorCodigo.get(salonCodigo);
					long ingresosSalon = totalSalon(entrada.getValue());
					double porcentaje = ingresosTotales == 0 ? 0
							: redondear(100.0 * ingresosSalon / ingresosTotales);
					return new ReporteEventos.Rendimiento(salonCodigo,
							salon == null ? null : salon.getNombre(),
							entrada.getValue().size(), ingresosSalon, porcentaje);
				})
				.toList();

		List<ReporteEventos.ProximoEvento> proximosEventos = eventos.stream()
				.sorted(Comparator.comparing(Evento::getFecha,
							Comparator.nullsLast(LocalDate::compareTo))
						.thenComparing(Evento::getId, Comparator.nullsLast(String::compareTo)))
				.map(evento -> new ReporteEventos.ProximoEvento(
						evento.getId(), evento.getCliente(), evento.getSalonCodigo(),
						evento.getFecha(), evento.getHora(), evento.getTotal(), evento.getEstado()))
				.toList();

		return new ReporteEventos(ingresosTotales, ocupacion, eventos.size(), conflictos.size(),
				conflictos, rendimiento, proximosEventos);
	}

	@Transactional
	public void reiniciar() {
		seedData.reiniciarEventos();
	}

	private static long totalSalon(List<Evento> eventos) {
		return eventos.stream().mapToLong(Evento::getTotal).sum();
	}

	private static double redondear(double valor) {
		return Math.round(valor * 100.0) / 100.0;
	}

}
