package com.eventospro.inventario.service;

import com.eventospro.inventario.domain.InventarioItem;
import com.eventospro.inventario.repository.InventarioItemRepository;
import com.eventospro.inventario.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class InventarioItemService {

    private final InventarioItemRepository repositorio;

    public InventarioItemService(InventarioItemRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<InventarioItem> listar() {
        return repositorio.findAll();
    }

    public InventarioItem obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Inventario no encontrado"));
    }

    public InventarioItem crear(InventarioItem body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public InventarioItem actualizar(String id, InventarioItem body) {
        InventarioItem actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }
}