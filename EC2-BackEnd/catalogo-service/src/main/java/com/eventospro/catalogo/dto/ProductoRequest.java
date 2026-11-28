package com.eventospro.catalogo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoRequest {

    private String codigo;
    private String nombre;
    private String descripcion;
    private long precio;
    private int stock;
    private String categoria;
    private String tipo;
    private Integer capacidad;
    private String equipamiento;
    private String imagen;
    private boolean oferta;
    private boolean destacado;
}
