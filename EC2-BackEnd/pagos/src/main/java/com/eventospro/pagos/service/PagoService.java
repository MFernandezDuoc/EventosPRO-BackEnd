package com.eventospro.pagos.service;

import com.eventospro.pagos.domain.Pago;
import com.eventospro.pagos.repository.PagoRepository;
import com.eventospro.pagos.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PagoService {

    private final PagoRepository repositorio;

    public PagoService(PagoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Pago> listar() {
        return repositorio.findAll();
    }

    public Pago obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Pago no encontrado"));
    }

    public Pago crear(Pago body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("PAG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public Pago actualizar(String id, Pago body) {
        Pago actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }

    public Pago reembolsar(String id) {
        Pago pago = obtener(id);
        if ("REEMBOLSADO".equalsIgnoreCase(pago.getEstado())) {
            throw ApiException.conflict("El pago ya fue reembolsado");
        }
        pago.setEstado("REEMBOLSADO");
        return repositorio.save(pago);
    }

}
