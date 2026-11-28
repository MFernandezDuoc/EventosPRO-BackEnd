package com.eventospro.eventos.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DisponibilidadRequest(String salonCodigo, LocalDate fecha, String idExcluir) {
}
