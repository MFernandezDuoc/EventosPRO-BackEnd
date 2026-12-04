package com.eventospro.reportes.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ReporteConsolidadoService {

    private final RestClient catalogo;
    private final RestClient eventos;

    public ReporteConsolidadoService(@Value("${servicios.catalogo.url}") String catalogoUrl,
                                     @Value("${servicios.eventos.url}") String eventosUrl) {
        this.catalogo = RestClient.builder().baseUrl(catalogoUrl).build();
        this.eventos = RestClient.builder().baseUrl(eventosUrl).build();
    }

    public Map<String, Object> consolidado(String authorization) {
        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put("tienda", consultar(catalogo, "/api/reportes/tienda", authorization));
        salida.put("eventos", consultar(eventos, "/api/reportes/eventos", authorization));
        salida.put("generadoEn", LocalDateTime.now().toString());
        return salida;
    }

    private Object consultar(RestClient cliente, String ruta, String authorization) {
        try {
            return cliente.get()
                    .uri(ruta)
                    .header(HttpHeaders.AUTHORIZATION, authorization == null ? "" : authorization)
                    .retrieve()
                    .body(Map.class);
        } catch (Exception ex) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", String.valueOf(ex.getMessage()));
            return error;
        }
    }
}
