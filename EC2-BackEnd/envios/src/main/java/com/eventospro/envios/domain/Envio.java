package com.eventospro.envios.domain;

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
@Table(name = "envios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Envio {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 64)
    private String ordenId;

    @Column(length = 300)
    private String direccion;

    @Column(length = 120)
    private String comuna;

    @Column(length = 120)
    private String transportista;

    @Column(length = 40)
    private String estado;

    @Column(length = 120)
    private String tracking;

    private LocalDate fechaEstimada;
}