# Backend API REST — Sonido Vivo (EFT DSY1104)

**Asignatura:** Desarrollo Fullstack II (`DSY1104`) — Duoc UC | Examen Final Transversal (EFT)

API REST completa de la tienda **Sonido Vivo**, desarrollada con **Spring Boot**, **MySQL 8 en Docker** con persistencia real, **Flyway**, **Spring Security + JWT** y documentación interactiva en **Swagger UI**.

### Enlaces del proyecto y entregables EFT

- **Repositorio Frontend (React):** **https://github.com/benjav892/sonido-vivo-react**
- **URL Base API (EC2):** **http://34.232.163.85:8080/api**
- **Documentación Swagger UI (EC2):** **http://34.232.163.85:8080/api/swagger-ui.html**
- **Carpeta de documentación (Google Drive):** **https://drive.google.com/drive/folders/1DWg9AXXB8mmtMBFIYkqMC4ctOOw1t0hQ?usp=sharing**
- **Video de presentación EFT:** **https://drive.google.com/file/d/1NsTdt-j-d35m7FXR7r8FWSNlDKbMyvkH/view?usp=sharing**

## Integrantes
- Benjamin Vasquez (benjam.vasquezc@duocuc.cl)
- Camilo Vera (c.vera2@duocuc.cl)
- Sebastian Toro (se.torof@duocuc.cl)

## Caso
Sonido Vivo

## Descripción del caso
Sonido Vivo es una tienda dedicada a la venta de instrumentos musicales y equipos de sonido.
Este backend provee la capa de persistencia relacional en MySQL, autenticación con tokens JWT, control de acceso por roles (`Administrador`, `Vendedor`, `Cliente`), gestión de perfil propio, CRUD completo de usuarios y catálogo (categorías y productos con ajuste de stock e ítems críticos), reportes de ventas por período y estado, y el flujo transaccional de pedidos con validación atómica de stock (`409 Conflict`), seguimiento de despachos e historial filtrable por usuario.

## Estado del proyecto

| Módulo / Funcionalidad | Estado | Detalle técnico |
|---|---|---|
| Base de datos MySQL y migraciones | Implementado | Contenedor `mysql:8.0` con volumen persistente `mysql_data` y migraciones Flyway `V1`–`V8` (3 roles, 10 categorías, 51 productos iniciales y columnas de seguimiento/actualización de pedidos) |
| Autenticación y JWT | Implementado | Registro (`POST /v1/auth/register` con BCrypt y rol `Cliente` en servidor), login (`POST /v1/auth/login` con JWT `HS256`) y sesión vigente (`GET /v1/auth/me`) |
| Perfil propio | Implementado | `GET` y `PUT /v1/perfil`: el usuario consulta y edita solo su nombre, apellido y teléfono (el id sale del JWT; el rol y el correo no son modificables y se rechazan con `400`) |
| CRUD de usuarios | Implementado | `GET`, `GET /{id}`, `POST`, `PUT /{id}` y `DELETE /{id}` exclusivo de `Administrador` (impide auto-eliminación con `409`) |
| CRUD de categorías | Implementado | Lectura pública (`GET`); escritura (`POST`, `PUT`, `DELETE`) para `Administrador` y `Vendedor` con `409` por nombre duplicado o productos asociados |
| CRUD de productos y stock | Implementado | Lectura pública (`GET`, por `id`, por `codigo`, filtros de categoría y `criticos=true`); escritura y `PATCH /{id}/stock` para `Administrador` y `Vendedor` |
| Flujo de pedidos, seguimiento y regla `409` | Implementado | Creación transaccional con bloqueo pesimista, cálculo de precios en servidor, **`409 Conflict`** si supera stock, aislamiento por cliente (`403` ante pedidos o historiales ajenos), historial por usuario, código de seguimiento (`codigoSeguimiento`) y restitución de stock al cancelar |
| Reportes de ventas | Implementado | `GET /v1/reportes/ventas/periodo` (agrupado por día o mes, excluyendo cancelados) y `GET /v1/reportes/ventas/estado` para `Administrador` y `Vendedor` |
| Manejo global de errores, CORS y Swagger | Implementado | `GlobalExceptionHandler` (`{ mensaje, detalles }`), orígenes desde `CORS_ORIGINS` y OpenAPI/Swagger UI con `bearerAuth` |

