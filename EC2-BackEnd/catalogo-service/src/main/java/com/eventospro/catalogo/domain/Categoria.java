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
@Table(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 64)
    private String codigo;

    @Column(length = 200)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;
}
