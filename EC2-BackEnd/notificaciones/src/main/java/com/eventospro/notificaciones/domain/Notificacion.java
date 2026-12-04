package com.eventospro.notificaciones.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 200)
    private String destinatario;

    @Column(length = 20)
    private String canal;

    @Column(length = 200)
    private String asunto;

    @Column(length = 1000)
    private String mensaje;

    @Column(length = 20)
    private String estado;

    private boolean leida;

    private LocalDateTime fecha;
}
