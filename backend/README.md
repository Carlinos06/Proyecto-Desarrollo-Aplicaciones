# Corpaliv Backend

Backend REST de CorpalivApp construido como proyecto Maven multi-modulo con **cuatro microservicios de negocio**, un **API Gateway** y una libreria compartida. La autenticacion usa **JWT RS256** con roles, refresh tokens con rotacion y recuperacion de contrasena. Los datos se almacenan en **MySQL**, con una base independiente por servicio.

Documentacion relacionada: `../README.md` (raiz del repositorio), `COMO_INICIAR.md` (arranque paso a paso) y `../app-android/README.md` (app Android).

## 1. Arquitectura

```text
App Android / Cliente web
          |
          v
   API Gateway :9090
   valida JWT, CORS y rutas
          |
          +--> ms-auth :9094 --------> bd_corpaliv_auth
          +--> ms-contenidos :9091 --> bd_corpaliv_contenidos
          +--> ms-vinculacion :9092 -> bd_corpaliv_vinculacion
          +--> ms-donaciones :9093 --> bd_corpaliv_donaciones
```

- **4 microservicios de negocio**: `ms-auth`, `ms-contenidos`, `ms-vinculacion`, `ms-donaciones`.
- **api-gateway**: infraestructura de entrada, no se cuenta como microservicio de negocio.
- **common**: libreria compartida de JWT, errores y validacion de RUT; no es un microservicio.

## 2. Tecnologias

- Java 21
- Spring Boot 3.4.4
- Spring Cloud Gateway 2024.0.1
- Spring Security OAuth2 Resource Server
- Spring Data JPA / Hibernate
- MySQL 8.4
- Docker y Docker Compose
- JUnit 5, MockMvc y H2 para pruebas
- Maven Wrapper incluido

## 3. Funcionalidades

### Autenticacion y usuarios (`ms-auth`)

- Registro, login, perfil (`/auth/me`) y cambio de contrasena.
- Recuperacion de contrasena con token de un solo uso y expiracion de 30 minutos.
- Access token JWT de 15 minutos firmado con RSA y publicado por JWKS.
- Refresh token opaco de 7 dias, almacenado como hash SHA-256.
- Rotacion de refresh token, deteccion de reutilizacion y revocacion de la familia completa.
- Logout con revocacion del refresh token.
- Roles `USER`, `GESTOR` y `ADMIN`.
- Administracion de usuarios: listar, cambiar rol y activar/desactivar cuentas.
- Seed de usuarios demo configurable.

### Contenidos (`ms-contenidos`)

- Consulta publica de inicio, categorias, programas, historias, indicadores y productos/servicios.
- CRUD administrativo de todos los contenidos, restringido a `ADMIN`.
- Solo se exponen publicamente programas e historias publicadas y autorizadas.
- Datos demo de programas, historias, indicadores y catalogo.

### Vinculacion (`ms-vinculacion`)

- Tipos de colaboracion publicos.
- Solicitudes autenticadas de donacion, alianza RSE, voluntariado, compra, capacitacion u otro.
- Cada usuario ve sus propias solicitudes; `GESTOR`, `AUDITOR` y `ADMIN` ven todas.
- Cambio de estado con reglas de transicion e historial de cambios (`GESTOR` y `ADMIN`).
- Eliminacion de solicitudes solo para `ADMIN`.

### Donaciones (`ms-donaciones`)

- Registro de donaciones autenticadas con validacion de RUT chileno.
- Checkout simulado con `externalId` y URL de pago.
- Consulta de donaciones propias; `GESTOR`, `AUDITOR` y `ADMIN` ven todas y obtienen resumen.
- Webhook firmado con HMAC-SHA256, control de timestamp e idempotencia por `eventId`.
- Simulacion de pago para `ADMIN` (util para pruebas sin pasarela real).

## 4. Seguridad

