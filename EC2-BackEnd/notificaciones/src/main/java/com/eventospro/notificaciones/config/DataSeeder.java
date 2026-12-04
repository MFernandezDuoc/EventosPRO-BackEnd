package com.eventospro.notificaciones.config;

import com.eventospro.notificaciones.domain.Notificacion;
import com.eventospro.notificaciones.repository.NotificacionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final NotificacionRepository repositorio;

    public DataSeeder(NotificacionRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        Notificacion r1 = new Notificacion();
        r1.setId("NOT-SEED-1");
        r1.setDestinatario("cliente@demo.cl");
        r1.setCanal("EMAIL");
        r1.setAsunto("Orden confirmada");
        r1.setMensaje("Tu orden BO-1001 fue confirmada.");
        r1.setEstado("ENVIADA");
        r1.setLeida(true);
        r1.setFecha(LocalDateTime.of(2026, 10, 20, 10, 15));
        Notificacion r2 = new Notificacion();
        r2.setId("NOT-SEED-2");
        r2.setDestinatario("admin@eventospro.cl");
        r2.setCanal("EMAIL");
        r2.setAsunto("Nueva reserva");
        r2.setMensaje("Se registro una nueva reserva para el salon SL004.");
        r2.setEstado("PENDIENTE");
        r2.setLeida(false);
        r2.setFecha(LocalDateTime.of(2026, 10, 21, 9, 30));
        repositorio.saveAll(List.of(r1, r2));
    }
}
