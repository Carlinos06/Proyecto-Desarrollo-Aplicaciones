# Guía general — Corpaliv (Android + Backend)

Guía práctica para **levantar, usar, editar y entregar** el proyecto. Está pensada para alguien que abre la carpeta por primera vez y necesita cambiar cosas sin romper nada.

> Rutas: todos los archivos se nombran desde la carpeta raíz del repositorio, que contiene `app-android/`, `backend/`, `README.md` y `MANUAL_USUARIO.md`.

---

## 0. Qué documento leer según lo que necesites

| Necesito… | Documento |
|---|---|
| Entender el proyecto y su estado | `README.md` |
| Levantar, editar o entregar el proyecto | **este archivo** (`GUIA_GENERAL.md`) |
| Usar la app como usuario final | `MANUAL_USUARIO.md` |
| Entender el código archivo por archivo | `app-android/GUIA_CODIGO.md` |
| Detalle de endpoints y microservicios | `backend/README.md` |
| Probar rutas o asignar roles desde **Postman** | `backend/POSTMAN.md` + colección `backend/postman/Corpaliv.postman_collection.json` |
| Arrancar el backend paso a paso | `backend/COMO_INICIAR.md` |

---

## 1. Requisitos

| Herramienta | Versión / nota |
|---|---|
| JDK | 21 (Android Studio trae el JBR) |
| Android Studio | Compatible con AGP 9.4.1 |
| Android SDK | 37 |
| Docker Desktop | Solo si usarás el backend con contenedores |
| MySQL | 8.4, solo si corres el backend sin Docker |
| Emulador o teléfono | Android 7.0 (API 24) o superior |

La app **no funciona sin backend** para login, contenidos, colaboración y donaciones. La navegación y las validaciones locales sí funcionan sin red.

---

## 2. Encender el backend

### 2.1 Con Docker (recomendado)

```powershell
cd backend
Copy-Item .env.example .env
```

Edita `backend/.env` y define **como mínimo**:

```dotenv
MYSQL_ROOT_PASSWORD=unaClaveLarga
DONACIONES_WEBHOOK_SECRET=otroSecretoLargo
SEED_DEMO_DATA=true
EXPOSE_RESET_TOKEN=true
```

Luego:

```powershell
docker compose up --build -d
docker compose ps
Invoke-RestMethod http://localhost:9090/actuator/health
```

Servicios y puertos:

| Servicio | Puerto |
|---|---|
| API Gateway (entrada única de la app) | 9090 |
| ms-auth | 9094 |
| ms-contenidos | 9091 |
| ms-vinculacion | 9092 |
| ms-donaciones | 9093 |
| MySQL en el host | 3307 |

Comandos útiles:

```powershell
docker compose logs -f ms-auth
docker compose logs -f api-gateway
docker compose down          # detiene, conserva datos
docker compose down -v       # detiene y borra la base
```

> `docker compose` **exige** `MYSQL_ROOT_PASSWORD` y `DONACIONES_WEBHOOK_SECRET`. No hay valores por defecto a propósito.

### 2.2 Sin Docker

1. Instala MySQL 8.4 y crea las bases:

   ```powershell
   Get-Content .\docker\mysql\init.sql | mysql -u root -p
   ```

2. Abre `backend/` en VS Code y usa `backend/.vscode/launch.json` para iniciar `ms-auth`, `ms-contenidos`, `ms-vinculacion`, `ms-donaciones` y `api-gateway`.
3. Si tu MySQL local usa 3306, cambia ese puerto en las configuraciones de depuración.

### 2.3 Usuarios demo

Solo se crean si `SEED_DEMO_DATA=true` y las contraseñas están definidas en `.env`.

| Rol | Correo | Contraseña (ejemplo) |
|---|---|---|
| `ADMIN` | `admin@corpaliv.cl` | `Admin1234!` |
| `GESTOR` | `gestor@corpaliv.cl` | `Gestor1234!` |
| `AUDITOR` | `auditor@corpaliv.cl` | `Auditor1234!` |
| `USER` | `usuario@corpaliv.cl` | `Usuario1234!` |

Si un correo o contraseña queda vacío, `DemoSeeder` omite ese usuario.

---

## 3. Encender la app

