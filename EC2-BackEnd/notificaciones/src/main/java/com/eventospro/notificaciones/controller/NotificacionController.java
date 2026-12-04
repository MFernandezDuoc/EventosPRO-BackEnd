package com.eventospro.notificaciones.controller;

import com.eventospro.notificaciones.domain.Notificacion;
import com.eventospro.notificaciones.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones", description = "Avisos por correo y SMS para clientes y administradores")
public class NotificacionController {

    private final NotificacionService servicio;

    public NotificacionController(NotificacionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar notificacions")
    public List<Notificacion> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener un notificacion por id")
    public Notificacion obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un notificacion")
    public Notificacion crear(@RequestBody Notificacion body) {
        return servicio.crear(body);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un notificacion")
    public Notificacion actualizar(@PathVariable String id, @RequestBody Notificacion body) {
        return servicio.actualizar(id, body);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un notificacion")
    public void eliminar(@PathVariable String id) {
        servicio.eliminar(id);
    }

    @PutMapping("/{id}/leida")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Marcar una notificacion como leida (ADMIN)")
    public Notificacion marcarLeida(@PathVariable String id) {
        return servicio.marcarLeida(id);
    }

}
