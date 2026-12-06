# EventosPRO - Documentacion de integracion

## 1. Arquitectura

El sistema queda compuesto por **15 microservicios**: 1 API Gateway y 14 servicios de
negocio. El frontend **solo conoce el API Gateway** (`http://localhost:8080`) y consume
prefijos de negocio enmascarados; nunca usa los nombres ni las rutas internas de los
microservicios.

```text
Frontend React (Vite)
        |
        v
API Gateway :8080   <-- unico punto de entrada
        |
        +--> /api/tienda/**               -> catalogo-service :8083
        +--> /api/gestion/**              -> eventos-service :8081
        +--> /api/seguridad/**            -> usuarios-service :8082
        +--> /api/cobros/**               -> pagos :8084
        +--> /api/avisos/**               -> notificaciones :8085
        +--> /api/aliados/**              -> proveedores :8086
        +--> /api/indicadores/**          -> reportes :8087
        +--> /api/publicaciones/**        -> contenido :8088
        +--> /api/trazabilidad/**         -> auditoria :8089
        +--> /api/salas/**                -> reservas :8090
        +--> /api/logistica/inventario/** -> inventario :8091
        +--> /api/logistica/envios/**     -> envios :8092
        +--> /api/promociones/cupones/**  -> cupones :8093
        +--> /api/opiniones/**            -> resenas :8094
```

## 2. Mascaras del Gateway (`RewritePath`)

Las rutas publicas se declaran en
`EC2-BackEnd/api-gateway/src/main/resources/application.properties` con `RewritePath`.
El prefijo de negocio se traduce a la ruta interna real:

| Prefijo publico (frontend) | Ruta interna | Microservicio | Puerto |
|---|---|---|---|
| `/api/tienda/**` | `/api/**` | catalogo-service | 8083 |
| `/api/gestion/**` | `/api/**` | eventos-service | 8081 |
| `/api/seguridad/**` | `/api/**` | usuarios-service | 8082 |
| `/api/cobros/**` | `/api/pagos/**` | pagos | 8084 |
| `/api/avisos/**` | `/api/notificaciones/**` | notificaciones | 8085 |
| `/api/aliados/**` | `/api/proveedores-maestro/**` | proveedores | 8086 |
| `/api/indicadores/**` | `/api/reportes/**` | reportes | 8087 |
| `/api/publicaciones/**` | `/api/contenido/**` | contenido | 8088 |
| `/api/trazabilidad/**` | `/api/auditoria/**` | auditoria | 8089 |
| `/api/salas/**` | `/api/reservas/**` | reservas | 8090 |
| `/api/logistica/inventario/**` | `/api/inventario/**` | inventario | 8091 |
| `/api/logistica/envios/**` | `/api/envios/**` | envios | 8092 |
| `/api/promociones/cupones/**` | `/api/cupones/**` | cupones | 8093 |
| `/api/opiniones/**` | `/api/resenas/**` | resenas | 8094 |

Ejemplos:

```text
GET    /api/tienda/productos              -> GET    /api/productos
POST   /api/tienda/ordenes                -> POST   /api/ordenes
PUT    /api/gestion/eventos/EV-1          -> PUT    /api/eventos/EV-1
DELETE /api/seguridad/usuarios/USR-1      -> DELETE /api/usuarios/USR-1
GET    /api/logistica/inventario          -> GET    /api/inventario
PUT    /api/promociones/cupones/CUP-1     -> PUT    /api/cupones/CUP-1
```

Los `id` de las rutas del Gateway ya no usan nombres de microservicio:
`tienda`, `gestion`, `seguridad`, `cobros`, `avisos`, `aliados`, `indicadores`,
`publicaciones`, `trazabilidad`, `salas`, `inventario`, `envios`, `cupones`, `resenas`.

## 3. CRUD expuesto

Todos los dominios implementan `GET`, `POST`, `PUT` y `DELETE`. En el frontend se usan
efectivamente las cuatro operaciones en los contextos y en las pantallas de administracion.

| Dominio | Recurso publico | Operaciones |
|---|---|---|
| Productos | `/api/tienda/productos` | GET, POST, PUT, DELETE |
| Categorias | `/api/tienda/categorias` | GET, POST, PUT, DELETE |
| Ordenes / ventas | `/api/tienda/ordenes` | GET, POST, PUT, DELETE + devolucion |
| Reporte de tienda | `/api/tienda/reportes/tienda` | GET |
| Eventos | `/api/gestion/eventos` | GET, POST, PUT, DELETE |
| Proveedores de evento | `/api/gestion/proveedores` | GET, PUT estado |
| Reporte de eventos | `/api/gestion/reportes/eventos` | GET |
| Usuarios del sistema | `/api/seguridad/usuarios` | GET, POST, PUT, DELETE |
| Sesion | `/api/seguridad/auth` | POST login/register/refresh, GET me |
| Pagos / cobros | `/api/cobros` | GET, POST, PUT, DELETE + reembolso |
| Notificaciones | `/api/avisos` | GET, POST, PUT, DELETE + leida |
| Proveedores maestro | `/api/aliados` | GET, POST, PUT, DELETE + estado |
| Reporte consolidado | `/api/indicadores/consolidado` | GET |
| Contenido / blog | `/api/publicaciones` | GET, POST, PUT, DELETE |
| Auditoria | `/api/trazabilidad` | GET, POST, PUT, DELETE |
| Reservas | `/api/salas` | GET, POST, PUT, DELETE + disponibilidad |
| Inventario | `/api/logistica/inventario` | GET, POST, PUT, DELETE |
| Envios | `/api/logistica/envios` | GET, POST, PUT, DELETE |
| Cupones | `/api/promociones/cupones` | GET, POST, PUT, DELETE |
| Resenas | `/api/opiniones` | GET, POST, PUT, DELETE |

