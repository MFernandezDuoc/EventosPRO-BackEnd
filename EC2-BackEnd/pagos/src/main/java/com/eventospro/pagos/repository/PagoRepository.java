package com.eventospro.pagos.repository;

import com.eventospro.pagos.domain.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, String> {

}
