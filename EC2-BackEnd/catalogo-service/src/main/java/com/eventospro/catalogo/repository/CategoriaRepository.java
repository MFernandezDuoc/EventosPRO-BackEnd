package com.eventospro.catalogo.repository;

import com.eventospro.catalogo.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, String> {

    Optional<Categoria> findByCodigo(String codigo);
}
