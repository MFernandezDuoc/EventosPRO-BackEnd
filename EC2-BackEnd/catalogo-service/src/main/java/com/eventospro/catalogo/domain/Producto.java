package com.eventospro.catalogo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(nullable = false, unique = true, length = 64)
    private String codigo;

    @Column(length = 200)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    private long precio;

    private int stock;

    @Column(length = 100)
    private String categoria;

    @Column(length = 100)
    private String tipo;

    private Integer capacidad;

    @Column(length = 500)
    private String equipamiento;

    @Column(length = 500)
    private String imagen;

    private boolean oferta;

    private boolean destacado;
}
