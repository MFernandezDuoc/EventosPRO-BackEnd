package com.eventospro.pagos.config;

import com.eventospro.pagos.domain.Pago;
import com.eventospro.pagos.repository.PagoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final PagoRepository repositorio;

    public DataSeeder(PagoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        Pago r1 = new Pago();
        r1.setId("PAG-SEED-1");
        r1.setOrdenId("BO-1001");
        r1.setCliente("TechCorp Chile");
        r1.setMonto(4950000L);
        r1.setMetodo("TARJETA");
        r1.setEstado("APROBADO");
        r1.setReferencia("TX-9001");
        r1.setFecha(LocalDate.of(2026, 10, 20));
        Pago r2 = new Pago();
        r2.setId("PAG-SEED-2");
        r2.setOrdenId("BO-1002");
        r2.setCliente("Maria Gonzalez");
        r2.setMonto(950000L);
        r2.setMetodo("TRANSFERENCIA");
        r2.setEstado("PENDIENTE");
        r2.setReferencia("TX-9002");
        r2.setFecha(LocalDate.of(2026, 10, 21));
        repositorio.saveAll(List.of(r1, r2));
    }
}
