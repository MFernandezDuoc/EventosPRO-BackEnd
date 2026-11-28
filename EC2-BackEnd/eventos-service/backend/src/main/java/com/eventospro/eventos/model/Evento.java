package com.eventospro.eventos.model;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "eventos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Evento {

	@Id
	@Column(name = "id", nullable = false)
	private String id;

	private String cliente;

	private String email;

	@Column(name = "salon_codigo")
	private String salonCodigo;

	private LocalDate fecha;

	private String hora;

	private int asistentes;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "evento_servicios", joinColumns = @JoinColumn(name = "evento_id"))
	@Column(name = "servicio_codigo")
	private Set<String> servicios = new LinkedHashSet<>();

	private long total;

	private String estado;

}
