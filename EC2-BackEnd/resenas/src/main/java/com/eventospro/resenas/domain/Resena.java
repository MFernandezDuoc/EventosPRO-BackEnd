package com.eventospro.resenas.domain;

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
@Table(name = "resenas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Resena {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 64)
    private String productoId;

    @Column(length = 200)
    private String usuario;

    private int calificacion;

    @Column(length = 1000)
    private String comentario;

    private LocalDate fecha;
}