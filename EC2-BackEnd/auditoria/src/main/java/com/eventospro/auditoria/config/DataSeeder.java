package com.eventospro.auditoria.config;

import com.eventospro.auditoria.domain.RegistroAuditoria;
import com.eventospro.auditoria.repository.RegistroAuditoriaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RegistroAuditoriaRepository repositorio;

    public DataSeeder(RegistroAuditoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        RegistroAuditoria r1 = new RegistroAuditoria();
        r1.setId("AUD-SEED-1");
        r1.setUsuario("admin@eventospro.cl");
        r1.setAccion("CREAR");
        r1.setRecurso("producto/SL004");
        r1.setDetalle("Producto creado");
        r1.setFecha(LocalDateTime.of(2026, 11, 2, 12, 0));
        r1.setIp("127.0.0.1");
        RegistroAuditoria r2 = new RegistroAuditoria();
        r2.setId("AUD-SEED-2");
        r2.setUsuario("admin@eventospro.cl");
        r2.setAccion("DEVOLUCION");
        r2.setRecurso("orden/BO-1003");
        r2.setDetalle("Devolucion registrada y stock repuesto");
        r2.setFecha(LocalDateTime.of(2026, 11, 3, 16, 40));
        r2.setIp("127.0.0.1");
        repositorio.saveAll(List.of(r1, r2));
    }
}
