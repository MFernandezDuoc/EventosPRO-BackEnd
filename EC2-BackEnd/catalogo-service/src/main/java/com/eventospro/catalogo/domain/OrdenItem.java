package com.eventospro.catalogo.domain;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdenItem {

    private String codigo;

    private String nombre;

    private int cantidad;

    private long precio;
}
