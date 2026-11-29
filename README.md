# EventosPRO-BackEnd

Backend de **EventosPRO**, sistema de gestion de eventos construido con arquitectura de microservicios: un API Gateway y tres servicios independientes, cada uno con su propia base H2 y documentacion OpenAPI.

## Integrantes

- **Martin Fernandez** - [@MFernandezDuoc](https://github.com/MFernandezDuoc)
- **Martin Fuentes** - [@MFuentesDuoc](https://github.com/MFuentesDuoc)
- **Darliette Loncopan** - [@darliu-493](https://github.com/darliu-493)

## Servicios

| Servicio | Puerto | Responsabilidad |
|---|---:|---|
| api-gateway | 8080 | Punto de entrada, enrutamiento, CORS y Swagger agregado |
| eventos-service | 8081 | Eventos, salones, servicios, proveedores y reportes |
| usuarios-service | 8082 | Autenticacion JWT, usuarios y roles |
| catalogo-service | 8083 | Productos, categorias, ordenes y reportes de tienda |

## Ejecucion local

```powershell
cd api-gateway; ./mvnw.cmd spring-boot:run
cd ../eventos-service/backend; ./mvnw.cmd spring-boot:run
cd ../../usuarios-service; ./mvnw.cmd spring-boot:run
cd ../catalogo-service; ./mvnw.cmd spring-boot:run
```

## Documentacion

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI por servicio: /v3/api-docs/eventos, /v3/api-docs/usuarios, /v3/api-docs/catalogo
- Contrato completo: DOCUMENTACION_INTEGRACION.md
