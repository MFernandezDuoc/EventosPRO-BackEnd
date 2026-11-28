package com.eventospro.catalogo.controller;

import com.eventospro.catalogo.domain.Producto;
import com.eventospro.catalogo.dto.ProductoRequest;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catálogo de productos de la tienda")
public class ProductoController {

    private final CatalogoService catalogoService;

    public ProductoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los productos")
    public List<Producto> listar() {
        return catalogoService.listarProductos();
    }

    @GetMapping("/oferta")
    @Operation(summary = "Listar productos en oferta")
    public List<Producto> ofertas() {
        return catalogoService.listarOfertas();
    }

    @GetMapping("/categoria/{categoria}")
    @Operation(summary = "Listar productos por categoría")
    public List<Producto> porCategoria(@PathVariable String categoria) {
        return catalogoService.listarPorCategoria(categoria);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un producto por id o código")
    public Producto obtener(@PathVariable String id) {
        return catalogoService.obtenerProducto(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un producto (ADMIN)")
    public ResponseEntity<Producto> crear(@RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearProducto(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un producto (ADMIN)")
    public Producto actualizar(@PathVariable String id, @RequestBody ProductoRequest request) {
        return catalogoService.actualizarProducto(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un producto (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        catalogoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }
}
