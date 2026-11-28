# EventosPro — Documento de integración (Parcial 3)

## 1. Arquitectura

```
React (Vite)  --HTTP/JSON-->  API Gateway :8080  --rutas-->  eventos-service :8081
                                            |-->  usuarios-service :8082
                                            |-->  catalogo-service :8083
```

Cada microservicio es una aplicación Spring Boot independiente y posee su propio archivo H2:
`./data/eventos_db`, `./data/usuarios_db` y `./data/catalogo_db`. El backend nunca comparte
entidades entre servicios: la comunicación se hace únicamente mediante API REST a través del gateway.

El frontend **no persiste datos de negocio**: productos, categorías, órdenes, eventos, salones,
servicios y estados de proveedores se obtienen siempre del backend. La única información que se
conserva en el navegador es la sesión JWT (access token, refresh token y datos del usuario), para
cumplir con el requisito de persistencia de sesión al recargar la página.

## 2. Servicios y puertos

| Servicio | Puerto | Responsabilidad |
|---|---:|---|
| `api-gateway` | 8080 | Punto de entrada único, CORS y Swagger UI agregado |
| `eventos-service` | 8081 | Eventos, salones, servicios, proveedores y reportes de eventos |
| `usuarios-service` | 8082 | Usuarios, registro, login JWT, refresh y roles |
| `catalogo-service` | 8083 | Productos, categorías, órdenes y reportes de tienda |

## 3. API REST

Todas las rutas se consumen con el prefijo del gateway (`http://localhost:8080`).

### Autenticación y usuarios (`usuarios-service`)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Devuelve access token, refresh token y usuario |
| POST | `/api/auth/register` | Público | Registra un CLIENTE y devuelve sesión |
| POST | `/api/auth/refresh` | Público | Rota el refresh token y emite un nuevo access token |
| GET | `/api/auth/me` | Autenticado | Devuelve el usuario del token |
| GET/POST | `/api/usuarios` | ADMIN | Listar / crear usuarios |
| GET/PUT/DELETE | `/api/usuarios/{id}` | ADMIN | Detalle / editar / eliminar |

Credenciales de demostración:

| Email | Password | Rol |
|---|---|---|
| `admin@eventospro.cl` | `Admin123!` | ADMIN |
| `cliente@demo.cl` | `Cliente123!` | CLIENTE |
| `proveedor@eventospro.cl` | `Proveedor123!` | PROVEEDOR |

### Eventos (`eventos-service`)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET/POST | `/api/eventos` | Público (POST también público) | Listar / crear reserva |
| GET/PUT/DELETE | `/api/eventos/{id}` | GET público, resto ADMIN | Detalle / editar / anular |
| POST | `/api/eventos/{id}/siguiente-estado` | ADMIN | Avanza en el ciclo de estados |
| POST | `/api/eventos/disponibilidad` | Público | Consulta doble reserva |
| GET | `/api/eventos/salones` | Público | Catálogo de salones |
| GET | `/api/eventos/servicios` | Público | Catálogo de servicios adicionales |
| GET | `/api/proveedores` | ADMIN / PROVEEDOR | Asignaciones derivadas de los servicios |
| PUT | `/api/proveedores/{idAsignacion}/estado` | ADMIN / PROVEEDOR | Confirmar o rechazar |
| GET | `/api/reportes/eventos` | ADMIN | Ingresos, ocupación, conflictos y rendimiento |
| POST | `/api/reportes/eventos/reiniciar` | ADMIN | Restaura los datos de demostración |

### Tienda (`catalogo-service`)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET/POST | `/api/productos` | GET público, POST ADMIN | Listar / crear producto |
| GET/PUT/DELETE | `/api/productos/{id}` | GET público, resto ADMIN | Detalle / editar / eliminar |
| GET | `/api/productos/oferta` | Público | Productos en oferta |
| GET | `/api/productos/categoria/{categoria}` | Público | Filtrar por categoría |
| GET/POST | `/api/categorias` | GET público, POST ADMIN | Listar / crear categoría |
| GET/PUT/DELETE | `/api/categorias/{id}` | GET público, resto ADMIN | Detalle / editar / eliminar |
| GET/POST | `/api/ordenes` | GET ADMIN, POST público | Listar / crear orden |
| GET/PUT/DELETE | `/api/ordenes/{id}` | ADMIN | Detalle / editar / eliminar |
| GET | `/api/reportes/tienda` | ADMIN | Ventas e inventario |

## 4. Autenticación JWT y roles

1. El usuario envía `email` y `password` a `/api/auth/login`.
2. `usuarios-service` verifica la contraseña con BCrypt y emite:
   - **access token** HS256 con `sub=email`, `userId`, `roles` y expiración de 15 minutos;
   - **refresh token** aleatorio almacenado en H2 con expiración de 7 días.
3. El frontend guarda ambos tokens en `localStorage` y envía `Authorization: Bearer <access>` en
   cada petición protegida.
