package com.eventospro.inventario.config;

import com.eventospro.inventario.domain.InventarioItem;
import com.eventospro.inventario.repository.InventarioItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final InventarioItemRepository repositorio;

    public DataSeeder(InventarioItemRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }

        InventarioItem r1 = new InventarioItem();
        r1.setId("INV-SEED-1");
        r1.setProductoId("PRD-001");
        r1.setNombre("Sillas Tiffany");
        r1.setCantidad(180);
        r1.setStockMinimo(40);
        r1.setUbicacion("Bodega A - Pasillo 2");
        r1.setActualizadoEn(LocalDate.of(2026, 11, 2));

        InventarioItem r2 = new InventarioItem();
        r2.setId("INV-SEED-2");
        r2.setProductoId("PRD-002");
        r2.setNombre("Mesas redondas");
        r2.setCantidad(24);
        r2.setStockMinimo(30);
        r2.setUbicacion("Bodega B - Pasillo 1");
        r2.setActualizadoEn(LocalDate.of(2026, 11, 3));

        repositorio.saveAll(List.of(r1, r2));
    }
}