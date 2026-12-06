package com.eventospro.envios.repository;

import com.eventospro.envios.domain.Envio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnvioRepository extends JpaRepository<Envio, String> {

}