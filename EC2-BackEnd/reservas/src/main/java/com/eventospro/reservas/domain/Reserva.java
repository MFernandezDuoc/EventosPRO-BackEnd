package com.eventospro.reservas.domain;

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
@Table(name = "reservas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reserva {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 200)
    private String cliente;

    @Column(length = 200)
    private String email;

    @Column(length = 64)
    private String salonCodigo;

    private LocalDate fecha;

    @Column(length = 10)
    private String hora;

    private int asistentes;

    @Column(length = 20)
    private String estado;

    private long total;
}
