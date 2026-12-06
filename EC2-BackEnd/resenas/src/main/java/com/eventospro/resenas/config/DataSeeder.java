package com.eventospro.resenas.config;

import com.eventospro.resenas.domain.Resena;
import com.eventospro.resenas.repository.ResenaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ResenaRepository repositorio;

    public DataSeeder(ResenaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }

        Resena r1 = new Resena();
        r1.setId("RES-SEED-1");
        r1.setProductoId("PRD-001");
        r1.setUsuario("Maria Gonzalez");
        r1.setCalificacion(5);
        r1.setComentario("Excelente atencion y salon impecable.");
        r1.setFecha(LocalDate.of(2026, 11, 15));

        Resena r2 = new Resena();
        r2.setId("RES-SEED-2");
        r2.setProductoId("PRD-002");
        r2.setUsuario("TechCorp Chile");
        r2.setCalificacion(4);
        r2.setComentario("Muy buena experiencia, repetiremos el proximo ano.");
        r2.setFecha(LocalDate.of(2026, 11, 20));

        repositorio.saveAll(List.of(r1, r2));
    }
}