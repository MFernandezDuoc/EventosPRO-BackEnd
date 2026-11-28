package com.eventospro.catalogo.repository;

import com.eventospro.catalogo.domain.Orden;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenRepository extends JpaRepository<Orden, String> {
}
