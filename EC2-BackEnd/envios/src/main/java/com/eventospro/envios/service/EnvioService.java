package com.eventospro.envios.service;

import com.eventospro.envios.domain.Envio;
import com.eventospro.envios.repository.EnvioRepository;
import com.eventospro.envios.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EnvioService {

    private final EnvioRepository repositorio;

    public EnvioService(EnvioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Envio> listar() {
        return repositorio.findAll();
    }

    public Envio obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Envios no encontrado"));
    }

    public Envio crear(Envio body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("ENV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public Envio actualizar(String id, Envio body) {
        Envio actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }
}