## Endpoints principales

Todas las rutas se sirven bajo `server.servlet.context-path=/api`:

**Autenticación, Perfil y Usuarios**

| Método | Ruta | Acceso | Respuestas principales | Descripción |
|---|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Público | `201`, `400`, `409` | Registra un nuevo cliente (rol `Cliente` asignado por el servidor) |
| `POST` | `/api/v1/auth/login` | Público | `200`, `400`, `401` | Valida credenciales y emite `accessToken` JWT |
| `GET` | `/api/v1/auth/me` | Autenticado | `200`, `401` | Retorna los datos del usuario autenticado desde el JWT |
| `GET` | `/api/v1/perfil` | Autenticado | `200`, `401` | Consulta el perfil propio (el id se toma del JWT) |
| `PUT` | `/api/v1/perfil` | Autenticado | `200`, `400`, `401` | Edita nombre, apellido y teléfono propios; si se envía `rol`, `email` u otro campo, responde `400` |
| `GET` | `/api/v1/usuarios` | `Administrador` | `200`, `401`, `403` | Lista todos los usuarios registrados |
| `GET` | `/api/v1/usuarios/{id}` | `Administrador` | `200`, `401`, `403`, `404` | Consulta un usuario por su ID |
| `POST` | `/api/v1/usuarios` | `Administrador` | `201`, `400`, `401`, `403`, `409` | Crea un usuario asignando su rol |
| `PUT` | `/api/v1/usuarios/{id}` | `Administrador` | `200`, `400`, `401`, `403`, `404` | Actualiza datos personales y/o rol de un usuario |
| `DELETE` | `/api/v1/usuarios/{id}` | `Administrador` | `204`, `401`, `403`, `404`, `409` | Elimina un usuario por ID (`409` ante auto-eliminación) |

**Catálogo (Categorías y Productos)**

| Método | Ruta | Acceso | Respuestas principales | Descripción |
|---|---|---|---|---|
| `GET` | `/api/v1/categorias` | Público | `200` | Lista todas las categorías |
| `GET` | `/api/v1/categorias/{id}` | Público | `200`, `404` | Obtiene una categoría por ID |
| `POST` | `/api/v1/categorias` | `Administrador`, `Vendedor` | `201`, `400`, `401`, `403`, `409` | Crea una categoría (`409` si el nombre ya existe) |
| `PUT` | `/api/v1/categorias/{id}` | `Administrador`, `Vendedor` | `200`, `400`, `401`, `403`, `404`, `409` | Actualiza una categoría existente |
| `DELETE` | `/api/v1/categorias/{id}` | `Administrador`, `Vendedor` | `204`, `401`, `403`, `404`, `409` | Elimina una categoría (`409` si tiene productos asociados) |
| `GET` | `/api/v1/productos` | Público | `200` | Lista productos (filtros opcionales: `categoriaId`, `categoria`, `criticos=true`) |
| `GET` | `/api/v1/productos/{id}` | Público | `200`, `404` | Obtiene un producto por ID |
| `GET` | `/api/v1/productos/codigo/{codigo}` | Público | `200`, `404` | Obtiene un producto por código SKU |
| `POST` | `/api/v1/productos` | `Administrador`, `Vendedor` | `201`, `400`, `401`, `403`, `404`, `409` | Crea un producto (`409` si el código SKU ya existe) |
| `PUT` | `/api/v1/productos/{id}` | `Administrador`, `Vendedor` | `200`, `400`, `401`, `403`, `404`, `409` | Actualiza un producto existente |
| `PATCH` | `/api/v1/productos/{id}/stock` | `Administrador`, `Vendedor` | `200`, `400`, `401`, `403`, `404` | Actualiza directamente el stock disponible de un producto |
| `DELETE` | `/api/v1/productos/{id}` | `Administrador`, `Vendedor` | `204`, `401`, `403`, `404`, `409` | Elimina un producto (`409` si figura en pedidos registrados) |

