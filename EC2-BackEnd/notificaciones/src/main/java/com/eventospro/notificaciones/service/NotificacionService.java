package com.eventospro.notificaciones.service;

import com.eventospro.notificaciones.domain.Notificacion;
import com.eventospro.notificaciones.repository.NotificacionRepository;
import com.eventospro.notificaciones.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.List;

@Service
@Transactional
public class NotificacionService {

    private final NotificacionRepository repositorio;

    public NotificacionService(NotificacionRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Notificacion> listar() {
        return repositorio.findAll();
    }

    public Notificacion obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Notificacion no encontrado"));
    }

    public Notificacion crear(Notificacion body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("NOT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public Notificacion actualizar(String id, Notificacion body) {
        Notificacion actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }

    public Notificacion marcarLeida(String id) {
        Notificacion notificacion = obtener(id);
        notificacion.setLeida(true);
        notificacion.setEstado("ENVIADA");
        return repositorio.save(notificacion);
    }

}
