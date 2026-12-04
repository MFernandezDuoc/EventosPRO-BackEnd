package com.eventospro.contenido.repository;

import com.eventospro.contenido.domain.Articulo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticuloRepository extends JpaRepository<Articulo, String> {

}
