package com.eventospro.catalogo.dto;

import com.eventospro.catalogo.domain.Producto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteTienda {

    private long totalVentas;
    private long valorInventario;
    private List<Producto> productosCriticos = new ArrayList<>();
    private List<Producto> destacados = new ArrayList<>();
    private long totalOrdenes;
    private long totalProductos;
}
