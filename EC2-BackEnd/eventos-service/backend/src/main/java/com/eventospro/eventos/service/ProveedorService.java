package com.eventospro.eventos.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventospro.eventos.dto.AsignacionProveedorResponse;
import com.eventospro.eventos.dto.EstadoProveedorRequest;
import com.eventospro.eventos.exception.ApiException;
import com.eventospro.eventos.model.EstadoProveedor;
import com.eventospro.eventos.model.Evento;
import com.eventospro.eventos.model.Servicio;
import com.eventospro.eventos.repository.EstadoProveedorRepository;
import com.eventospro.eventos.repository.EventoRepository;
import com.eventospro.eventos.repository.ServicioRepository;

@Service
public class ProveedorService {

	private static final String PENDIENTE = "pendiente";
	private static final List<String> ESTADOS_VALIDOS = List.of("confirmado", "rechazado");

	private final EventoRepository eventoRepository;
	private final ServicioRepository servicioRepository;
	private final EstadoProveedorRepository estadoProveedorRepository;

	public ProveedorService(EventoRepository eventoRepository,
			ServicioRepository servicioRepository,
			EstadoProveedorRepository estadoProveedorRepository) {
		this.eventoRepository = eventoRepository;
		this.servicioRepository = servicioRepository;
		this.estadoProveedorRepository = estadoProveedorRepository;
	}

	@Transactional(readOnly = true)
	public List<AsignacionProveedorResponse> listar() {
		Map<String, Servicio> servicios = servicioRepository.findAll().stream()
				.collect(Collectors.toMap(Servicio::getCodigo, Function.identity(), (a, b) -> a));
		Map<String, EstadoProveedor> estados = estadoProveedorRepository.findAll().stream()
				.collect(Collectors.toMap(EstadoProveedor::getIdAsignacion, Function.identity(), (a, b) -> a));

		List<AsignacionProveedorResponse> asignaciones = new ArrayList<>();
		for (Evento evento : eventoRepository.findAll()) {
			for (String codigo : evento.getServicios()) {
				Servicio servicio = servicios.get(codigo);
				String idAsignacion = idAsignacion(evento.getId(), codigo);
				asignaciones.add(aResponse(evento, servicio, idAsignacion,
						estados.get(idAsignacion) == null ? PENDIENTE : estados.get(idAsignacion).getEstado()));
			}
		}
		asignaciones.sort(Comparator.comparing(
				AsignacionProveedorResponse::idAsignacion, Comparator.nullsLast(String::compareTo)));
		return asignaciones;
	}

	@Transactional
	public AsignacionProveedorResponse cambiarEstado(String idAsignacion, EstadoProveedorRequest request) {
		if (request == null || request.estado() == null
				|| !ESTADOS_VALIDOS.contains(request.estado().trim().toLowerCase(Locale.ROOT))) {
			throw ApiException.badRequest("El estado debe ser confirmado o rechazado");
		}
		String estado = request.estado().trim().toLowerCase(Locale.ROOT);

		AsignacionProveedorResponse asignacion = listar().stream()
				.filter(item -> item.idAsignacion().equals(idAsignacion))
				.findFirst()
				.orElseThrow(() -> ApiException.notFound("Asignación de proveedor no encontrada"));

		EstadoProveedor entidad = estadoProveedorRepository.findById(idAsignacion)
				.orElseGet(EstadoProveedor::new);
		entidad.setIdAsignacion(idAsignacion);
		entidad.setEventoId(asignacion.eventoId());
		entidad.setServicioCodigo(asignacion.servicioCodigo());
		entidad.setEstado(estado);
		estadoProveedorRepository.save(entidad);

		return new AsignacionProveedorResponse(
				asignacion.idAsignacion(), asignacion.eventoId(), asignacion.cliente(),
				asignacion.servicioCodigo(), asignacion.servicioNombre(), asignacion.asistentes(),
				asignacion.fecha(), asignacion.detalle(), estado);
	}

	public static String idAsignacion(String eventoId, String servicioCodigo) {
		return eventoId + "-" + slug(servicioCodigo);
	}

	private static String slug(String servicioCodigo) {
		if (servicioCodigo == null) {
			return "";
		}
		return switch (servicioCodigo) {
			case "SE001" -> "catering";
			case "SE002" -> "audiovisual";
			case "SE003" -> "apoyo";
			case "SE004" -> "decoracion";
			default -> servicioCodigo.toLowerCase(Locale.ROOT);
		};
	}

	private static AsignacionProveedorResponse aResponse(Evento evento, Servicio servicio,
			String idAsignacion, String estado) {
		return new AsignacionProveedorResponse(
				idAsignacion,
				evento.getId(),
				evento.getCliente(),
				servicio == null ? null : servicio.getCodigo(),
				servicio == null ? null : servicio.getNombre(),
				evento.getAsistentes(),
				evento.getFecha(),
				servicio == null ? null : servicio.getDescripcion(),
				estado);
	}

}
