package com.eventospro.cupones.controller;

import com.eventospro.cupones.domain.Cupon;
import com.eventospro.cupones.service.CuponService;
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
@RequestMapping("/api/cupones")
@Tag(name = "Cupones", description = "Cupones de descuento y promociones de la tienda")
public class CuponController {

    private final CuponService servicio;

    public CuponController(CuponService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROVEEDOR','CLIENTE')")
    @Operation(summary = "Listar Cupones")
    public List<Cupon> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROVEEDOR','CLIENTE')")
    @Operation(summary = "Obtener un registro por id")
    public Cupon obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un registro")
    public Cupon crear(@RequestBody Cupon body) {
        return servicio.crear(body);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un registro")
    public Cupon actualizar(@PathVariable String id, @RequestBody Cupon body) {
        return servicio.actualizar(id, body);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un registro")
    public void eliminar(@PathVariable String id) {
        servicio.eliminar(id);
    }
}