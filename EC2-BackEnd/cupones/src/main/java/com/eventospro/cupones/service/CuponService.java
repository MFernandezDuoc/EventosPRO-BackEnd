package com.eventospro.cupones.service;

import com.eventospro.cupones.domain.Cupon;
import com.eventospro.cupones.repository.CuponRepository;
import com.eventospro.cupones.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CuponService {

    private final CuponRepository repositorio;

    public CuponService(CuponRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Cupon> listar() {
        return repositorio.findAll();
    }

    public Cupon obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Cupones no encontrado"));
    }

    public Cupon crear(Cupon body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("CUP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public Cupon actualizar(String id, Cupon body) {
        Cupon actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }
}