- Firma **RS256**; la clave privada queda en `ms-auth` y los demas servicios validan contra `http://ms-auth:9094/.well-known/jwks.json` (o `http://localhost:9094` en local).
- Validacion de `issuer` y `audience` en gateway y microservicios.
- Access token: 15 minutos.
- Refresh token: 7 dias, opaco, con rotacion y deteccion de reutilizacion.
- Contrasenas con BCrypt (strength 12).
- Recuperacion de contrasena: token aleatorio de 48 bytes, hash SHA-256, uso unico y expiracion de 30 minutos.
- Webhook de donaciones: `sha256=HMAC_SHA256(secreto, timestamp + "." + cuerpoCrudo)`, tolerancia de 300 segundos.
- Endpoints publicos: registro, login, refresh, logout, recuperacion, JWKS y lectura de contenidos/tipos.
- El resto de endpoints requiere JWT; las reglas de rol se aplican en el gateway y en cada servicio.
- CORS cerrado por defecto: solo se habilitan los origenes listados en `CORS_ALLOWED_ORIGINS`.
- `REQUIRE_HTTPS=true` redirige con `308` las peticiones HTTP (util detras de un proxy que envia `X-Forwarded-Proto`).
- `docker compose` exige `MYSQL_ROOT_PASSWORD` y `DONACIONES_WEBHOOK_SECRET`; no hay secretos por defecto en el repositorio.
- El seed demo viene desactivado (`SEED_DEMO_DATA=false`) y `EXPOSE_RESET_TOKEN=false` por defecto.

### Roles

| Rol | Alcance |
| --- | --- |
| `USER` | Crea y consulta sus propias solicitudes y donaciones; edita su perfil. |
| `GESTOR` | Ademas, lista todas las solicitudes, las filtra y cambia su estado; consulta donaciones y resumen. |
| `AUDITOR` | Solo lectura: consulta todas las solicitudes, su historial, donaciones y resumen. No puede modificar ni eliminar. |
| `ADMIN` | Administra contenidos, usuarios, roles y donaciones; puede simular pagos y eliminar solicitudes. |

## 5. Estructura del proyecto

```text
corpaliv-backend/
  pom.xml                    Proyecto padre Maven
  common/                    Libreria compartida
  api-gateway/               Gateway :9090
  ms-auth/                   Autenticacion :9094
  ms-contenidos/             Contenidos :9091
  ms-vinculacion/            Vinculacion :9092
  ms-donaciones/             Donaciones :9093
  docker/mysql/init.sql      Creacion de las 4 bases
  docker-compose.yml         MySQL + servicios + gateway
  Dockerfile                 Build multi-stage reutilizable
  .env.example               Variables de entorno de demo
  .vscode/                   Tareas y configuraciones de depuracion
```

## 6. Inicio rapido con Docker Compose

Requisitos: Docker Desktop en ejecucion.

```powershell
Copy-Item .env.example .env
docker compose up --build -d
docker compose ps
```

Servicios disponibles:

| Servicio | URL |
| --- | --- |
| API Gateway | http://localhost:9090 |
| Auth | http://localhost:9094 |
| Contenidos | http://localhost:9091 |
| Vinculacion | http://localhost:9092 |
| Donaciones | http://localhost:9093 |
| MySQL desde el host | localhost:3307 |

MySQL se publica en `3307` para no chocar con una instalacion local/XAMPP. Los contenedores se conectan internamente al puerto `3306`.

Ver logs:

```powershell
docker compose logs -f ms-auth
docker compose logs -f api-gateway
```

Detener sin borrar datos:

```powershell
docker compose down
```

Detener y borrar la base de datos:

```powershell
docker compose down -v
```

## 7. Ejecucion manual desde VS Code

Requisitos: JDK 21, MySQL 8 y las extensiones recomendadas del proyecto.

1. Abrir la carpeta `corpaliv-backend` en VS Code.
2. Crear las bases de datos ejecutando `docker/mysql/init.sql`, o dejar que cada servicio las cree con `createDatabaseIfNotExist=true`.
3. Iniciar `ms-auth` con la configuracion de depuracion incluida.
4. Iniciar `ms-contenidos`, `ms-vinculacion` y `ms-donaciones`.
5. Iniciar `api-gateway`.
6. Probar `http://localhost:9090/actuator/health`.

Las configuraciones de `.vscode/launch.json` usan MySQL en `localhost:3307` y la contrasena demo `corpaliv_root_demo_2026`. Si usas MySQL en `3306` o credenciales distintas, ajusta las variables de entorno.

Compilar y probar desde la raiz:

```powershell
.\mvnw.cmd test
.\mvnw.cmd -DskipTests package
```

## 8. Usuarios demo

Se crean al iniciar `ms-auth` cuando `SEED_DEMO_DATA=true`.

