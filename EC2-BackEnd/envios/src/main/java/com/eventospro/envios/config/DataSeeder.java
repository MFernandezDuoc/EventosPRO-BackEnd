package com.eventospro.envios.config;

import com.eventospro.envios.domain.Envio;
import com.eventospro.envios.repository.EnvioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final EnvioRepository repositorio;

    public DataSeeder(EnvioRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }

        Envio r1 = new Envio();
        r1.setId("ENV-SEED-1");
        r1.setOrdenId("BO-1001");
        r1.setDireccion("Av. Vitacura 3568");
        r1.setComuna("Vitacura");
        r1.setTransportista("Chilexpress");
        r1.setEstado("EN_CAMINO");
        r1.setTracking("CLX-778812");
        r1.setFechaEstimada(LocalDate.of(2026, 12, 9));

        Envio r2 = new Envio();
        r2.setId("ENV-SEED-2");
        r2.setOrdenId("BO-1002");
        r2.setDireccion("Los Leones 1200");
        r2.setComuna("Providencia");
        r2.setTransportista("Starken");
        r2.setEstado("PENDIENTE");
        r2.setTracking("STK-334455");
        r2.setFechaEstimada(LocalDate.of(2026, 12, 11));

        repositorio.saveAll(List.of(r1, r2));
    }
}