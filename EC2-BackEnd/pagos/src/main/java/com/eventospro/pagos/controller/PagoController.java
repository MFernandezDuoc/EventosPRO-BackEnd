package com.eventospro.pagos.controller;

import com.eventospro.pagos.domain.Pago;
import com.eventospro.pagos.service.PagoService;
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
@RequestMapping("/api/pagos")
@Tag(name = "Pagos", description = "Pagos, estados y reembolsos de la tienda")
public class PagoController {

    private final PagoService servicio;

    public PagoController(PagoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar pagos")
    public List<Pago> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener un pago por id")
    public Pago obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un pago")
    public Pago crear(@RequestBody Pago body) {
        return servicio.crear(body);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un pago")
    public Pago actualizar(@PathVariable String id, @RequestBody Pago body) {
        return servicio.actualizar(id, body);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un pago")
    public void eliminar(@PathVariable String id) {
        servicio.eliminar(id);
    }

    @PutMapping("/{id}/reembolso")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reembolsar un pago (ADMIN)")
    public Pago reembolsar(@PathVariable String id) {
        return servicio.reembolsar(id);
    }

}
