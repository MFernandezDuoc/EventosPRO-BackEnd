package com.eventospro.reservas.config;

import com.eventospro.reservas.domain.Reserva;
import com.eventospro.reservas.repository.ReservaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ReservaRepository repositorio;

    public DataSeeder(ReservaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        Reserva r1 = new Reserva();
        r1.setId("RES-SEED-1");
        r1.setCliente("TechCorp Chile");
        r1.setEmail("contacto@techcorp.cl");
        r1.setSalonCodigo("SL001");
        r1.setFecha(LocalDate.of(2026, 12, 20));
        r1.setHora("18:00");
        r1.setAsistentes(200);
        r1.setEstado("CONFIRMADA");
        r1.setTotal(1200000L);
        Reserva r2 = new Reserva();
        r2.setId("RES-SEED-2");
        r2.setCliente("Maria Gonzalez");
        r2.setEmail("maria@mail.cl");
        r2.setSalonCodigo("SL004");
        r2.setFecha(LocalDate.of(2026, 12, 22));
        r2.setHora("19:30");
        r2.setAsistentes(150);
        r2.setEstado("PENDIENTE");
        r2.setTotal(750000L);
        repositorio.saveAll(List.of(r1, r2));
    }
}