1. Abre `app-android/` en Android Studio.
2. Verifica que `app-android/local.properties` apunte al SDK local (Android Studio lo genera).
3. Elige la URL del gateway **sin editar código**:

   ```powershell
   # Emulador (el PC se ve como 10.0.2.2)
   .\gradlew.bat :app:assembleDebug

   # Teléfono físico en la misma red
   .\gradlew.bat :app:assembleDebug -PcorpalivBaseUrl=http://192.168.1.27:9090/
   ```

   También puedes escribir `corpaliv.baseUrl=http://192.168.1.27:9090/` en `app-android/local.properties`.
   Prioridad: `-PcorpalivBaseUrl` > `local.properties` > `http://10.0.2.2:9090/`.

4. Sincroniza Gradle y pulsa **Run**.
5. Inicia sesión con un usuario demo o regístrate.

Requisitos si usas teléfono físico:

- PC y teléfono en la misma red Wi-Fi.
- El firewall debe permitir el puerto `9090`.
- El backend debe estar arriba y accesible desde el teléfono.

> **Debug** permite HTTP (`usesCleartextTraffic=true`). **Release** exige HTTPS; solo se relaja con `-PallowCleartext=true` para pruebas locales.

---

## 4. Editar la identidad de la app

### 4.1 Nombre visible

- `app-android/app/src/main/res/values/strings.xml` → `<string name="app_name">CorpalivApp</string>`.
- El `AndroidManifest.xml` usa `@string/app_name` para la app y la actividad, así que basta cambiar ese texto.

Si quieres un `applicationId` distinto (por ejemplo para publicar), cámbialo en `app-android/app/build.gradle.kts` (`applicationId`). Ojo: cambia también el `FileProvider` del manifest porque usa `${applicationId}`.

### 4.2 Icono de la app (launcher)

Archivos involucrados:

```text
app-android/app/src/main/res/
├── mipmap-anydpi-v26/ic_launcher.xml        # icono adaptativo (API 26+)
├── mipmap-anydpi-v26/ic_launcher_round.xml
├── mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.webp
├── mipmap-*/ic_launcher_round.webp
└── drawable/ic_launcher_background.xml      # fondo del adaptativo
    drawable/ic_launcher_foreground.xml      # frente del adaptativo
```

Forma fácil (Android Studio):

1. Clic derecho en `res` → **New → Image Asset**.
2. Tipo **Launcher Icons (Adaptive and Legacy)**.
3. Elige tu imagen, ajusta el zoom y genera; Studio sobrescribe los `mipmap-*` y los dos `drawable`.

Forma manual: reemplaza los `.webp` manteniendo los tamaños (48, 72, 96, 144, 192 px) y edita `ic_launcher.xml` si cambias los `drawable` de fondo/frente.

El manifest ya referencia `@mipmap/ic_launcher` y `@mipmap/ic_launcher_round`; no hay que tocarlo.

### 4.3 Colores y tema

- Paleta Material: `app-android/app/src/main/java/com/example/corpalivapp/ui/theme/Color.kt`.
- Esquemas claro/oscuro: `app-android/app/src/main/java/com/example/corpalivapp/ui/theme/Theme.kt`.
- Tipografía: `app-android/app/src/main/java/com/example/corpalivapp/ui/theme/Type.kt`.
- Colores XML (tema de arranque/splash): `app-android/app/src/main/res/values/colors.xml` y `themes.xml`.

Recomendación: cambia primero `Color.kt` y `Theme.kt`. Los nombres (`Purple80`, `Pink40`, etc.) son heredados del template; puedes renombrarlos, pero actualiza sus usos.

### 4.4 Iconos dentro de la app

Los iconos de menú y botones son **Material Icons** (`androidx.compose.material.icons`), no imágenes:

- Menú lateral y destinos: `app-android/app/src/main/java/com/example/corpalivapp/AppNavegation.kt` (`Destino.Inicio`, `Destino.Programas`, …).
- Iconos de pantallas: `HomeScreen.kt`, `Pantallas.kt`, `PantallasInformativas.kt`, `RedesSociales.kt`.

Para cambiar uno: reemplaza `Icons.Default.X` por otro de `Icons.Default.*` / `Icons.Outlined.*` / `Icons.AutoMirrored.Filled.*` (este último para iconos con dirección, como `Assignment` o `List`).

