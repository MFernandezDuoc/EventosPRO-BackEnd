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
@Table(name = "estados_proveedor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EstadoProveedor {

	@Id
	@Column(name = "id_asignacion", nullable = false)
	private String idAsignacion;

	@Column(name = "evento_id")
	private String eventoId;

	@Column(name = "servicio_codigo")
	private String servicioCodigo;

	private String estado;

}
