package com.eventospro.inventario.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "inventario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventarioItem {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 64)
    private String productoId;

    @Column(length = 200)
    private String nombre;

    private int cantidad;

    private int stockMinimo;

    @Column(length = 120)
    private String ubicacion;

    private LocalDate actualizadoEn;
}