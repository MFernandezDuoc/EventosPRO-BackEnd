package com.eventospro.catalogo.repository;

import com.eventospro.catalogo.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, String> {

    Optional<Producto> findByCodigo(String codigo);

    List<Producto> findByOfertaTrue();

    List<Producto> findByDestacadoTrue();

    List<Producto> findByCategoriaIgnoreCase(String categoria);
}
