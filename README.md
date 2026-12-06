# EventosPRO-BackEnd

Backend de **EventosPRO**, sistema de gestion de eventos construido con arquitectura de microservicios: un API Gateway y catorce servicios independientes, cada uno con su propia base H2 y documentacion OpenAPI. El frontend solo conoce el gateway y consume prefijos de negocio enmascarados.

## Integrantes

- **Martin Fernandez** - [@MFernandezDuoc](https://github.com/MFernandezDuoc)
- **Martin Fuentes** - [@MFuentesDuoc](https://github.com/MFuentesDuoc)
- **Darliette Loncopan** - [@darliu-493](https://github.com/darliu-493)

## Servicios

| Servicio | Puerto | Mascara | Responsabilidad |
|---|---:|---|---|
| api-gateway | 8080 | — | Punto de entrada, enrutamiento, CORS, JWT y Swagger agregado |
| eventos-service | 8081 | `/api/gestion/**` | Eventos, salones, servicios, proveedores y reportes |
| usuarios-service | 8082 | `/api/seguridad/**` | Autenticacion JWT, usuarios y roles |
| catalogo-service | 8083 | `/api/tienda/**` | Productos, categorias, ordenes y reportes de tienda |
| pagos | 8084 | `/api/cobros/**` | Pagos y reembolsos |
| notificaciones | 8085 | `/api/avisos/**` | Avisos y notificaciones |
| proveedores | 8086 | `/api/aliados/**` | Aliados y estados |
| reportes | 8087 | `/api/indicadores/**` | Reportes consolidados |
| contenido | 8088 | `/api/publicaciones/**` | Articulos y contenido |
| auditoria | 8089 | `/api/trazabilidad/**` | Registro de auditoria |
| reservas | 8090 | `/api/salas/**` | Reservas y disponibilidad |
| inventario | 8091 | `/api/logistica/inventario/**` | Inventario de la plataforma |
| envios | 8092 | `/api/logistica/envios/**` | Envios y seguimiento |
| cupones | 8093 | `/api/promociones/cupones/**` | Cupones de descuento |
| resenas | 8094 | `/api/opiniones/**` | Resenas de clientes |

## Ejecucion local

Cada servicio es un proyecto Maven independiente bajo `EC2-BackEnd/`:

```powershell
cd EC2-BackEnd/api-gateway; ./mvnw.cmd spring-boot:run
cd EC2-BackEnd/eventos-service/backend; ./mvnw.cmd spring-boot:run
cd EC2-BackEnd/usuarios-service; ./mvnw.cmd spring-boot:run
cd EC2-BackEnd/catalogo-service; ./mvnw.cmd spring-boot:run
```

Repite el mismo comando en `pagos`, `notificaciones`, `proveedores`, `reportes`,
`contenido`, `auditoria`, `reservas`, `inventario`, `envios`, `cupones` y `resenas`.
El gateway debe iniciarse despues que los servicios de negocio.

## Documentacion

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI por servicio: `/v3/api-docs/tienda`, `/v3/api-docs/gestion`, `/v3/api-docs/seguridad`,
  `/v3/api-docs/cobros`, `/v3/api-docs/avisos`, `/v3/api-docs/aliados`, `/v3/api-docs/indicadores`,
  `/v3/api-docs/publicaciones`, `/v3/api-docs/trazabilidad`, `/v3/api-docs/salas`,
  `/v3/api-docs/inventario`, `/v3/api-docs/envios`, `/v3/api-docs/cupones` y `/v3/api-docs/resenas`
- Salud del gateway: http://localhost:8080/salud
- Contrato completo: DOCUMENTACION_INTEGRACION.md
