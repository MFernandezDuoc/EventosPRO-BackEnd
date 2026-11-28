package com.eventospro.eventos.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventospro.eventos.dto.DisponibilidadRequest;
import com.eventospro.eventos.dto.EventoRequest;
import com.eventospro.eventos.dto.EventoResponse;
import com.eventospro.eventos.exception.ApiException;
import com.eventospro.eventos.model.EstadoProveedor;
import com.eventospro.eventos.model.Evento;
import com.eventospro.eventos.model.Salon;
import com.eventospro.eventos.model.Servicio;
import com.eventospro.eventos.repository.EstadoProveedorRepository;
import com.eventospro.eventos.repository.EventoRepository;
import com.eventospro.eventos.repository.SalonRepository;
import com.eventospro.eventos.repository.ServicioRepository;

@Service
public class EventoService {

	private static final String FINALIZADO = "Finalizado";
	private static final Pattern ID_PATTERN = Pattern.compile("^EV-(\\d+)$");
	private static final List<String> ESTADOS = List.of(
			"Consultado", "Reservado", "En planificación", "En ejecución", FINALIZADO);

	private final EventoRepository eventoRepository;
	private final SalonRepository salonRepository;
	private final ServicioRepository servicioRepository;
	private final EstadoProveedorRepository estadoProveedorRepository;

	public EventoService(EventoRepository eventoRepository,
			SalonRepository salonRepository,
			ServicioRepository servicioRepository,
			EstadoProveedorRepository estadoProveedorRepository) {
		this.eventoRepository = eventoRepository;
		this.salonRepository = salonRepository;
		this.servicioRepository = servicioRepository;
		this.estadoProveedorRepository = estadoProveedorRepository;
	}

