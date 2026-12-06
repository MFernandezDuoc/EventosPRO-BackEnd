package com.eventospro.resenas.service;

import com.eventospro.resenas.domain.Resena;
import com.eventospro.resenas.repository.ResenaRepository;
import com.eventospro.resenas.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ResenaService {

    private final ResenaRepository repositorio;

    public ResenaService(ResenaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Resena> listar() {
        return repositorio.findAll();
    }

    public Resena obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Resenas no encontrado"));
    }

    public Resena crear(Resena body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public Resena actualizar(String id, Resena body) {
        Resena actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }
}