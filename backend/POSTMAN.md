# Postman — rutas del backend Corpaliv

Guía para probar la API con Postman (o cualquier cliente HTTP) y, en especial, para **crear usuarios y asignarles rol** sin pasar por la app.

Archivo listo para importar: `backend/postman/Corpaliv.postman_collection.json` (56 peticiones, 6 carpetas).

---

## 1. Importar la colección

1. Abre Postman → **Import** → **File** → elige `backend/postman/Corpaliv.postman_collection.json`.
2. Verás la colección **Corpaliv API** con las carpetas:
   - `1. Auth`
   - `2. Usuarios y roles (ADMIN)`
   - `3. Vinculaciones`
   - `4. Donaciones`
   - `5. Contenidos publicos`
   - `6. Contenidos admin (ADMIN)`
3. Arriba a la derecha elige la colección y revisa sus **Variables**.
4. Levanta el backend (`docker compose up -d`) y comprueba `http://localhost:9090/actuator/health`.

---

## 2. Variables de la colección

Se editan en la pestaña **Variables** de la colección:

| Variable | Valor por defecto | Para qué |
|---|---|---|
| `baseUrl` | `http://localhost:9090` | Gateway. Desde un teléfono usa `http://TU_IP:9090`. |
| `accessToken` | *(vacío)* | Lo llena automáticamente el request **Login**. |
| `refreshToken` | *(vacío)* | También lo llena **Login**. |
| `idUsuario` | `5` | Id del usuario al que le cambiarás el rol. |
| `idSolicitud` | `1` | Id de la solicitud para ver/editar/eliminar. |
| `idDonacion` | `1` | Id de la donación. |
| `idContenido` | `1` | Id del programa/historia/producto a actualizar o borrar. |

> **Importante:** ejecuta siempre **1. Auth → Login** primero. Su script guarda los tokens en las variables y desde ahí el resto de requests añade `Authorization: Bearer {{accessToken}}` solo. Si cambias de rol o cierras sesión, vuelve a hacer Login.

---

## 3. Crear un usuario y darle un rol (paso a paso en Postman)

### Paso 1 — Crear la cuenta (queda como `USER`)

`1. Auth → Registrar usuario (queda USER)`

```json
{
  "nombre": "Persona Prueba",
  "email": "persona.prueba@corpaliv.cl",
  "telefono": "+56912345678",
  "fechaNacimiento": "01/01/1995",
  "notificaciones": true,
  "password": "Prueba1234!",
  "aceptaTerminos": true
}
```

Reglas: nombre 3–120 caracteres, correo válido, fecha `dd/MM/yyyy`, contraseña de 8–72 con mayúscula, minúscula y número, `aceptaTerminos: true`.

### Paso 2 — Entrar como ADMIN

`1. Auth → Login`, con:

```json
{ "email": "admin@corpaliv.cl", "password": "Admin1234!" }
```

Al enviarlo, el script guarda `accessToken` y `refreshToken` en las variables de la colección.

### Paso 3 — Buscar el id del usuario

`2. Usuarios y roles (ADMIN) → Listar usuarios` (`GET /auth/usuarios`)

Respuesta (ejemplo):

```json
[
  { "id": 5, "nombre": "Persona Prueba", "email": "persona.prueba@corpaliv.cl",
    "rol": "USER", "activo": true }
]
```

Copia el `id` y pégalo en la variable `idUsuario`.

### Paso 4 — Cambiar el rol

`2. Usuarios y roles (ADMIN) → Cambiar rol de un usuario`

`PATCH {{baseUrl}}/auth/usuarios/{{idUsuario}}/rol`

```json
{ "rol": "GESTOR" }
```

Valores permitidos: `USER`, `GESTOR`, `AUDITOR`, `ADMIN`.

Respuesta: el usuario con el rol nuevo. El backend **revoca sus refresh tokens**: la persona debe cerrar sesión y volver a entrar en la app para ver el rol nuevo.

### Opcional — Desactivar o reactivar

`PATCH /auth/usuarios/{{idUsuario}}/activo`

```json
{ "activo": false }
```

Un usuario desactivado no puede iniciar sesión. Para volver a habilitarlo, envía `{ "activo": true }`.

### Reglas que el backend no deja romper

| Intento | Respuesta |
|---|---|
| Un ADMIN se quita su propio rol | `400` — “No puedes quitarte tu propio rol de administrador.” |
| Un ADMIN se desactiva a sí mismo | `400` — “No puedes desactivar tu propia cuenta.” |
| Quitar el último ADMIN activo | `409` — “Debe existir al menos un administrador activo.” |
| Usar estos endpoints con rol distinto de ADMIN | `403` |
| Llamar sin token | `401` |