| Rol | Correo | Contrasena |
| --- | --- | --- |
| `ADMIN` | `admin@corpaliv.cl` | `Admin1234!` |
| `GESTOR` | `gestor@corpaliv.cl` | `Gestor1234!` |
| `AUDITOR` | `auditor@corpaliv.cl` | `Auditor1234!` |
| `USER` | `usuario@corpaliv.cl` | `Usuario1234!` |

Las contrasenas se definen en `.env` (`ADMIN_PASSWORD`, `GESTOR_PASSWORD`, `AUDITOR_PASSWORD`, `DEMO_USER_PASSWORD`); los valores de la tabla son los del `.env.example`. `DemoSeeder` omite cualquier usuario cuyo correo o contrasena este vacio. En un entorno real hay que cambiar estas credenciales y mantener `SEED_DEMO_DATA=false`.

## 9. Endpoints principales

> Para probarlos con Postman (incluida la asignación de roles a usuarios) usa la colección `backend/postman/Corpaliv.postman_collection.json` y la guía `backend/POSTMAN.md`.

### Auth

| Metodo | Ruta | Acceso |
| --- | --- | --- |
| `POST` | `/auth/register` | Publico |
| `POST` | `/auth/login` | Publico |
| `POST` | `/auth/refresh` | Publico |
| `POST` | `/auth/logout` | Publico |
| `POST` | `/auth/forgot-password` | Publico |
| `POST` | `/auth/reset-password` | Publico |
| `GET` | `/auth/me` | Autenticado |
| `PUT` | `/auth/me` | Autenticado |
| `PUT` | `/auth/me/password` | Autenticado |
| `GET` | `/auth/usuarios` | `ADMIN` |
| `PATCH` | `/auth/usuarios/{id}/rol` | `ADMIN` |
| `PATCH` | `/auth/usuarios/{id}/activo` | `ADMIN` |
| `GET` | `/.well-known/jwks.json` | Publico |

### Contenidos

| Metodo | Ruta | Acceso |
| --- | --- | --- |
| `GET` | `/contenidos/public/inicio` | Publico |
| `GET` | `/contenidos/public/categorias` | Publico |
| `GET` | `/contenidos/public/programas` | Publico |
| `GET` | `/contenidos/public/programas/{id}` | Publico |
| `GET` | `/contenidos/public/historias` | Publico |
| `GET` | `/contenidos/public/historias/{id}` | Publico |
| `GET` | `/contenidos/public/indicadores` | Publico |
| `GET` | `/contenidos/public/productos` | Publico |
| `GET` | `/contenidos/public/productos/{id}` | Publico |
| `GET/POST/PUT/DELETE` | `/contenidos/admin/**` | `ADMIN` |

### Vinculacion

| Metodo | Ruta | Acceso |
| --- | --- | --- |
| `GET` | `/vinculaciones/tipos` | Publico |
| `POST` | `/vinculaciones/solicitudes` | Autenticado |
| `GET` | `/vinculaciones/solicitudes/mis` | Autenticado |
| `GET` | `/vinculaciones/solicitudes` | `GESTOR` / `AUDITOR` / `ADMIN` |
| `GET` | `/vinculaciones/solicitudes/{id}` | Dueno o staff (incluye `AUDITOR`) |
| `GET` | `/vinculaciones/solicitudes/{id}/historial` | Dueno o staff (incluye `AUDITOR`) |
| `PATCH` | `/vinculaciones/solicitudes/{id}/estado` | `GESTOR` / `ADMIN` |
| `DELETE` | `/vinculaciones/solicitudes/{id}` | `ADMIN` |

### Donaciones

| Metodo | Ruta | Acceso |
| --- | --- | --- |
| `POST` | `/donaciones` | Autenticado |
| `GET` | `/donaciones/mis` | Autenticado |
| `GET` | `/donaciones` | `GESTOR` / `AUDITOR` / `ADMIN` |
| `GET` | `/donaciones/resumen` | `GESTOR` / `AUDITOR` / `ADMIN` |
| `GET` | `/donaciones/{id}` | Dueno o staff (incluye `AUDITOR`) |
| `POST` | `/donaciones/{id}/simular-pago` | `ADMIN` |
| `POST` | `/donaciones/webhook` | Publico con firma HMAC |

## 10. Ejemplos de uso

