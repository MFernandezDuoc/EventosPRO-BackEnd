package com.eventospro.proveedores.config;

import com.eventospro.proveedores.domain.Proveedor;
import com.eventospro.proveedores.repository.ProveedorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProveedorRepository repositorio;

    public DataSeeder(ProveedorRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        Proveedor r1 = new Proveedor();
        r1.setId("PRO-SEED-1");
        r1.setNombre("Catering del Valle");
        r1.setServicio("Catering");
        r1.setContacto("Ana Rojas");
        r1.setEmail("ana@cateringvalle.cl");
        r1.setTelefono("+56911111111");
        r1.setEstado("ACTIVO");
        r1.setTarifa(15000L);
        Proveedor r2 = new Proveedor();
        r2.setId("PRO-SEED-2");
        r2.setNombre("Iluminacion Pro");
        r2.setServicio("Iluminacion");
        r2.setContacto("Luis Perez");
        r2.setEmail("luis@iluminacionpro.cl");
        r2.setTelefono("+56922222222");
        r2.setEstado("ACTIVO");
        r2.setTarifa(220000L);
        repositorio.saveAll(List.of(r1, r2));
    }
}