La pantalla **Admin > Operaciones** (`/admin/operaciones`) permite crear, listar, editar y
eliminar registros de inventario, envios, cupones y resenas usando exclusivamente esos
alias.

## 4. Frontend

Los contextos consumen los alias directamente:

- `src/context/TiendaContext.jsx` -> `/api/tienda/...` y `/api/seguridad/usuarios`
- `src/context/EventosContext.jsx` -> `/api/gestion/...` y `/api/seguridad/usuarios`
- `src/context/SesionContext.jsx` -> `/api/seguridad/auth/...`
- `src/context/PlataformaContext.jsx` -> `/api/cobros`, `/api/avisos`, `/api/aliados`,
  `/api/publicaciones`, `/api/trazabilidad`, `/api/salas`, `/api/indicadores/consolidado`
- `src/pages/AdminOperaciones.jsx` -> `/api/logistica/inventario`,
  `/api/logistica/envios`, `/api/promociones/cupones`, `/api/opiniones`

`src/services/api.js` conserva una tabla de traduccion para rutas internas heredadas y
una sonda que detecta si el Gateway tiene las mascaras activas. Nunca expone al usuario
los nombres de los microservicios.

## 5. Swagger / OpenAPI

El Gateway publica los documentos con nombres de negocio:

| Nombre en Swagger UI | URL |
|---|---|
| Tienda | `/v3/api-docs/tienda` |
| Gestion | `/v3/api-docs/gestion` |
| Seguridad | `/v3/api-docs/seguridad` |
| Cobros | `/v3/api-docs/cobros` |
| Avisos | `/v3/api-docs/avisos` |
| Aliados | `/v3/api-docs/aliados` |
| Indicadores | `/v3/api-docs/indicadores` |
| Publicaciones | `/v3/api-docs/publicaciones` |
| Trazabilidad | `/v3/api-docs/trazabilidad` |
| Salas | `/v3/api-docs/salas` |
| Inventario | `/v3/api-docs/inventario` |
| Envios | `/v3/api-docs/envios` |
| Cupones | `/v3/api-docs/cupones` |
| Resenas | `/v3/api-docs/resenas` |

Swagger UI: `http://localhost:8080/swagger-ui.html`

## 6. Ejecucion local

### Backend

Requisitos: JDK 21 (o 17+) y Maven. Cada servicio es un proyecto Spring Boot independiente.

```powershell
# Opcion 1: Maven Wrapper incluido en cada servicio
cd backend\usuarios-service
.\mvnw.cmd spring-boot:run

# Opcion 2: Maven instalado
mvn spring-boot:run
```

Servicios y puertos:

| Microservicio | Carpeta | Puerto |
|---|---|---|
| api-gateway | `EC2-BackEnd/api-gateway` | 8080 |
| eventos-service | `EC2-BackEnd/eventos-service/backend` | 8081 |
| usuarios-service | `EC2-BackEnd/usuarios-service` | 8082 |
| catalogo-service | `EC2-BackEnd/catalogo-service` | 8083 |
| pagos | `EC2-BackEnd/pagos` | 8084 |
| notificaciones | `EC2-BackEnd/notificaciones` | 8085 |
| proveedores | `EC2-BackEnd/proveedores` | 8086 |
| reportes | `EC2-BackEnd/reportes` | 8087 |
| contenido | `EC2-BackEnd/contenido` | 8088 |
| auditoria | `EC2-BackEnd/auditoria` | 8089 |
| reservas | `EC2-BackEnd/reservas` | 8090 |
| inventario | `EC2-BackEnd/inventario` | 8091 |
| envios | `EC2-BackEnd/envios` | 8092 |
| cupones | `EC2-BackEnd/cupones` | 8093 |
| resenas | `EC2-BackEnd/resenas` | 8094 |

### Frontend

```powershell
npm install
copy .env.example .env
npm run dev      # http://localhost:5173
npm run build
npm run lint
npm test -- --run
```

`.env`:

```env
VITE_API_URL=http://localhost:8080
```

## 7. Credenciales de prueba

| Rol | Email | Password |
|---|---|---|
| Administrador | `admin@eventospro.cl` | `Admin123!` |
| Cliente | `cliente@demo.cl` | `Cliente123!` |
| Proveedor | `proveedor@eventospro.cl` | `Proveedor123!` |

## 8. Verificacion

```powershell
# Backend: compilar los 15 proyectos
cd backend\api-gateway ; mvn -DskipTests package
cd backend\pagos ; mvn -DskipTests package
# ... repetir en cada servicio

# Frontend
npm run build
npm run lint
npm test -- --run
```

Prueba rapida del enmascaramiento (con el Gateway y los servicios levantados):

```powershell
Invoke-RestMethod http://localhost:8080/api/tienda/productos
Invoke-RestMethod http://localhost:8080/api/gestion/eventos
Invoke-RestMethod http://localhost:8080/api/logistica/inventario -Headers @{ Authorization = "Bearer <token>" }
```