Tambien puedes abrir `api-ejemplos.http` en VS Code con la extension REST Client y ejecutar las peticiones directamente contra el gateway.

### Login y consulta de perfil

```powershell
$login = Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/auth/login `
  -ContentType 'application/json' `
  -Body '{"email":"admin@corpaliv.cl","password":"Admin1234!"}'

$token = $login.accessToken

Invoke-RestMethod -Uri http://localhost:9090/auth/me `
  -Headers @{ Authorization = "Bearer $token" }
```

### Contenido publico

```powershell
Invoke-RestMethod http://localhost:9090/contenidos/public/inicio
Invoke-RestMethod http://localhost:9090/contenidos/public/programas
```

### Crear una solicitud de vinculacion

```powershell
$login = Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/auth/login `
  -ContentType 'application/json' `
  -Body '{"email":"usuario@corpaliv.cl","password":"Usuario1234!"}'

Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/vinculaciones/solicitudes `
  -Headers @{ Authorization = "Bearer $($login.accessToken)" } `
  -ContentType 'application/json' `
  -Body '{
    "nombreContacto": "Maria Demo",
    "organizacion": "Empresa Demo",
    "email": "maria@example.com",
    "telefono": "912345678",
    "tipoColaboracionId": 1,
    "mensaje": "Quiero colaborar con un voluntariado.",
    "aceptaPrivacidad": true
  }'
```

### Crear una donacion y simular el pago

```powershell
$login = Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/auth/login `
  -ContentType 'application/json' `
  -Body '{"email":"usuario@corpaliv.cl","password":"Usuario1234!"}'

$donacion = Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/donaciones `
  -Headers @{ Authorization = "Bearer $($login.accessToken)" } `
  -ContentType 'application/json' `
  -Body '{
    "nombreDonante": "Donante Demo",
    "email": "donante@example.com",
    "rut": "11111111-1",
    "monto": 10000,
    "medioPago": "TRANSBANK",
    "mensaje": "Aporte de prueba",
    "aceptaTerminos": true
  }'

$donacion

# Con un token ADMIN:
$admin = Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/auth/login `
  -ContentType 'application/json' `
  -Body '{"email":"admin@corpaliv.cl","password":"Admin1234!"}'

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:9090/donaciones/$($donacion.id)/simular-pago" `
  -Headers @{ Authorization = "Bearer $($admin.accessToken)" }
```

### Webhook firmado

La firma se calcula sobre `timestamp + "." + cuerpoCrudo`, usando el secreto `DONACIONES_WEBHOOK_SECRET` (demo: `corpaliv_webhook_demo_2026`).

```powershell
$timestamp = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds().ToString()
$externalId = $donacion.externalId
$body = '{"eventId":"evt-demo-1","externalId":"' + $externalId + '","estado":"PAGADA","monto":10000}'

$hmac = [System.Security.Cryptography.HMACSHA256]::new(
  [Text.Encoding]::UTF8.GetBytes('corpaliv_webhook_demo_2026'))
$bytes = $hmac.ComputeHash([Text.Encoding]::UTF8.GetBytes("$timestamp.$body"))
$signature = 'sha256=' + ([BitConverter]::ToString($bytes).Replace('-', '').ToLowerInvariant())

Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/donaciones/webhook `
  -ContentType 'application/json' `
  -Headers @{
    'X-Corpaliv-Signature' = $signature
    'X-Corpaliv-Timestamp' = $timestamp
  } `
  -Body $body
```

El webhook es idempotente por `eventId`; solo aplica estados finales (`PAGADA`, `RECHAZADA`, `CANCELADA`) y valida que el monto coincida con la donacion.

## 11. Recuperacion de contrasena

En demo, el token puede obtenerse de dos formas:

1. Revisar el log de `ms-auth`:

   ```powershell
   docker compose logs ms-auth | Select-String "Token de recuperacion"
   ```

2. Habilitar `EXPOSE_RESET_TOKEN=true` en `.env` y reiniciar `ms-auth`. La respuesta de `/auth/forgot-password` incluira `resetToken`.

Luego:

```powershell
Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/auth/reset-password `
  -ContentType 'application/json' `
  -Body '{"token":"TOKEN_OBTENIDO","password":"NuevaClave456"}'
```

