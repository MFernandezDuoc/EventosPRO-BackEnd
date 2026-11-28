package com.eventospro.eventos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eventospro.eventos.model.EstadoProveedor;

public interface EstadoProveedorRepository extends JpaRepository<EstadoProveedor, String> {

	List<EstadoProveedor> findByEventoId(String eventoId);

}
