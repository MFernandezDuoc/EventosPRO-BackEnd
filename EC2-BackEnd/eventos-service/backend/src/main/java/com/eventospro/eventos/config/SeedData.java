package com.eventospro.eventos.config;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;

import org.springframework.stereotype.Component;

import com.eventospro.eventos.model.Evento;
import com.eventospro.eventos.model.Salon;
import com.eventospro.eventos.model.Servicio;
import com.eventospro.eventos.repository.EstadoProveedorRepository;
import com.eventospro.eventos.repository.EventoRepository;
import com.eventospro.eventos.repository.SalonRepository;
import com.eventospro.eventos.repository.ServicioRepository;

@Component
public class SeedData {

	private final SalonRepository salonRepository;
	private final ServicioRepository servicioRepository;
	private final EventoRepository eventoRepository;
	private final EstadoProveedorRepository estadoProveedorRepository;

	public SeedData(SalonRepository salonRepository,
			ServicioRepository servicioRepository,
			EventoRepository eventoRepository,
			EstadoProveedorRepository estadoProveedorRepository) {
		this.salonRepository = salonRepository;
		this.servicioRepository = servicioRepository;
		this.eventoRepository = eventoRepository;
		this.estadoProveedorRepository = estadoProveedorRepository;
	}

	public void seedSalones() {
		if (salonRepository.count() > 0) {
			return;
		}
		salonRepository.saveAll(List.of(
				new Salon("SL001", "Salón Principal", 500, 1200000L,
						"Ideal para congresos, ferias y grandes eventos corporativos.",
						"Proyector, Sonido, Pantalla LED"),
				new Salon("SL002", "Salón Ejecutivo", 50, 350000L,
						"Diseñado para reuniones directivas y presentaciones privadas.",
						"Proyector, Sonido, Videoconferencia"),
				new Salon("SL003", "Salón de Seminarios", 120, 500000L,
						"Perfecto para capacitaciones, talleres y charlas académicas.",
						"Proyector, Sonido, Pizarra"),
				new Salon("SL004", "Salón de Bodas", 200, 750000L,
						"Especialmente acondicionado para galas, matrimonios y banquetes.",
						"Sonido, Iluminación"),
				new Salon("SL005", "Salón de Exposiciones", 300, 850000L,
						"Amplio espacio multipropósito para muestras artísticas y comercialización.",
						"Proyector, Sonido, Pantallas")));
	}

	public void seedServicios() {
		if (servicioRepository.count() > 0) {
			return;
		}
		servicioRepository.saveAll(List.of(
				new Servicio("SE001", "Catering", "porPersona", 15000L,
						"Catering profesional con menús personalizados para todo tipo de eventos."),
				new Servicio("SE002", "Equipo Audiovisual Extra", "fijo", 100000L,
						"Equipamiento audiovisual adicional para proyecciones y presentaciones."),
				new Servicio("SE003", "Personal de Apoyo", "fijo", 50000L,
						"Personal de apoyo para la logística y atención del evento."),
				new Servicio("SE004", "Decoración", "fijo", 200000L,
						"Decoración temática y ambientación para el evento.")));
	}

	public void seedEventos() {
		if (eventoRepository.count() > 0) {
			return;
		}
		eventoRepository.saveAll(List.of(
				evento("EV-101", "TechCorp Chile", "contacto@techcorp.cl", "SL001",
						LocalDate.of(2026, 10, 15), "19:00", 250, List.of("SE001"), 4950000L, "En planificación"),
				evento("EV-102", "María González", "maria.gonzalez@mail.cl", "SL004",
						LocalDate.of(2026, 10, 20), "20:00", 150, List.of("SE004"), 950000L, "Reservado"),
				evento("EV-103", "Banco Global", "eventos@bancoglobal.cl", "SL002",
						LocalDate.of(2026, 9, 11), "09:00", 40, List.of("SE002"), 450000L, "En ejecución"),
				evento("EV-104", "Fundación Educar", "contacto@fundacioneducar.cl", "SL003",
						LocalDate.of(2026, 9, 1), "10:00", 100, List.of(), 500000L, "Finalizado")));
	}

	public void reiniciarEventos() {
		estadoProveedorRepository.deleteAll();
		eventoRepository.deleteAll();
		seedEventos();
	}

	private static Evento evento(String id, String cliente, String email, String salonCodigo,
			LocalDate fecha, String hora, int asistentes, List<String> servicios,
			long total, String estado) {
		return new Evento(id, cliente, email, salonCodigo, fecha, hora, asistentes,
				new LinkedHashSet<>(servicios), total, estado);
	}

}