**Pedidos (Flujo Principal, Seguimiento y Regla de Negocio `409`)**

| Método | Ruta | Acceso | Respuestas principales | Descripción |
|---|---|---|---|---|
| `POST` | `/api/v1/pedidos` | Autenticado | `201`, `400`, `401`, `404`, `409` | Crea un pedido descontando stock en transacción; devuelve **`409 Conflict`** si la cantidad supera el stock disponible |
| `GET` | `/api/v1/pedidos` | Autenticado | `200`, `400`, `401`, `403`, `404` | Lista pedidos con filtros opcionales `usuarioId` y `estado` (`Cliente` ve solo los suyos y recibe `403` si intenta filtrar otro usuario; `Vendedor` y `Administrador` ven todos) |
| `GET` | `/api/v1/pedidos/usuario/{usuarioId}` | Autenticado | `200`, `401`, `403`, `404` | Consulta el historial de pedidos de un usuario específico (`403` si un `Cliente` solicita otro ID) |
| `GET` | `/api/v1/pedidos/{id}` | Autenticado | `200`, `401`, `403`, `404` | Detalle y comprobante de un pedido (`403` si un `Cliente` consulta un pedido ajeno) |
| `PATCH` | `/api/v1/pedidos/{id}/estado` | `Administrador`, `Vendedor` | `200`, `400`, `401`, `403`, `404`, `409` | Cambia estado (`En preparación`, `Despachado`, `Entregado`, `Cancelado`), guarda o genera `codigoSeguimiento` (`SEG-XXXXXXXX`) al despachar, restituye stock al cancelar y devuelve `409` si ya estaba finalizado |

**Reportes de ventas**

| Método | Ruta | Acceso | Respuestas principales | Descripción |
|---|---|---|---|---|
| `GET` | `/api/v1/reportes/ventas/periodo` | `Administrador`, `Vendedor` | `200`, `400`, `401`, `403` | Pedidos y monto vendido por `dia` o `mes` (`desde`, `hasta` en `yyyy-MM-dd` y `agrupacion`); excluye pedidos `Cancelado`. Por defecto, los últimos 30 días |
| `GET` | `/api/v1/reportes/ventas/estado` | `Administrador`, `Vendedor` | `200`, `400`, `401`, `403` | Cantidad de pedidos y monto por estado (`En preparación`, `Despachado`, `Entregado`, `Cancelado`) en el rango `desde`–`hasta` |

## Estructura del proyecto

Arquitectura modular por dominio y capas dentro de `cl.duoc.sonidovivo_backend`: `auth/` (seguridad, JWT, perfil propio y usuarios), `catalogo/` (categorías y productos), `pedido/` (flujo de compra, seguimiento y regla `409`) y `reporte/` (ventas por período y estado), junto con entidades JPA en `model/`, repositorios en `repository/`, pruebas unitarias en `src/test/` y migraciones versionadas `V1`–`V8` en `resources/db/migration/`.