> `material-icons-extended` ya está en dependencias, así que tienes el catálogo completo.

---

## 5. Editar la pantalla de inicio

Archivo: `app-android/app/src/main/java/com/example/corpalivapp/HomeScreen.kt`.

| Qué se ve | Dónde |
|---|---|
| Hero principal (título, texto y botón) | `HeroCorpaliv()` |
| Tarjetas “Escuela Jan Van Dijk” y “Alba Lab” | dentro de `HomeScreen()` (`TarjetaInfo`) |
| Llamado a donar | `DonacionCta()` |
| Bloque “Conoce nuestro impacto” | `HomeScreen()` |

Para agregar una tarjeta nueva, duplica el bloque `TarjetaInfo(titulo = "...", descripcion = "...")` con su ícono. Si quieres que lleve a otra pantalla, agrega `onClick = { onIrA(Destino.X) }`.

Los textos de inicio son fijos en el código; solo programas, productos, historias e indicadores vienen del backend (ver sección 7).

---

## 6. Editar las pantallas informativas

| Pantalla | Archivo |
|---|---|
| Quiénes somos, Programas (texto), etc. | `Pantallas.kt` |
| Contenido largo (misión, visión, historia) | `PantallasInformativas.kt` |
| Contacto y redes | `RedesSociales.kt` |
| Barra superior reutilizable | `BarraSuperior.kt` |

Cambiar un párrafo es editar el `Text(...)` correspondiente. Si agregas una sección con scroll, usa `Column(Modifier.verticalScroll(rememberScrollState()))` como en las pantallas existentes.

---

## 7. Contenidos que vienen del backend (programas, productos, historias, indicadores)

La app **no** tiene CRUD de contenidos: los lee desde `ms-contenidos` en `GET /contenidos/public/inicio`. Para agregar contenido se usa la API de administración con un token `ADMIN`.

### 7.1 Crear contenido

1. Obtén un token:

   ```powershell
   $login = Invoke-RestMethod -Method Post -Uri http://localhost:9090/auth/login `
     -ContentType 'application/json' `
     -Body '{"email":"admin@corpaliv.cl","password":"Admin1234!"}'
   $h = @{ Authorization = "Bearer $($login.accessToken)" }
   ```

