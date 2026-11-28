package com.eventospro.eventos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EstadoProveedorRequest(String estado) {
}
