package com.eventospro.auditoria.domain;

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
@Table(name = "auditoria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegistroAuditoria {

    @Id
    @Column(nullable = false, length = 64)
    private String id;

    @Column(length = 200)
    private String usuario;

    @Column(length = 30)
    private String accion;

    @Column(length = 120)
    private String recurso;

    @Column(length = 500)
    private String detalle;

    private LocalDateTime fecha;

    @Column(length = 45)
    private String ip;
}
