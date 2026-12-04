package com.eventospro.proveedores.service;

import com.eventospro.proveedores.domain.Proveedor;
import com.eventospro.proveedores.repository.ProveedorRepository;
import com.eventospro.proveedores.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProveedorService {

    private final ProveedorRepository repositorio;

    public ProveedorService(ProveedorRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Proveedor> listar() {
        return repositorio.findAll();
    }

    public Proveedor obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Proveedor no encontrado"));
    }

    public Proveedor crear(Proveedor body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("PRO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public Proveedor actualizar(String id, Proveedor body) {
        Proveedor actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }

    public Proveedor cambiarEstado(String id, String estado) {
        if (estado == null || (!"ACTIVO".equalsIgnoreCase(estado) && !"INACTIVO".equalsIgnoreCase(estado))) {
            throw ApiException.badRequest("Estado invalido: use ACTIVO o INACTIVO");
        }
        Proveedor proveedor = obtener(id);
        proveedor.setEstado(estado.toUpperCase());
        return repositorio.save(proveedor);
    }

}
