package com.eventospro.reservas.repository;

import com.eventospro.reservas.domain.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, String> {

    List<Reserva> findBySalonCodigoAndFechaAndEstadoNot(String salonCodigo, LocalDate fecha, String estado);

}