> Para crear varios usuarios con rol, repite: **Registrar** (con otro correo) → **Listar** → **Cambiar rol**.

---

## 4. Rutas completas

Base: `{{baseUrl}}` = `http://localhost:9090`. Todas parten del gateway; no llames directo a los puertos 9091–9094.

### 4.1 Auth (`/auth`)

| Método | Ruta | Quién | Cuerpo / notas |
|---|---|---|---|
| `POST` | `/auth/register` | Público | `nombre`, `email`, `telefono`, `fechaNacimiento`, `notificaciones`, `password`, `aceptaTerminos`. Crea con rol `USER`. |
| `POST` | `/auth/login` | Público | `email`, `password`. Devuelve `accessToken`, `refreshToken`, `expiresIn`, `usuario`. |
| `POST` | `/auth/refresh` | Público | `refreshToken`. |
| `POST` | `/auth/logout` | Público | `refreshToken`. Responde `204`. |
| `POST` | `/auth/forgot-password` | Público | `email`. Con `EXPOSE_RESET_TOKEN=true` devuelve `resetToken` (solo demo). |
| `POST` | `/auth/reset-password` | Público | `token`, `password`. |
| `GET` | `/auth/me` | Autenticado | Datos del usuario del token. |
| `PUT` | `/auth/me` | Autenticado | `nombre`, `telefono`, `fechaNacimiento`, `notificaciones`. |
| `PUT` | `/auth/me/password` | Autenticado | `passwordActual`, `passwordNueva`. |
| `GET` | `/auth/usuarios` | **ADMIN** | Lista todos los usuarios. |
| `PATCH` | `/auth/usuarios/{id}/rol` | **ADMIN** | `{"rol":"USER|GESTOR|AUDITOR|ADMIN"}`. |
| `PATCH` | `/auth/usuarios/{id}/activo` | **ADMIN** | `{"activo":true|false}`. |
| `GET` | `/.well-known/jwks.json` | Público | Clave pública para validar tokens. |

### 4.2 Vinculaciones (`/vinculaciones`)

| Método | Ruta | Quién | Cuerpo / notas |
|---|---|---|---|
| `GET` | `/vinculaciones/tipos` | Público | Tipos de colaboración (`DONACION`, `ALIANZA_RSE`, `VOLUNTARIADO`, `COMPRA`, `CAPACITACION`, `OTRO`). |
| `POST` | `/vinculaciones/solicitudes` | Autenticado | `nombreContacto`, `organizacion`, `email`, `telefono`, `tipoColaboracionId`, `programaId`, `productoId`, `mensaje`, `aceptaPrivacidad`. |
| `GET` | `/vinculaciones/solicitudes/mis` | Autenticado | Solo las del usuario del token. |
| `GET` | `/vinculaciones/solicitudes?estado=RECIBIDA` | **GESTOR / AUDITOR / ADMIN** | `estado` es opcional: `RECIBIDA`, `EN_REVISION`, `CONTACTADO`, `CONCRETADO`, `DESCARTADO`, `CANCELADA`. |
| `GET` | `/vinculaciones/solicitudes/{id}` | Autenticado | Dueño, staff o admin. |
| `GET` | `/vinculaciones/solicitudes/{id}/historial` | Autenticado | Cambios de estado. |
| `PATCH` | `/vinculaciones/solicitudes/{id}/estado` | **GESTOR / ADMIN** | `{"estado":"EN_REVISION","observacion":"..."}`. |
| `DELETE` | `/vinculaciones/solicitudes/{id}` | **ADMIN** | Responde `204`. |

### 4.3 Donaciones (`/donaciones`)

| Método | Ruta | Quién | Cuerpo / notas |
|---|---|---|---|
| `POST` | `/donaciones` | Autenticado | `nombreDonante`, `email`, `rut`, `monto`, `medioPago` (`TRANSBANK`, `FLOW`, `TRANSFERENCIA`), `mensaje`, `aceptaTerminos`. |
| `GET` | `/donaciones/mis` | Autenticado | Donaciones propias. |
| `GET` | `/donaciones` | **GESTOR / AUDITOR / ADMIN** | Todas; acepta `?estado=PENDIENTE|PAGADA|RECHAZADA|CANCELADA`. |
| `GET` | `/donaciones/resumen` | **GESTOR / AUDITOR / ADMIN** | Totales por estado. |
| `GET` | `/donaciones/{id}` | Autenticado | Dueño, staff o admin. |
| `POST` | `/donaciones/{id}/simular-pago` | **ADMIN** | Marca la donación como `PAGADA` (solo demo). |
| `POST` | `/donaciones/webhook` | Público con firma | Cabeceras `X-Corpaliv-Signature` y `X-Corpaliv-Timestamp`. |