En produccion `EXPOSE_RESET_TOKEN` debe quedar en `false` y el envio debe hacerse por correo. El punto de integracion es `PasswordResetNotifier`.

## 12. Pruebas

```powershell
.\mvnw.cmd test
```

Las pruebas usan H2 en modo MySQL y levantan el contexto de cada servicio. La suite actual tiene **23 pruebas de integracion**. Cubren, entre otros:

- Registro, login, perfil, refresh con rotacion/reutilizacion y recuperacion de contrasena.
- Contenidos publicos y escritura solo con `ADMIN`.
- Solicitudes, permisos por propietario/rol y cambios de estado.
- Donaciones, webhook firmado, firma invalida y listado restringido.

Para empaquetar:

```powershell
.\mvnw.cmd -DskipTests package
```

## 13. Variables configurables

| Variable | Uso |
| --- | --- |
| `MYSQL_ROOT_PASSWORD` | **Obligatoria** para `docker compose` (sin valor por defecto). |
| `MYSQL_PORT` | Puerto de MySQL en el host (default `3307`). |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Conexion JDBC de cada servicio. |
| `JWT_ISSUER`, `JWT_AUDIENCE` | Emisor y audiencia de los JWT. |
| `JWKS_URI` | URL del JWKS usada para validar tokens. |
| `SEED_DEMO_DATA` | Crea datos demo al iniciar (default `false`). |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Credenciales demo del administrador (vacio = no se crea). |
| `GESTOR_EMAIL`, `GESTOR_PASSWORD` | Credenciales demo del gestor. |
| `AUDITOR_EMAIL`, `AUDITOR_PASSWORD` | Credenciales demo del auditor (solo lectura). |
| `DEMO_USER_EMAIL`, `DEMO_USER_PASSWORD` | Credenciales demo del usuario. |
| `DONACIONES_WEBHOOK_SECRET` | **Obligatoria** para `docker compose`; secreto HMAC del webhook. |
| `CHECKOUT_BASE_URL` | URL base del checkout simulado. |
| `CORS_ALLOWED_ORIGINS` | Origenes permitidos por el gateway (default vacio: sin CORS cruzado). |
| `EXPOSE_RESET_TOKEN` | Devuelve el token de recuperacion en la respuesta (solo demo, default `false`). |
| `REQUIRE_HTTPS` | Redirige con `308` a HTTPS cuando la peticion llega por HTTP (default `false`). |

## 14. Consideraciones y alcance

- El checkout de donaciones es simulado; la pasarela real queda como punto de integracion.
- El envio de correo de recuperacion es un notificador de demostracion que escribe en el log. En produccion debe conectarse un proveedor de correo.
- Las claves RSA se generan al iniciar `ms-auth`. Si `ms-auth` se reinicia, los tokens emitidos antes dejan de ser validos; hay que iniciar sesion nuevamente. Para produccion conviene cargar la clave desde un keystore o secreto persistente.
- El seed y las credenciales demo deben desactivarse en produccion.
- No se incluye Swagger/OpenAPI para mantener el alcance del proyecto. Los ejemplos de este README permiten probar la API desde PowerShell o VS Code.

## 15. Integracion con la app Android

La app consume estos endpoints a traves del gateway en `http://IP_DEL_PC:9090/`.

| Servicio | Consumido por la app | Detalle |
| --- | --- | --- |
| `ms-auth` | Si | Registro, login, refresh automatico ante `401`, logout, perfil y recuperacion de contrasena. |
| `ms-vinculacion` | Si | Tipos, crear/listar solicitudes, ver todas (staff), cambiar estado (`GESTOR`/`ADMIN`) y eliminar (`ADMIN`). |
| `ms-donaciones` | Si | Crear donacion desde el formulario con confirmacion del ID. |
| `ms-contenidos` | Si | Programas, productos, historias e indicadores desde `/contenidos/public/inicio`, con estados de carga/error/vacio. |

La app muestra el rol del usuario y oculta las acciones de gestion a `USER`; `AUDITOR` ve la lista en modo solo lectura. El backend sigue siendo la autoridad final y responde `403` cuando corresponde. El detalle esta en `app-android/README.md` y en `MANUAL_USUARIO.md`.

Si el emulador no alcanza `localhost`, usa `http://10.0.2.2:9090/`; si es un telefono fisico, usa la IP del PC en la red local y abre el puerto `9090` en el firewall.