2. Crea un programa:

   ```powershell
   Invoke-RestMethod -Method Post -Uri http://localhost:9090/contenidos/admin/programas `
     -Headers $h -ContentType 'application/json' -Body (@{
       nombre = "Taller de autonomía"
       resumen = "Taller práctico para estudiantes"
       descripcion = "Descripción completa del programa."
       imagenUrl = "https://ejemplo.cl/imagen.jpg"
       estadoPublicacion = "PUBLICADO"
     } | ConvertTo-Json)
   ```

3. Crea una historia de impacto (requiere `autorizada=true` para mostrarse):

   ```powershell
   Invoke-RestMethod -Method Post -Uri http://localhost:9090/contenidos/admin/historias `
     -Headers $h -ContentType 'application/json' -Body (@{
       titulo = "Primer empleo"
       resumen = "Resumen breve"
       contenido = "Texto completo de la historia."
       autorizada = $true
       anonimizada = $true
       estadoPublicacion = "PUBLICADO"
     } | ConvertTo-Json)
   ```

4. Productos y servicios usan `publicado=true` y `disponible=true`.
5. Indicadores usan `publicado=true` con `valor`, `unidad`, `periodo` y `fuente`.

Endpoints disponibles: `/contenidos/admin/{programas,historias,productos,indicadores,categorias}` con `GET`, `POST`, `PUT /{id}` y `DELETE /{id}`.

### 7.2 Dónde se muestran en la app

- `ProgramasScreen`, `ProductosScreen`, `HistoriasScreen` → `app-android/app/src/main/java/com/example/corpalivapp/ui/contenidos/ContenidosScreens.kt`.
- Estado y carga → `ContenidosViewModel.kt`.
- Cada pantalla maneja **cargando**, **error con Reintentar** y **vacío**.

Si agregas un campo al contenido (por ejemplo `precio`), sigue la cadena: modelo/DTO del backend → DTO de la app (`data/remote/dto/ContenidoDtos.kt`) → `ContenidosViewModel` → pantalla.

### 7.3 Cambiar los datos demo de contenidos

- `backend/ms-contenidos/src/main/java/com/corpaliv/contenidos/service/ContenidoSeeder.java`.

Se ejecuta al iniciar el servicio según la configuración de siembra; si cambias datos y ya existen, borra la base (`docker compose down -v`) para volver a sembrar.

---

## 8. Agregar una pantalla nueva al menú

Ejemplo: “Aliados”.

1. En `AppNavegation.kt`, agrega el destino:

   ```kotlin
   object Aliados : Destino("aliados", "Aliados", Icons.Default.Groups)
   ```

2. Inclúyelo en `destinosBase` (o en la lista de staff si fuera solo para gestores).
3. Registra la ruta en el `NavHost`:

   ```kotlin
   composable(Destino.Aliados.ruta) {
       AliadosScreen(onIrA = irA)
   }
   ```

4. Crea `AliadosScreen.kt` (puede vivir en la raíz del paquete o en `ui/`), con el mismo patrón de las demás pantallas: `Scaffold`, `BarraSuperior`, contenido y `Column` con scroll.

El menú lateral se construye recorriendo `destinos`, así que no hay que tocar el dibujo del drawer.

---

## 9. Agregar un campo a un formulario (ejemplo: donaciones)

Cadena completa, de arriba a abajo:

1. **Backend**: DTO/entidad del microservicio (`backend/ms-donaciones/...`), validación y, si aplica, columna en la base.
2. **DTO app**: `app-android/app/src/main/java/com/example/corpalivapp/data/remote/dto/`.
3. **API**: método en `data/remote/api/ApiService.kt`.
4. **Repositorio**: `data/repository/DonacionRepository.kt`.
5. **ViewModel**: campo en el estado (`DonacionUiState`), evento `onXChange`, validación y envío (`ui/donacion/DonacionViewModel.kt`).
6. **UI**: control en `ui/donacion/DonacionScreen.kt`.
7. **Pruebas**: agrega el caso en `app/src/test/.../DonacionViewModelTest.kt`.

La app solo oculta o muestra acciones; **el backend siempre valida**.

### 9.1 Cambiar montos rápidos o medios de pago

- Montos: `MontoDonacion` en `ui/donacion/DonacionViewModel.kt` (`DIEZ_MIL`, `TREINTA_MIL`, `OTRO`) y su mapeo a `10_000L` / `30_000L`.
- Medios de pago: `enum class MedioPago { TRANSBANK, FLOW }` en el mismo archivo.
- Al agregar un monto, actualiza también el `when` de conversión y la pantalla (`DonacionScreen.kt`).

---

## 10. Roles y permisos

### 10.1 Cuántos roles hay y qué puede hacer cada uno

Hay **cuatro roles**, definidos en `backend/ms-auth/src/main/java/com/corpaliv/auth/model/Role.java`:

| Rol | Para quién | En la app | En el backend |
|---|---|---|---|
| `USER` | Usuario final / donante | Navega, crea y ve **sus** solicitudes y donaciones, edita su perfil. | `POST`/`GET` de solicitudes y donaciones propias. |
| `GESTOR` | Personal de vinculación | Todo lo de `USER` + **Gestión de solicitudes**: ve todas y cambia su estado. | `GET` de todas las solicitudes y `PATCH` de estado. |
| `AUDITOR` | Supervisión / auditoría | Ve **todas** las solicitudes en modo lectura: sin botones de editar ni eliminar. | `GET` de solicitudes y donaciones; cualquier `PATCH`/`DELETE` devuelve `403`. |
| `ADMIN` | Administración | Todo lo de `GESTOR` + eliminar solicitudes. | Además: administrar usuarios (`/auth/usuarios`) y contenidos (`/contenidos/admin/...`). |

### 10.2 Cómo funciona un rol por dentro

1. El rol se guarda en la base de datos de `ms-auth` (columna `rol` de la tabla de usuarios).
2. Al iniciar sesión, `JwtService` lo incluye en el token como claim `roles`.
3. El **gateway** y el `SecurityConfig` de **cada microservicio** aplican las reglas (`hasRole("ADMIN")`, etc.). Si el rol no alcanza, la respuesta es `403`, aunque la app intente la llamada.
4. La app **solo oculta** botones y pantallas según el rol (`data/model/Roles.kt` y `AppNavegation.kt`). Nunca es la que autoriza.

> Regla de oro: para cambiar un permiso de verdad hay que editar el backend. Cambiar solo la app no sirve: el gateway rechaza con `403`.

Archivos que definen los permisos:

| Dónde | Qué define |
|---|---|
| `backend/ms-auth/.../model/Role.java` | Roles válidos (`USER`, `GESTOR`, `AUDITOR`, `ADMIN`). |
| `backend/api-gateway/.../SecurityConfig.java` | Rutas públicas, CORS y `REQUIRE_HTTPS`. |
| `SecurityConfig.java` de cada microservicio | Qué rol puede cada método (`GET`, `PATCH`, `DELETE`...). |
| `app-android/.../data/model/Roles.kt` | Etiquetas y helpers (`esStaff`, `esAuditor`). |
| `AppNavegation.kt` | Muestra “Gestión de solicitudes” solo a staff. |
| `ui/vinculacion/SolicitudesGestionScreen.kt` | Oculta editar/eliminar según rol. |

### 10.3 Crear un usuario con un rol específico

Un usuario **nunca elige su rol**: al registrarse desde la app (o con `POST /auth/register`) siempre queda como `USER`. Para darle otro rol hay dos caminos.

#### Opción A — Un ADMIN lo promueve por API (recomendado)

1. La persona se registra desde la app con **Regístrate**. Queda como `USER`.
2. Un `ADMIN` inicia sesión y ejecuta (PowerShell):

   ```powershell
   $login = Invoke-RestMethod -Method Post -Uri http://localhost:9090/auth/login `
     -ContentType "application/json" `
     -Body '{"email":"admin@corpaliv.cl","password":"Admin1234!"}'
   $h = @{ Authorization = "Bearer $($login.accessToken)" }

   # 1) Listar usuarios y anotar el "id"
   Invoke-RestMethod -Uri http://localhost:9090/auth/usuarios -Headers $h |
     Format-Table id, nombre, email, rol, activo

   # 2) Cambiar el rol (USER, GESTOR, AUDITOR o ADMIN)
   Invoke-RestMethod -Method Patch -Uri http://localhost:9090/auth/usuarios/5/rol `
     -Headers $h -ContentType "application/json" -Body '{"rol":"GESTOR"}'
   ```

   Desactivar o reactivar una cuenta (útil en vez de borrarla):

   ```powershell
   Invoke-RestMethod -Method Patch -Uri http://localhost:9090/auth/usuarios/5/activo `
     -Headers $h -ContentType "application/json" -Body '{"activo":false}'
   ```

3. El cambio de rol **revoca los refresh tokens** de esa persona: debe cerrar sesión y volver a entrar para que el token traiga el rol nuevo. Su token de acceso anterior sigue válido hasta que expira (minutos).

> Estos endpoints exigen `ADMIN`: `GET /auth/usuarios` y `PATCH /auth/usuarios/{id}/rol|activo`. Con otro rol devuelven `403`.

> **Desde Postman:** importa `backend/postman/Corpaliv.postman_collection.json` y sigue `backend/POSTMAN.md` (sección 3). La carpeta **2. Usuarios y roles (ADMIN)** ya trae las tres peticiones y guarda el token automáticamente al hacer Login.

Reglas que el backend protege solo:

- Un ADMIN **no puede quitarse su propio rol** de administrador.
- Un ADMIN **no puede desactivar su propia cuenta**.
- Siempre debe quedar **al menos un ADMIN activo**.

#### Opción B — Usuarios demo desde el `.env` (solo desarrollo)

`DemoSeeder` crea un usuario por rol al arrancar `ms-auth` si `SEED_DEMO_DATA=true`. Las contraseñas salen de `backend/.env`:

```properties
SEED_DEMO_DATA=true
ADMIN_PASSWORD=Admin1234!
GESTOR_PASSWORD=Gestor1234!
AUDITOR_PASSWORD=Auditor1234!
DEMO_USER_PASSWORD=Usuario1234!
```

| Rol | Correo fijo |
|---|---|
| `ADMIN` | `admin@corpaliv.cl` |
| `GESTOR` | `gestor@corpaliv.cl` |
| `AUDITOR` | `auditor@corpaliv.cl` |
| `USER` | `usuario@corpaliv.cl` |

Los correos se pueden cambiar en `backend/ms-auth/src/main/resources/application.yml` (`app.seed.admin-email`, `gestor-email`, `auditor-email`, `user-email`). Si una contraseña queda vacía, ese usuario no se crea. En producción deja `SEED_DEMO_DATA=false`.

#### Opción C — Cambio directo en la base de datos (último recurso)

Solo para emergencias en local, nunca en producción:

```sql
UPDATE usuarios SET rol = 'AUDITOR' WHERE email = 'persona@correo.cl';
```

El nombre exacto de la tabla está en la entidad `ms-auth/.../model/User.java`. Después de cambiarlo, la persona debe volver a iniciar sesión.

### 10.4 Agregar un quinto rol

Hay que tocar backend **y** app, en este orden:

1. Agrega el valor en `Role.java` (`ms-auth`).
2. Define sus permisos en el `SecurityConfig` del microservicio correspondiente y en el gateway si aplica.
3. Ajusta `JwtSupport` / `JwtService` si el rol necesita una regla especial de visibilidad (como `canViewAll`).
4. Agrega pruebas en `ms-auth` y en el servicio afectado (`src/test/java/...`).
5. En la app: agrega la etiqueta en `data/model/Roles.kt` y los condicionales de UI (`esStaff`, `esAuditor`, menús de `AppNavegation.kt`).
6. Verifica con `.\mvnw.cmd test` y `:app:testDebugUnitTest`.

Si solo agregas el rol a la app, el gateway responderá `403`: la app no autoriza nada.

---

## 11. Perfil: avatar y portada

- Lógica: `ui/perfil/PerfilViewModel.kt` y `PerfilScreen.kt`.
- Almacenamiento: `data/local/ImageStore.kt` (copia a `filesDir/imagenes`) y `data/local/UserPreferences.kt` (rutas en DataStore).
- Cámara: `CamaraUriFactory.kt` + `FileProvider` (`res/xml/file_paths.xml`).
- Las imágenes **no** se suben al backend y están excluidas de backup (`res/xml/backup_rules.xml`, `data_extraction_rules.xml`).

Para permitir más de una foto o una galería, amplía `ImageStore` y los states del ViewModel.

---

## 12. Backend: agregar o cambiar cosas

Estructura: `api-gateway`, `common`, `ms-auth`, `ms-contenidos`, `ms-vinculacion`, `ms-donaciones`.

Checklist para un endpoint nuevo:

1. Entidad + repositorio en el microservicio correspondiente.
2. DTO de entrada/salida en `dto/`.
3. Servicio con la regla de negocio.
4. Controlador con `@RequestMapping` y métodos `GET/POST/PUT/DELETE`.
5. Seguridad: agrega la regla en el `SecurityConfig` del servicio **y** en el gateway si aplica.
6. Prueba de integración en `src/test/java/...` (usa H2, no requiere Docker).
7. Documenta la ruta en `backend/README.md`.

Variables más usadas (`backend/.env`): `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_ISSUER`, `JWT_AUDIENCE`, `JWKS_URI`, `SEED_DEMO_DATA`, `ADMIN_*`, `GESTOR_*`, `AUDITOR_*`, `DEMO_USER_*`, `DONACIONES_WEBHOOK_SECRET`, `CHECKOUT_BASE_URL`, `CORS_ALLOWED_ORIGINS`, `EXPOSE_RESET_TOKEN`, `REQUIRE_HTTPS`.

---

## 13. Compilar, firmar y verificar el APK

### Debug

```powershell
cd app-android
.\gradlew.bat :app:assembleDebug
```

Salida: `app-android/app/build/outputs/apk/debug/app-debug.apk`.

### Release firmado

1. Crea el keystore (una sola vez):

   ```powershell
   keytool -genkeypair -v -keystore corpaliv-release.jks `
     -alias corpaliv -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Copia `keystore.properties.example` a `keystore.properties` y completa:

   ```properties
   storeFile=../corpaliv-release.jks
   storePassword=...
   keyAlias=corpaliv
   keyPassword=...
   ```

3. Compila:

   ```powershell
   .\gradlew.bat :app:assembleRelease
   ```

4. Verifica la firma:

   ```powershell
   & "$env:JAVA_HOME\bin\apksigner.bat" verify --print-certs `
     app\build\outputs\apk\release\app-release.apk
   ```

