package com.eventospro.proveedores.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "proveedores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Proveedor {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 200)
    private String nombre;

    @Column(length = 100)
    private String servicio;

    @Column(length = 200)
    private String contacto;

    @Column(length = 200)
    private String email;

    @Column(length = 40)
    private String telefono;

    @Column(length = 20)
    private String estado;

    private long tarifa;
}
