package com.eventospro.notificaciones.repository;

import com.eventospro.notificaciones.domain.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionRepository extends JpaRepository<Notificacion, String> {

}