```
sonidovivo-react-backend/
├─ .mvn/
│  └─ wrapper/
│     └─ maven-wrapper.properties
├─ src/
│  ├─ main/
│  │  ├─ java/
│  │  │  └─ cl/
│  │  │     └─ duoc/
│  │  │        └─ sonidovivo_backend/
│  │  │           ├─ auth/
│  │  │           │  ├─ config/
│  │  │           │  │  ├─ DataSeeder.java
│  │  │           │  │  ├─ GlobalExceptionHandler.java
│  │  │           │  │  ├─ OpenApiConfig.java
│  │  │           │  │  └─ SecurityConfig.java
│  │  │           │  ├─ controller/
│  │  │           │  │  ├─ AuthController.java
│  │  │           │  │  ├─ PerfilController.java
│  │  │           │  │  └─ UsuarioController.java
│  │  │           │  ├─ dto/
│  │  │           │  │  ├─ AuthResponse.java
│  │  │           │  │  ├─ LoginRequest.java
│  │  │           │  │  ├─ PerfilUpdateRequest.java
│  │  │           │  │  ├─ RegistroRequest.java
│  │  │           │  │  ├─ UsuarioCreateRequest.java
│  │  │           │  │  ├─ UsuarioResponse.java
│  │  │           │  │  └─ UsuarioUpdateRequest.java
│  │  │           │  ├─ security/
│  │  │           │  │  ├─ JwtAuthenticationFilter.java
│  │  │           │  │  └─ JwtService.java
│  │  │           │  └─ service/
│  │  │           │     ├─ AuthService.java
│  │  │           │     └─ UsuarioService.java
│  │  │           ├─ catalogo/
│  │  │           │  ├─ controller/
│  │  │           │  │  ├─ CategoriaController.java
│  │  │           │  │  └─ ProductoController.java
│  │  │           │  ├─ dto/
│  │  │           │  │  ├─ CategoriaRequest.java
│  │  │           │  │  ├─ CategoriaResponse.java
│  │  │           │  │  ├─ ProductoRequest.java
│  │  │           │  │  ├─ ProductoResponse.java
│  │  │           │  │  └─ StockUpdateRequest.java
│  │  │           │  └─ service/
│  │  │           │     ├─ CategoriaService.java
│  │  │           │     └─ ProductoService.java
│  │  │           ├─ model/
│  │  │           │  ├─ Categoria.java
│  │  │           │  ├─ DetallePedido.java
│  │  │           │  ├─ Pedido.java
│  │  │           │  ├─ Producto.java
│  │  │           │  ├─ Rol.java
│  │  │           │  └─ Usuario.java
│  │  │           ├─ pedido/
│  │  │           │  ├─ controller/
│  │  │           │  │  └─ PedidoController.java
│  │  │           │  ├─ dto/
│  │  │           │  │  ├─ DetallePedidoResponse.java
│  │  │           │  │  ├─ PedidoCreateRequest.java
│  │  │           │  │  ├─ PedidoEstadoRequest.java
│  │  │           │  │  ├─ PedidoItemRequest.java
│  │  │           │  │  └─ PedidoResponse.java
│  │  │           │  └─ service/
│  │  │           │     └─ PedidoService.java
│  │  │           ├─ reporte/
│  │  │           │  ├─ controller/
│  │  │           │  │  └─ ReporteController.java
│  │  │           │  ├─ dto/
│  │  │           │  │  ├─ ReporteEstadoResponse.java
│  │  │           │  │  ├─ ReportePeriodoResponse.java
│  │  │           │  │  ├─ VentaEstadoItem.java
│  │  │           │  │  └─ VentaPeriodoItem.java
│  │  │           │  └─ service/
│  │  │           │     └─ ReporteService.java
│  │  │           ├─ repository/
│  │  │           │  ├─ CategoriaRepository.java
│  │  │           │  ├─ DetallePedidoRepository.java
│  │  │           │  ├─ PedidoRepository.java
│  │  │           │  ├─ ProductoRepository.java
│  │  │           │  ├─ RolRepository.java
│  │  │           │  ├─ UsuarioRepository.java
│  │  │           │  └─ VentaProyeccion.java
│  │  │           └─ SonidovivoBackendApplication.java
│  │  └─ resources/
│  │     ├─ db/
│  │     │  └─ migration/
│  │     │     ├─ V1__create_table_rol.sql
│  │     │     ├─ V2__create_table_usuario.sql
│  │     │     ├─ V3__insert_roles.sql
│  │     │     ├─ V4__create_table_categoria.sql
│  │     │     ├─ V5__create_table_producto.sql
│  │     │     ├─ V6__create_table_pedido_y_detalle.sql
│  │     │     ├─ V7__insert_catalogo_inicial.sql
│  │     │     └─ V8__add_seguimiento_to_pedido.sql
│  │     ├─ static/
│  │     ├─ templates/
│  │     └─ application.properties
│  └─ test/
│     └─ java/
│        └─ cl/
│           └─ duoc/
│              └─ sonidovivo_backend/
│                 ├─ auth/
│                 │  └─ AuthServicePerfilTest.java
│                 ├─ reporte/
│                 │  └─ ReporteServiceTest.java
│                 └─ SonidovivoBackendApplicationTests.java
├─ .env.example
├─ .gitattributes
├─ .gitignore
├─ compose.yaml
├─ HELP.md
├─ init-db.sql
├─ mvnw
├─ mvnw.cmd
├─ pom.xml
└─ README.md

```