	@Transactional(readOnly = true)
	public List<EventoResponse> listar() {
		return eventoRepository.findAll().stream()
				.sorted(Comparator.comparing(Evento::getId, Comparator.nullsLast(String::compareTo)))
				.map(this::aResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public EventoResponse obtener(String id) {
		return aResponse(buscar(id));
	}

	@Transactional
	public EventoResponse crear(EventoRequest request) {
		validar(request);
		Salon salon = salonRepository.findById(request.salonCodigo().trim())
				.orElseThrow(() -> ApiException.badRequest("Salón no encontrado"));
		List<Servicio> servicios = resolverServicios(request.servicios());
		validarAsistentes(request.asistentes(), salon);

		if (hayConflicto(request.salonCodigo().trim(), request.fecha(), null)) {
			throw ApiException.badRequest("El salón ya tiene un evento en esa fecha");
		}

		Evento evento = new Evento();
		evento.setId(generarId());
		aplicarRequest(evento, request);
		evento.getServicios().addAll(codigos(servicios));
		evento.setTotal(calcularTotal(salon, servicios, request.asistentes()));
		evento.setEstado("Consultado");
		return aResponse(eventoRepository.save(evento));
	}

	@Transactional
	public EventoResponse actualizar(String id, EventoRequest request) {
		Evento evento = buscar(id);
		validar(request);
		Salon salon = salonRepository.findById(request.salonCodigo().trim())
				.orElseThrow(() -> ApiException.badRequest("Salón no encontrado"));
		List<Servicio> servicios = resolverServicios(request.servicios());
		validarAsistentes(request.asistentes(), salon);

		if (hayConflicto(request.salonCodigo().trim(), request.fecha(), id)) {
			throw ApiException.badRequest("El salón ya tiene un evento en esa fecha");
		}

		aplicarRequest(evento, request);
		evento.getServicios().clear();
		evento.getServicios().addAll(codigos(servicios));
		evento.setTotal(calcularTotal(salon, servicios, request.asistentes()));
		return aResponse(eventoRepository.save(evento));
	}

	@Transactional
	public void eliminar(String id) {
		Evento evento = buscar(id);
		List<EstadoProveedor> estados = estadoProveedorRepository.findByEventoId(id);
		if (!estados.isEmpty()) {
			estadoProveedorRepository.deleteAll(estados);
		}
		eventoRepository.delete(evento);
	}

	@Transactional
	public EventoResponse siguienteEstado(String id) {
		Evento evento = buscar(id);
		int posicion = ESTADOS.indexOf(evento.getEstado());
		if (posicion < 0) {
			evento.setEstado("Consultado");
		} else if (posicion < ESTADOS.size() - 1) {
			evento.setEstado(ESTADOS.get(posicion + 1));
		}
		return aResponse(eventoRepository.save(evento));
	}

	@Transactional(readOnly = true)
	public Map<String, Boolean> disponibilidad(DisponibilidadRequest request) {
		if (request == null || esBlanco(request.salonCodigo()) || request.fecha() == null) {
			throw ApiException.badRequest("Salón y fecha son obligatorios");
		}
		if (!salonRepository.existsById(request.salonCodigo().trim())) {
			throw ApiException.badRequest("Salón no encontrado");
		}
		return Map.of("disponible",
				!hayConflicto(request.salonCodigo().trim(), request.fecha(), request.idExcluir()));
	}

	@Transactional(readOnly = true)
	public boolean hayConflicto(String salonCodigo, LocalDate fecha, String idExcluir) {
		if (salonCodigo == null || fecha == null) {
			return false;
		}
		return eventoRepository.findBySalonCodigoAndFecha(salonCodigo, fecha).stream()
				.anyMatch(evento -> !FINALIZADO.equals(evento.getEstado())
						&& (idExcluir == null || !idExcluir.equals(evento.getId())));
	}

	@Transactional(readOnly = true)
	public List<Salon> salones() {
		return salonRepository.findAll().stream()
				.sorted(Comparator.comparing(Salon::getCodigo, Comparator.nullsLast(String::compareTo)))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<Servicio> servicios() {
		return servicioRepository.findAll().stream()
				.sorted(Comparator.comparing(Servicio::getCodigo, Comparator.nullsLast(String::compareTo)))
				.toList();
	}

	@Transactional(readOnly = true)
	public Evento buscar(String id) {
		return eventoRepository.findById(id)
				.orElseThrow(() -> ApiException.notFound("Evento no encontrado"));
	}

	private void validar(EventoRequest request) {
		if (request == null) {
			throw ApiException.badRequest("Datos de evento inválidos");
		}
		if (esBlanco(request.cliente())) {
			throw ApiException.badRequest("El cliente es obligatorio");
		}
		if (esBlanco(request.email())) {
			throw ApiException.badRequest("El email es obligatorio");
		}
		if (esBlanco(request.salonCodigo())) {
			throw ApiException.badRequest("El salón es obligatorio");
		}
		if (request.fecha() == null) {
			throw ApiException.badRequest("La fecha es obligatoria");
		}
		if (request.asistentes() <= 0) {
			throw ApiException.badRequest("Los asistentes deben ser mayores a 0");
		}
	}

	private List<Servicio> resolverServicios(List<String> codigos) {
		List<String> normalizados = codigos == null ? List.of() : codigos.stream()
				.filter(Objects::nonNull)
				.map(String::trim)
				.filter(codigo -> !codigo.isEmpty())
				.distinct()
				.toList();
		List<Servicio> servicios = new ArrayList<>();
		for (String codigo : normalizados) {
			servicios.add(servicioRepository.findById(codigo)
					.orElseThrow(() -> ApiException.badRequest("Servicio no encontrado: " + codigo)));
		}
		return servicios;
	}

	private void validarAsistentes(int asistentes, Salon salon) {
		if (asistentes > salon.getCapacidad()) {
			throw ApiException.badRequest("Los asistentes superan la capacidad del salón");
		}
	}

	private long calcularTotal(Salon salon, List<Servicio> servicios, int asistentes) {
		long total = salon.getPrecio();
		for (Servicio servicio : servicios) {
			total += "porPersona".equalsIgnoreCase(servicio.getTipo())
					? servicio.getPrecio() * (long) asistentes
					: servicio.getPrecio();
		}
		return total;
	}

	private void aplicarRequest(Evento evento, EventoRequest request) {
		evento.setCliente(request.cliente().trim());
		evento.setEmail(request.email().trim());
		evento.setSalonCodigo(request.salonCodigo().trim());
		evento.setFecha(request.fecha());
		evento.setHora(request.hora() == null ? "" : request.hora().trim());
		evento.setAsistentes(request.asistentes());
	}

	private String generarId() {
		int maximo = eventoRepository.findAll().stream()
				.map(Evento::getId)
				.filter(Objects::nonNull)
				.map(ID_PATTERN::matcher)
				.filter(Matcher::matches)
				.mapToInt(matcher -> Integer.parseInt(matcher.group(1)))
				.max()
				.orElse(100);
		return "EV-" + (maximo + 1);
	}

	private EventoResponse aResponse(Evento evento) {
		List<String> servicios = evento.getServicios().stream()
				.sorted(Comparator.naturalOrder())
				.toList();
		return new EventoResponse(evento.getId(), evento.getCliente(), evento.getEmail(),
				evento.getSalonCodigo(), evento.getFecha(), evento.getHora(), evento.getAsistentes(),
				servicios, evento.getTotal(), evento.getEstado());
	}

	private static LinkedHashSet<String> codigos(List<Servicio> servicios) {
		return servicios.stream()
				.map(Servicio::getCodigo)
				.collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
	}

	private static boolean esBlanco(String valor) {
		return valor == null || valor.isBlank();
	}

}
