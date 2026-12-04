package com.eventospro.contenido.domain;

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
@Table(name = "articulos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Articulo {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 200)
    private String titulo;

    @Column(length = 500)
    private String resumen;

    @Column(length = 4000)
    private String contenido;

    @Column(length = 120)
    private String autor;

    @Column(length = 80)
    private String categoria;

    private boolean publicado;

    private LocalDate fecha;
}