### Diagrama de Secuencia: Autenticación JWT y Control de Acceso

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario (Frontend React)
    participant API as Backend Spring Boot
    participant SEC as JwtAuthenticationFilter
    participant DB as MySQL

    U->>API: POST /api/v1/auth/login (correo, password)
    API->>DB: Valida credenciales y rol
    DB-->>API: Usuario válido (ROL)
    API-->>U: 200 OK { accessToken (JWT) }

    Note over U,API: Consumo de endpoint protegido
    U->>API: GET /api/v1/pedidos (Authorization: Bearer <token>)
    API->>SEC: Valida firma, emisor, destinatario y expiración
    alt Token inválido o expirado
        SEC-->>U: 401 Unauthorized (Interceptor limpia sesión y redirige a /login)
    else Rol sin permisos para la ruta
        SEC-->>U: 403 Forbidden (Acceso denegado por rol)
    else Token y rol válidos
        SEC->>DB: Consulta registros autorizados
        DB-->>API: Datos solicitados
        API-->>U: 200 OK (JSON)
    end
```

### Diagrama de Estados: Ciclo de Vida de un Pedido

```mermaid
stateDiagram-v2
    [*] --> En_preparacion : Cliente confirma compra (POST /v1/pedidos - descuenta stock)
    En_preparacion --> Despachado : Vendedor / Admin despacha (registra o genera codigoSeguimiento)
    En_preparacion --> Entregado : Retiro en tienda completado
    En_preparacion --> Cancelado : Cancelación (restituye stock)
    Despachado --> Entregado : Recepción confirmada
    Despachado --> Cancelado : Cancelación (restituye stock)
    Entregado --> [*]
    Cancelado --> [*]
