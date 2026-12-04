package com.eventospro.contenido.config;

import com.eventospro.contenido.domain.Articulo;
import com.eventospro.contenido.repository.ArticuloRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ArticuloRepository repositorio;

    public DataSeeder(ArticuloRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        Articulo r1 = new Articulo();
        r1.setId("ART-SEED-1");
        r1.setTitulo("Como elegir el salon ideal");
        r1.setResumen("Claves para escoger el espacio segun tu evento.");
        r1.setContenido("Revisa capacidad, ubicacion, equipamiento y presupuesto antes de reservar.");
        r1.setAutor("Equipo EventosPro");
        r1.setCategoria("Consejos");
        r1.setPublicado(true);
        r1.setFecha(LocalDate.of(2026, 11, 1));
        Articulo r2 = new Articulo();
        r2.setId("ART-SEED-2");
        r2.setTitulo("Tendencias 2027 en eventos");
        r2.setResumen("Iluminacion, sostenibilidad y experiencias inmersivas.");
        r2.setContenido("Las nuevas tendencias combinan tecnologia y sustentabilidad.");
        r2.setAutor("Equipo EventosPro");
        r2.setCategoria("Tendencias");
        r2.setPublicado(true);
        r2.setFecha(LocalDate.of(2026, 11, 15));
        repositorio.saveAll(List.of(r1, r2));
    }
}