4. Cada microservicio valida el token de forma stateless, extrae los roles y aplica
   `@PreAuthorize` en los controladores.
5. Cuando el access token expira, `src/services/api.js` detecta el `401`, llama a
   `/api/auth/refresh`, guarda los nuevos tokens y reintenta la petición original una sola vez.
6. El refresh token se rota: el anterior queda revocado. Si es inválido, se cierra la sesión.

Roles: `ADMIN`, `CLIENTE`, `PROVEEDOR`. El panel `/admin/*` exige `ADMIN`; `/proveedores`
acepta `ADMIN` o `PROVEEDOR`. Las restricciones se aplican tanto en el backend como en
`RutaProtegida` (`src/App.jsx`).

## 5. Flujo de datos frontend → backend

- `src/services/api.js`: wrapper de `fetch` con `VITE_API_URL`, cabecera Bearer, refresh automático
  y errores uniformes (`ApiError`).
- `src/context/SesionContext.jsx`: login, registro, logout, refresco y estado del usuario.
- `src/context/EventosContext.jsx`: carga eventos/salones/servicios desde la API; todas las
  acciones (crear, avanzar estado, eliminar, cambiar estado de proveedor, reiniciar demo) son
  llamadas REST y actualizan el estado local con la respuesta del servidor.
- `src/context/TiendaContext.jsx`: carga productos/categorías de forma pública y órdenes/usuarios
  cuando hay sesión ADMIN; expone el CRUD de la tienda.
- Las páginas ya no importan `data/db.js` ni `services/storage.js`; esos archivos se eliminaron.

Ejemplo: al crear una reserva, `SolicitudReserva` valida en cliente, envía
`POST /api/eventos`, y el backend **recalcula el total**, valida capacidad y detecta doble
reserva (mismo salón + fecha, ignorando eventos Finalizado). El ID devuelto por el backend se
muestra al usuario.

## 6. Swagger

Cada servicio expone `/swagger-ui.html` y `/v3/api-docs` con el esquema `bearerAuth`.
El gateway muestra los tres documentos en un único selector:

- `http://localhost:8080/swagger-ui.html`
- Documentos: `http://localhost:8081/v3/api-docs`, `8082/v3/api-docs`, `8083/v3/api-docs`

## 7. Ejecución local

```bash
# Backend (4 terminales, desde EC2-BackEnd)
cd api-gateway && ./mvnw spring-boot:run
cd eventos-service/backend && ./mvnw spring-boot:run
cd usuarios-service && ./mvnw spring-boot:run
cd catalogo-service && ./mvnw spring-boot:run

# Frontend (desde EC2-FrontEnd/Fullstack-2-main)
cp .env.example .env   # Windows: copiar y editar VITE_API_URL
npm install
npm run dev
```

En Windows usa `mvnw.cmd` en lugar de `./mvnw`. Variable de entorno:
`VITE_API_URL=http://localhost:8080` (en EC2, la IP pública de la instancia backend).

## 8. Verificación

- `./mvnw.cmd -DskipTests package` en los cuatro proyectos Java.
- `npm run build`, `npm run lint` y `npm test` en el frontend.
- Flujo manual: login ADMIN → crear reserva → avanzar estado → ver reportes → confirmar
  proveedor → crear producto/categoría/orden → refrescar la página y comprobar que la sesión
  sigue activa.

## 9. Verificación realizada

Prueba de extremo a extremo con los cuatro procesos Java levantados y todas las peticiones
dirigidas al gateway (`http://localhost:8080`):

- Login ADMIN, `/auth/me` y `/api/usuarios` con Bearer token: OK.
- Refresh con rotación; reutilizar el refresh anterior devuelve 401: OK.
- Seeds: 4 eventos (EV-101 total 4.950.000), 5 salones, 4 servicios, 5 productos,
  4 categorías, 2 órdenes: OK.
- Crear evento recalcula el total y fuerza estado `Consultado`; doble reserva devuelve 400;
  avance de estado y confirmación de proveedor: OK.
- Reportes de eventos y tienda, reinicio de la demo (204): OK.
- Crear orden con total recalculado desde ítems: OK.
- Sin token → 401; CLIENTE en ruta ADMIN → 403: OK.
- Swagger UI del gateway con los tres documentos servidos por el propio gateway
  (`/v3/api-docs/eventos`, `/v3/api-docs/usuarios`, `/v3/api-docs/catalogo`): OK.
- Frontend: `npm run lint`, `npm run build` y `npm test -- --run` (11 tests): OK.

> **Nota H2:** con H2 2.5.252 no se puede combinar `AUTO_SERVER=TRUE` con
> `DB_CLOSE_ON_EXIT=FALSE`. Las URLs de los tres servicios usan solo
> `jdbc:h2:file:./data/<servicio>_db`; la carpeta `data` se crea automáticamente al arrancar.