```

### Diagrama Entidad-Relación (MySQL + Flyway)

```mermaid
erDiagram
    ROL ||--o{ USUARIO : "tiene"
    CATEGORIA ||--o{ PRODUCTO : "clasifica"
    USUARIO ||--o{ PEDIDO : "realiza"
    PEDIDO ||--|{ DETALLE_PEDIDO : "contiene"
    PRODUCTO ||--o{ DETALLE_PEDIDO : "incluido_en"

    ROL {
        BIGINT id PK
        VARCHAR nombre_rol UK "Administrador | Vendedor | Cliente"
        VARCHAR descripcion
    }

    USUARIO {
        BIGINT id_usuario PK
        VARCHAR nombre
        VARCHAR apellido
        VARCHAR email UK
        VARCHAR password "Hash BCrypt"
        VARCHAR numero_telefono
        TIMESTAMP fecha_registro
        BIGINT id_rol FK
    }

    CATEGORIA {
        BIGINT id_categoria PK
        VARCHAR nombre UK
        VARCHAR imagen
        VARCHAR texto_alternativo
    }

    PRODUCTO {
        BIGINT id_producto PK
        VARCHAR codigo UK "SKU"
        VARCHAR nombre
        VARCHAR marca
        VARCHAR modelo
        VARCHAR descripcion_breve
        INT precio_clp
        INT stock
        INT stock_minimo
        VARCHAR imagen
        BIGINT id_categoria FK
    }

    PEDIDO {
        BIGINT id_pedido PK
        VARCHAR codigo_pedido UK
        BIGINT id_usuario FK
        TIMESTAMP fecha_creacion
        TIMESTAMP fecha_actualizacion
        VARCHAR estado "En preparación | Despachado | Entregado | Cancelado"
        VARCHAR tipo_despacho "retiro | despacho"
        VARCHAR direccion_despacho
        VARCHAR codigo_seguimiento
        INT total
    }

    DETALLE_PEDIDO {
        BIGINT id_detalle PK
        BIGINT id_pedido FK
        BIGINT id_producto FK
        INT cantidad
        INT precio_unitario
        INT subtotal
    }
```

## Tecnologías
- Java 21 + Spring Boot 4.1.2
- Spring WebMVC, Spring Data JPA y Spring Validation
- Spring Security (sesiones `STATELESS`, `BCryptPasswordEncoder`) + JJWT 0.13.0 (`HS256`)
- MySQL 8.0 en Docker Compose con volumen persistente (`mysql_data`)
- Flyway (migraciones versionadas `V1`–`V8`)
- Springdoc OpenAPI 3 / Swagger UI 3.0.3
- JUnit 5 / Mockito (pruebas de servicios en `src/test/`)
- Lombok

## Seguridad y decisiones técnicas
- **Persistencia real sin exponer la base de datos:** MySQL corre en la misma instancia EC2 mediante `compose.yaml` con volumen `mysql_data` y política `restart: unless-stopped`. El puerto `3306` está enlazado únicamente a `127.0.0.1` y cerrado en el Security Group de AWS.
- **Sin credenciales en Git:** `DB_PASS`, `JWT_SECRET`, `CORS_ORIGINS` y las contraseñas de `DataSeeder` (`SEED_*_PASS`) se cargan desde un archivo `.env` local excluido en `.gitignore` (`spring.config.import=optional:file:.env[.properties]`).
- **Integridad de negocio en pedidos (`409 Conflict`):** `PedidoService.crear` lee el propietario desde el JWT (`Authentication`), calcula precios y totales en el servidor, consolida cantidades por producto y bloquea cada fila con `@Lock(LockModeType.PESSIMISTIC_WRITE)` en una transacción `@Transactional`. Si algún producto no cuenta con stock suficiente, retorna `409 Conflict` y revierte toda la operación.
- **Aislamiento de datos entre clientes:** `GET /api/v1/pedidos` filtra automáticamente por el usuario del token cuando el rol es `Cliente`, y tanto `GET /api/v1/pedidos/{id}` como `GET /api/v1/pedidos/usuario/{usuarioId}` devuelven `403 Forbidden` ante intentos de acceso horizontal (`IDOR`).
- **Edición segura de perfil propio:** `PUT /api/v1/perfil` toma el identificador exclusivamente desde el JWT y rechaza campos no permitidos (`rol`, `email`) con `400 Bad Request`.

## Cómo ejecutar el proyecto

### 1. Requisitos previos en EC2 (Ubuntu)
- Java 21 (JDK)
- Docker y Docker Compose v2 (`docker.io`, `docker-compose-v2`)
- Security Group de EC2: abrir puertos de entrada `22` (SSH) y `8080` (TCP). **No abrir el puerto `3306`.**

### 2. Configurar variables de entorno
Copia `.env.example` a `.env` en la raíz del proyecto:

```bash
cp .env.example .env
```

Completa `DB_PASS`, `JWT_SECRET` (mínimo 32 caracteres), las contraseñas de demostración y los orígenes permitidos en `CORS_ORIGINS`:

```env
DB_HOST=localhost
DB_PORT=3306
DB_NAME=sonidovivo
DB_USER=root
DB_PASS=
JWT_SECRET=
CORS_ORIGINS=http://localhost:5173,[http://34.232.163.85](http://34.232.163.85),[http://34.232.163.85:5173](http://34.232.163.85:5173)
SEED_ADMIN_PASS=
SEED_VENDEDOR_PASS=
SEED_CLIENTE_PASS=
```

### 3. Levantar base de datos, ejecutar pruebas y arrancar la aplicación

```bash
# Levantar MySQL 8 con volumen persistente en segundo plano
docker compose up -d

# Verificar que el contenedor sonidovivo-mysql esté activo
docker ps

# Dar permisos al wrapper de Maven (solo la primera vez)
chmod +x mvnw

# Ejecutar pruebas unitarias del backend (AuthServicePerfilTest, ReporteServiceTest)
./mvnw test

# Iniciar Spring Boot (aplica migraciones Flyway V1-V8 automáticamente)
./mvnw spring-boot:run
```

Una vez iniciado Tomcat en el puerto `8080`, abre Swagger UI en:

```text
[http://34.232.163.85:8080/api/swagger-ui.html](http://34.232.163.85:8080/api/swagger-ui.html)
```

**Cuentas ficticias de prueba (insertadas por `DataSeeder` desde `.env` si no existen):**

| Correo | Rol | Alcance en el sistema |
|---|---|---|
| `admin@duoc.cl` | Administrador | Gestión total de usuarios, categorías, productos, stock, pedidos y reportes |
| `vendedor@duoc.cl` | Vendedor | Consulta de catálogo, ajuste de stock (`PATCH /v1/productos/{id}/stock`), gestión de pedidos y reportes |
| `cliente@gmail.com` | Cliente | Edición de perfil propio, compra en tienda, consulta de comprobantes y seguimiento en su historial |

> Nota: La instancia EC2 cuenta con Elastic IP fija (`34.232.163.85`). Si se cambia el puerto o dominio desde el cual se sirve el frontend, actualiza `CORS_ORIGINS` en `.env` y reinicia Spring Boot.

## Bitácora de problemas

| # | Problema | Causa | Solución | Lección |
|---|---|---|---|---|
| 1 | Flyway fallaba al arrancar y dos usuarios no podían compartir nombre ni apellido | Dos migraciones usaban el prefijo `V1__` y `usuario` tenía `UNIQUE` en `nombre` y `apellido` | Se versionaron las migraciones (`V1`–`V8`), dejando `UNIQUE` solo en `email` | Cada migración de Flyway debe ser única e inmutable una vez aplicada |
| 2 | Spring Boot no tomaba las variables de `.env` al ejecutar `./mvnw spring-boot:run` | Spring Boot no importa archivos `.env` por defecto | Se agregó `spring.config.import=optional:file:.env[.properties]` en `application.properties` | Configurar explícitamente la carga de variables externas |
| 3 | Los endpoints protegidos en Swagger devolvían `401` tras usar Authorize | Faltaba `@SecurityRequirement(name = "bearerAuth")` en los controladores | Se agregó la anotación en los controladores protegidos | Registrar el esquema en `OpenApiConfig` requiere referenciarlo en cada controlador protegido |
| 4 | Los commits hechos desde EC2 figuraban a nombre de `Ubuntu` | Git en la instancia no tenía configurados `user.name` ni `user.email` | Se configuró la identidad global de Git por integrante en cada EC2 | Verificar `git config` antes de crear commits en una instancia nueva |

## Límites conocidos y mejoras
- En el entorno académico el puerto `8080` se expone directamente sobre HTTP; en producción se desplegaría detrás de un proxy inverso con TLS/HTTPS.
- `PUT /api/v1/usuarios/{id}` actualiza datos personales y rol; no incluye cambio de correo ni restablecimiento de contraseña desde el panel administrador.
- No se implementó renovación automática de tokens (`refresh token`); al expirar el JWT (`1 hora`) el usuario debe volver a iniciar sesión.

## Material complementario
Carpeta de Drive con documentos del semestre (ERS, Manual de Usuario, Informe de Pruebas y evidencias EFT):

https://drive.google.com/drive/folders/1DWg9AXXB8mmtMBFIYkqMC4ctOOw1t0hQ?usp=sharing