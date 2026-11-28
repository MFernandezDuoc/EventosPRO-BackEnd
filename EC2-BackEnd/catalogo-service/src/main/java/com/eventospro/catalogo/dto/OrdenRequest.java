package com.eventospro.catalogo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdenRequest {

    private LocalDate fecha;
    private String cliente;
    private String email;
    private String estado;
    private String direccion;
    private List<OrdenItemRequest> items = new ArrayList<>();
}
