package com.eventospro.pagos.domain;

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
@Table(name = "pagos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pago {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 64)
    private String ordenId;

    @Column(length = 200)
    private String cliente;

    private long monto;

    @Column(length = 40)
    private String metodo;

    @Column(length = 30)
    private String estado;

    @Column(length = 120)
    private String referencia;

    private LocalDate fecha;
}
