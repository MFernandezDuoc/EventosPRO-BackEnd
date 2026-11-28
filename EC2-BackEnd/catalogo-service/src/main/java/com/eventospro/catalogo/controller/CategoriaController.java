package com.eventospro.catalogo.controller;

import com.eventospro.catalogo.domain.Categoria;
import com.eventospro.catalogo.dto.CategoriaRequest;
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
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Categorías del catálogo")
public class CategoriaController {

    private final CatalogoService catalogoService;

    public CategoriaController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las categorías")
    public List<Categoria> listar() {
        return catalogoService.listarCategorias();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una categoría por id")
    public Categoria obtener(@PathVariable String id) {
        return catalogoService.obtenerCategoria(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear una categoría (ADMIN)")
    public ResponseEntity<Categoria> crear(@RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearCategoria(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar una categoría (ADMIN)")
    public Categoria actualizar(@PathVariable String id, @RequestBody CategoriaRequest request) {
        return catalogoService.actualizarCategoria(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar una categoría (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        catalogoService.eliminarCategoria(id);
        return ResponseEntity.noContent().build();
    }
}
