package com.eventospro.reservas.service;

import com.eventospro.reservas.domain.Reserva;
import com.eventospro.reservas.repository.ReservaRepository;
import com.eventospro.reservas.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import java.util.Map;

@Service
@Transactional
public class ReservaService {

    private final ReservaRepository repositorio;

    public ReservaService(ReservaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Reserva> listar() {
        return repositorio.findAll();
    }

    public Reserva obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Reserva no encontrado"));
    }

    public Reserva crear(Reserva body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public Reserva actualizar(String id, Reserva body) {
        Reserva actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }

    public Map<String, Object> disponibilidad(String salonCodigo, LocalDate fecha) {
        boolean ocupado = !repositorio
                .findBySalonCodigoAndFechaAndEstadoNot(salonCodigo, fecha, "ANULADA")
                .isEmpty();
        return Map.of(
                "salonCodigo", salonCodigo,
                "fecha", fecha.toString(),
                "disponible", !ocupado);
    }

}
