package com.eventospro.eventos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "salones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Salon {

	@Id
	@Column(name = "codigo", nullable = false)
	private String codigo;

	private String nombre;

	private int capacidad;

	private long precio;

	@Column(length = 1000)
	private String descripcion;

	@Column(length = 1000)
	private String equipamiento;

}
