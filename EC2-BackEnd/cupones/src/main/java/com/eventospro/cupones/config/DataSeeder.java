package com.eventospro.cupones.config;

import com.eventospro.cupones.domain.Cupon;
import com.eventospro.cupones.repository.CuponRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CuponRepository repositorio;

    public DataSeeder(CuponRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }

        Cupon r1 = new Cupon();
        r1.setId("CUP-SEED-1");
        r1.setCodigo("EVENTOS10");
        r1.setDescripcion("10% de descuento en arriendos de salon");
        r1.setDescuento(10);
        r1.setTipo("PORCENTAJE");
        r1.setActivo(true);
        r1.setValidoHasta(LocalDate.of(2027, 1, 31));

        Cupon r2 = new Cupon();
        r2.setId("CUP-SEED-2");
        r2.setCodigo("BIENVENIDA");
        r2.setDescripcion("Descuento fijo de bienvenida");
        r2.setDescuento(25000);
        r2.setTipo("MONTO");
        r2.setActivo(true);
        r2.setValidoHasta(LocalDate.of(2027, 6, 30));

        repositorio.saveAll(List.of(r1, r2));
    }
}