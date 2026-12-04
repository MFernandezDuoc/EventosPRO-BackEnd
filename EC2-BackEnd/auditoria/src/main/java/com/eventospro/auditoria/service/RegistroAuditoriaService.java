package com.eventospro.auditoria.service;

import com.eventospro.auditoria.domain.RegistroAuditoria;
import com.eventospro.auditoria.repository.RegistroAuditoriaRepository;
import com.eventospro.auditoria.web.ApiException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RegistroAuditoriaService {

    private final RegistroAuditoriaRepository repositorio;

    public RegistroAuditoriaService(RegistroAuditoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<RegistroAuditoria> listar() {
        return repositorio.findAll();
    }

    public RegistroAuditoria obtener(String id) {
        return repositorio.findById(id)
                .orElseThrow(() -> ApiException.notFound("Registro de auditoria no encontrado"));
    }

    public RegistroAuditoria crear(RegistroAuditoria body) {
        if (body == null) {
            throw ApiException.badRequest("Datos invalidos");
        }
        if (body.getId() == null || body.getId().isBlank()) {
            body.setId("AUD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return repositorio.save(body);
    }

    public RegistroAuditoria actualizar(String id, RegistroAuditoria body) {
        RegistroAuditoria actual = obtener(id);
        String idOriginal = actual.getId();
        BeanUtils.copyProperties(body, actual, "id");
        actual.setId(idOriginal);
        return repositorio.save(actual);
    }

    public void eliminar(String id) {
        repositorio.delete(obtener(id));
    }

    public long limpiar() {
        long total = repositorio.count();
        repositorio.deleteAll();
        return total;
    }

}
