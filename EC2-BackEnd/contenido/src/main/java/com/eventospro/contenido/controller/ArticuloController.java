package com.eventospro.contenido.controller;

import com.eventospro.contenido.domain.Articulo;
import com.eventospro.contenido.service.ArticuloService;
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
@RequestMapping("/api/contenido")
@Tag(name = "Contenido", description = "Blog, noticias y contenido editorial del portal")
public class ArticuloController {

    private final ArticuloService servicio;

    public ArticuloController(ArticuloService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar articulos")
    public List<Articulo> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un articulo por id")
    public Articulo obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un articulo")
    public Articulo crear(@RequestBody Articulo body) {
        return servicio.crear(body);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un articulo")
    public Articulo actualizar(@PathVariable String id, @RequestBody Articulo body) {
        return servicio.actualizar(id, body);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un articulo")
    public void eliminar(@PathVariable String id) {
        servicio.eliminar(id);
    }

}
