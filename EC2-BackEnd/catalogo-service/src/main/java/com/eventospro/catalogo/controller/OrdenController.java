package com.eventospro.catalogo.controller;

import com.eventospro.catalogo.domain.Orden;
import com.eventospro.catalogo.dto.OrdenRequest;
import com.eventospro.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@Tag(name = "Órdenes", description = "Órdenes de compra de la tienda")
public class OrdenController {

    private final CatalogoService catalogoService;

    public OrdenController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar todas las órdenes (ADMIN)")
    public List<Orden> listar() {
        return catalogoService.listarOrdenes();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener una orden por id (ADMIN)")
    public Orden obtener(@PathVariable String id) {
        return catalogoService.obtenerOrden(id);
    }

    @PostMapping
    @Operation(summary = "Crear una orden (público; total recalculado)")
    public ResponseEntity<Orden> crear(@RequestBody OrdenRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearOrden(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar una orden (ADMIN; total recalculado)")
    public Orden actualizar(@PathVariable String id, @RequestBody OrdenRequest request) {
        return catalogoService.actualizarOrden(id, request);
    }

    @PutMapping("/{id}/devolucion")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Registrar la devolución de una orden (ADMIN; repone el stock)")
    public Orden devolver(@PathVariable String id) {
        return catalogoService.devolverOrden(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar una orden (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        catalogoService.eliminarOrden(id);
        return ResponseEntity.noContent().build();
    }
}
