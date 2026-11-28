package com.eventospro.eventos.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eventospro.eventos.model.Evento;

public interface EventoRepository extends JpaRepository<Evento, String> {

	List<Evento> findBySalonCodigoAndFecha(String salonCodigo, LocalDate fecha);

}
