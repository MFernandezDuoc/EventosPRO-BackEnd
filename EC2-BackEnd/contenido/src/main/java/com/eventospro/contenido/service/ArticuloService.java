package com.eventospro.contenido.service;

import com.eventospro.contenido.domain.Articulo;
import com.eventospro.contenido.repository.ArticuloRepository;
import com.eventospro.contenido.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ArticuloService {

    private final ArticuloRepository repositorio;

    public ArticuloService(ArticuloRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Articulo> listar() {
        return repositorio.findAll();
    }

    public Articulo obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Articulo no encontrado"));
    }

    public Articulo crear(Articulo body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("ART-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public Articulo actualizar(String id, Articulo body) {
        Articulo actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }

}