El release usa R8 (`optimization { enable = true }`) y `app-android/app/proguard-rules.pro`. **No** subas `.jks`, `keystore.properties` ni `local.properties`.

---

## 14. Pruebas y cobertura

```powershell
cd backend
.\mvnw.cmd test                      # 23 pruebas (H2, sin Docker)

cd ..\app-android
.\gradlew.bat :app:testDebugUnitTest  # 97 pruebas unitarias
.\gradlew.bat :app:jacocoTestReport   # cobertura HTML/XML
.\gradlew.bat :app:assembleDebugAndroidTest  # compila las instrumentadas
```

Reportes:

- Unitarias: `app-android/app/build/reports/tests/testDebugUnitTest/index.html`.
- Cobertura: `app-android/app/build/reports/jacoco/jacocoTestReport/html/index.html`.
- Backend: `backend/<módulo>/target/surefire-reports/`.

Las 2 pruebas instrumentadas necesitan emulador o dispositivo (`connectedDebugAndroidTest`). En un equipo sin emulador, al menos compílalas con `assembleDebugAndroidTest`: verificado el 16-12-2026, genera `app-debug-androidTest.apk` (1,05 MB).

---

## 15. Problemas comunes

| Síntoma | Causa probable | Solución |
|---|---|---|
| La app no pasa del login | Backend apagado o URL incorrecta | `docker compose ps`, prueba `http://localhost:9090/actuator/health`, revisa `BASE_URL`. |
| Funciona en emulador y no en teléfono | URL `10.0.2.2` o firewall | Usa `-PcorpalivBaseUrl=http://TU_IP:9090/` y abre el puerto 9090. |
| `401` constante | Token vencido y refresh falló | Cierra sesión y vuelve a entrar. |
| `403` al gestionar | Rol insuficiente | Usa `GESTOR`/`ADMIN`; el backend es la autoridad. |
| Error de red solo en release | HTTP bloqueado | Es intencional: usa HTTPS o `-PallowCleartext=true` para pruebas. |
| Al reiniciar `ms-auth` todos pierden sesión | Claves RSA efímeras | Vuelve a iniciar sesión; persistir la clave está en Backlog. |
| Programas/productos vacíos | Sin publicaciones o sin seed | Crea contenido con la API admin o revisa `ContenidoSeeder`. |
| La cámara no abre | Permiso denegado | Revisa permisos de la app o usa la galería. |
| La imagen desaparece | Datos borrados o backup restaurado | Las imágenes locales están excluidas de backup a propósito. |
| `docker compose` se queja de variables | Faltan secretos | Define `MYSQL_ROOT_PASSWORD` y `DONACIONES_WEBHOOK_SECRET` en `.env`. |
| Gradle tarda muchísimo | Equipo con pocos recursos | Primera compilación 10–16 min; luego usa el daemon y no borres `build`. |

---

## 16. Checklist antes de entregar

- [ ] `backend/.env` completo y **no** versionado.
- [ ] `docker compose up -d` y `/actuator/health` en verde.
- [ ] Login con los 4 roles demo.
- [ ] Recuperación de contraseña con `EXPOSE_RESET_TOKEN=true` (solo demo).
- [ ] Programas, productos e historias con datos.
- [ ] Crear solicitud como `USER`; gestionarla como `GESTOR`; verla como `AUDITOR`; eliminarla como `ADMIN`.
- [ ] Donación de prueba con confirmación de ID.
- [ ] `.\mvnw.cmd test` en verde.
- [ ] `:app:testDebugUnitTest` y `:app:jacocoTestReport` en verde.
- [ ] `:app:assembleRelease` y `apksigner verify` correctos.
- [ ] READMEs y `MANUAL_USUARIO.md` actualizados.
- [ ] Tablero Trello con tarjetas en “Hecho” solo si tienen evidencia.

---

Proyecto con fines académicos — DSY1105, 2026.
