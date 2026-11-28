package com.eventospro.catalogo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdenItemRequest {

    private String codigo;
    private String nombre;
    private int cantidad;
    private long precio;
}