**Webhook:** la firma es `sha256=` + HMAC-SHA256 en hexadecimal de `timestamp + "." + cuerpoCrudo`, usando `DONACIONES_WEBHOOK_SECRET`. Si falta la firma o el timestamp, responde `401`.

### 4.4 Contenidos públicos (`/contenidos/public`)

Todas son `GET` y públicas:

| Ruta | Devuelve |
|---|---|
| `/contenidos/public/inicio` | Todo junto: programas, historias, indicadores, productos y categorías publicados. |
| `/contenidos/public/categorias` | Categorías. |
| `/contenidos/public/programas` · `/programas/{id}` | Programas. |
| `/contenidos/public/historias` · `/historias/{id}` | Historias de impacto. |
| `/contenidos/public/indicadores` | Indicadores. |
| `/contenidos/public/productos` · `/productos/{id}` | Productos y servicios. |

### 4.5 Contenidos admin (`/contenidos/admin`) — solo ADMIN

Cada recurso tiene `GET` (listar), `POST` (crear), `PUT /{id}` (actualizar) y `DELETE /{id}` (borrar):

| Recurso | Campos principales |
|---|---|
| `/contenidos/admin/programas` | `nombre`, `resumen`, `descripcion`, `categoriaId`, `imagenUrl`, `estadoPublicacion` (`BORRADOR`, `PUBLICADO`, `ARCHIVADO`). |
| `/contenidos/admin/historias` | `titulo`, `resumen`, `contenido`, `imagenUrl`, `autorizada`, `anonimizada`, `estadoPublicacion`, `fechaPublicacion`. |
| `/contenidos/admin/indicadores` | `nombre`, `descripcion`, `valor`, `unidad`, `periodo`, `fuente`, `publicado`. |
| `/contenidos/admin/productos` | `categoriaId`, `nombre`, `descripcion`, `imagenUrl`, `modalidadConsulta`, `disponible`, `publicado`. |
| `/contenidos/admin/categorias` | `nombre`, `descripcion`, `tipo`. |

Un `POST` de ejemplo (programa):

```json
{
  "nombre": "Programa Demo",
  "resumen": "Resumen del programa demo",
  "descripcion": "Descripcion completa del programa demo.",
  "categoriaId": 1,
  "imagenUrl": "https://ejemplo.cl/imagen.jpg",
  "estadoPublicacion": "PUBLICADO"
}
```

---

## 5. Errores comunes en Postman

| Síntoma | Causa | Solución |
|---|---|---|
| `401` “Debes iniciar sesion…” | No ejecutaste Login o el token expiró | Ejecuta `1. Auth → Login` otra vez. |
| `403` “No tienes permisos…” | Tu rol no alcanza esa ruta | Usa un usuario `ADMIN` para usuarios/contenidos; `GESTOR`/`ADMIN` para cambiar estados. |
| `400` con mensaje de validación | Falta un campo o formato inválido | Revisa el JSON: fecha `dd/MM/yyyy`, contraseña con mayúscula/minúscula/número, `aceptaTerminos: true`. |
| `409` al cambiar rol | Es el último ADMIN activo | Crea o promueve otro ADMIN antes. |
| `Could not get response` | Backend apagado o URL incorrecta | `docker compose ps` y prueba `/actuator/health`. |
| Funciona en el PC y no en el teléfono | `baseUrl` con `localhost` | Cambia `baseUrl` a `http://TU_IP:9090` y abre el puerto 9090 en el firewall. |
| `404` en una ruta | Falta el prefijo del gateway | Usa `{{baseUrl}}/auth/...`; nunca `:9094/auth/...`. |

---

## 6. Probar sin Postman (PowerShell)

```powershell
$login = Invoke-RestMethod -Method Post -Uri http://localhost:9090/auth/login `
  -ContentType "application/json" `
  -Body '{"email":"admin@corpaliv.cl","password":"Admin1234!"}'
$h = @{ Authorization = "Bearer $($login.accessToken)" }

Invoke-RestMethod -Uri http://localhost:9090/auth/usuarios -Headers $h |
  Format-Table id, nombre, email, rol, activo

Invoke-RestMethod -Method Patch -Uri http://localhost:9090/auth/usuarios/5/rol `
  -Headers $h -ContentType "application/json" -Body '{"rol":"AUDITOR"}'
```

---

Ver también: `backend/README.md` (endpoints y arquitectura), `GUIA_GENERAL.md` sección 10.3 (roles desde el punto de vista del proyecto) y `MANUAL_USUARIO.md` (uso de la app).
