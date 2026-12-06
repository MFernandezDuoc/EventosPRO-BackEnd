package com.eventospro.cupones.domain;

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
@Table(name = "cupones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cupon {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 60, unique = true)
    private String codigo;

    @Column(length = 300)
    private String descripcion;

    private int descuento;

    @Column(length = 40)
    private String tipo;

    private boolean activo;

    private LocalDate validoHasta;
}