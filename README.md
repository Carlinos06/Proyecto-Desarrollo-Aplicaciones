# Corpaliv — Aplicación Android + Backend de microservicios

Proyecto académico de **DSY1105 — Desarrollo de Aplicaciones Móviles**.

La app difunde el trabajo de **CORPALIV** (Escuela Especial Jan Van Dijk y Red Sociolaboral Alba Lab), permite registrarse e iniciar sesión, conocer la organización, enviar solicitudes de colaboración, registrar donaciones y personalizar el perfil. El backend expone una API REST con autenticación JWT, contenidos, vinculación y donaciones.

> **Alcance:** MVP académico. No usa datos personales reales de beneficiarios. El checkout de donaciones es simulado.

## Integrantes

- José Barrientos
- Carlos Salazar

**Docente:** Carlos Abarzua — Sección 009D  
**Año:** 2026

## 1. Estado actual

| Módulo | Estado | Detalle |
|---|---|---|
| Autenticación backend | Completo | Registro, login, perfil, refresh con rotación, recuperación y roles. |
| Autenticación app | Completo | Login, registro, `/auth/me`, refresh automático ante `401` y cierre de sesión con revocación. |
| Recuperación de contraseña app | Completo | Solicitud de token, restablecimiento y manejo de token expirado/inválido/usado. |
| Perfil app | Completo | Datos desde `/auth/me`, rol visible, avatar y portada desde cámara/galería. |
| Contenidos backend | Completo | Lectura pública y CRUD administrativo. |
| Contenidos app | Completo | Programas, productos, historias e indicadores desde `ms-contenidos`, con carga/error/vacío. |
| Vinculación backend | Completo | Tipos, solicitudes, historial, transiciones y borrado admin. |
| Vinculación app | Completo | Crea y lista; staff ve todas; `GESTOR`/`ADMIN` cambian estado; `ADMIN` elimina; `AUDITOR` solo lee. |
| Donaciones backend | Completo | Registro, checkout simulado, webhook firmado y resumen. |
| Donaciones app | Completo | Formulario validado y confirmación con ID. No muestra historial. |
| Roles | Completo | `USER`, `GESTOR`, `AUDITOR` y `ADMIN`, aplicados en backend y reflejados en la app. |
| Pruebas | Completo | 23 pruebas backend y 97 unitarias de app, todas en verde; 2 instrumentadas compiladas (ejecución pendiente de dispositivo). JaCoCo configurado. |
| APK release | Completo | Firmado (V2, `CN=Corpaliv`), 2,28 MB, R8 activo y `usesCleartextTraffic=false`. Verificado con `apksigner`. |

## 2. Arquitectura

```text
App Android (Retrofit)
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

- **4 microservicios de negocio**: `ms-auth`, `ms-contenidos`, `ms-vinculacion` y `ms-donaciones`.
- **api-gateway**: punto de entrada, CORS, validación de JWT y redirección HTTPS opcional.
- **common**: librería compartida de JWT, validación de RUT y errores.
- **MySQL 8.4**: una base independiente por servicio.

## 3. Tecnologías

| Capa | Tecnologías |
|---|---|
| App Android | Kotlin 2.2.10, Jetpack Compose, Material 3, MVVM, Navigation Compose, Retrofit 2.11, Gson, OkHttp 4.12, DataStore 1.1.1, Coil 2.7.0 |
| Build Android | AGP 9.4.1, Gradle 9.6.0, `minSdk` 24, `compileSdk`/`targetSdk` 37, R8, JaCoCo, MockK |
| Backend | Java 21, Spring Boot 3.4.4, Spring Cloud Gateway 2024.0.1, Spring Security OAuth2 Resource Server, Spring Data JPA/Hibernate |
| Base de datos | MySQL 8.4 |
| Pruebas | JUnit 5, MockMvc, H2, JUnit 4, MockK y coroutines-test |
| Infraestructura | Docker, Docker Compose, Maven Wrapper |

## 4. Estructura del repositorio

```text
.
├── GUIA_GENERAL.md
├── MANUAL_USUARIO.md
├── app-android/
│   ├── app/src/main/java/com/example/corpalivapp/
│   │   ├── data/          # Retrofit, DataStore, TokenStore, repositorios
│   │   ├── domain/        # Validaciones
│   │   └── ui/            # Compose, ViewModels y navegación
│   ├── app/src/test/      # 97 pruebas JVM
│   ├── app/src/androidTest/
│   ├── app/proguard-rules.pro
│   └── README.md
├── backend/
│   ├── api-gateway/       # :9090
│   ├── common/            # JWT, RUT y errores compartidos
│   ├── ms-auth/           # :9094
│   ├── ms-contenidos/     # :9091
│   ├── ms-vinculacion/    # :9092
│   ├── ms-donaciones/     # :9093
│   ├── docker/            # init.sql
│   ├── docker-compose.yml
│   └── README.md
└── README.md
```

## 5. Requisitos

- JDK 21.
- Docker Desktop para el backend con contenedores.
- MySQL 8.4 solo si se ejecuta el backend sin Docker.
- Android Studio compatible con AGP 9.4.1.
- Android SDK 37.
- Emulador o dispositivo con Android 7.0 (API 24) o superior.
- Para probar la app en un teléfono físico: PC y teléfono en la misma red, puerto `9090` accesible y firewall permitiendo la conexión.

## 6. Inicio rápido del backend

```powershell
cd backend
Copy-Item .env.example .env
# Edita .env y define como mínimo:
#   MYSQL_ROOT_PASSWORD=...
#   DONACIONES_WEBHOOK_SECRET=...
docker compose up --build -d
docker compose ps
Invoke-RestMethod http://localhost:9090/actuator/health
```

Servicios:

| Servicio | URL |
|---|---|
| API Gateway | http://localhost:9090 |
| Auth | http://localhost:9094 |
| Contenidos | http://localhost:9091 |
| Vinculación | http://localhost:9092 |
| Donaciones | http://localhost:9093 |
| MySQL desde el host | localhost:3307 |

Comandos útiles:

```powershell
docker compose logs -f ms-auth
docker compose logs -f api-gateway
docker compose down
docker compose down -v   # elimina también la base de datos
```

### Backend sin Docker

1. Instala MySQL 8.4 y crea las bases con:

   ```powershell
   Get-Content .\docker\mysql\init.sql | mysql -u root -p
   ```

2. Abre la carpeta `backend` en VS Code.
3. Inicia `ms-auth`, `ms-contenidos`, `ms-vinculacion`, `ms-donaciones` y `api-gateway` con las configuraciones de `.vscode/launch.json`.
4. Si tu MySQL local usa el puerto `3306`, cambia el `3307` en las configuraciones de depuración.

## 7. Inicio rápido de la app

1. Abre `app-android` en Android Studio.
2. Verifica que `local.properties` apunte al SDK local. Ese archivo no se versiona; Android Studio lo regenera.
3. Define la URL del gateway sin editar código (prioridad: Gradle > `local.properties` > emulador):

   ```powershell
   # Emulador: el PC se ve como 10.0.2.2
   .\gradlew.bat :app:assembleDebug

   # Teléfono físico: IP del PC en la red local
   .\gradlew.bat :app:assembleDebug -PcorpalivBaseUrl=http://192.168.1.27:9090/
   ```

   También puedes agregar `corpaliv.baseUrl=http://192.168.1.27:9090/` en `local.properties`.

4. Sincroniza Gradle y ejecuta la app.
5. Regístrate o usa uno de los usuarios demo.

> El debug permite HTTP para el backend local. El release exige HTTPS (`usesCleartextTraffic=false`); solo se habilita HTTP con `-PallowCleartext=true` para pruebas locales.

## 8. Usuarios demo

Se crean al iniciar `ms-auth` si `SEED_DEMO_DATA=true` y las contraseñas están definidas en `.env`.

| Rol | Correo | Contraseña |
|---|---|---|
| `ADMIN` | `admin@corpaliv.cl` | `Admin1234!` |
| `GESTOR` | `gestor@corpaliv.cl` | `Gestor1234!` |
| `AUDITOR` | `auditor@corpaliv.cl` | `Auditor1234!` |
| `USER` | `usuario@corpaliv.cl` | `Usuario1234!` |

En producción hay que cambiar estas credenciales y dejar `SEED_DEMO_DATA=false`. El seed omite usuarios con correo o contraseña vacíos.

## 9. API principal

Base URL: `http://localhost:9090`.

| Servicio | Rutas principales | Acceso |
|---|---|---|
| Auth | `POST /auth/register`, `/login`, `/refresh`, `/logout`, `/forgot-password`, `/reset-password`; `GET/PUT /auth/me`; `PUT /auth/me/password`; `PATCH /auth/usuarios/{id}/rol`, `/activo` | Público, autenticado o `ADMIN` |
| Contenidos | `GET /contenidos/public/**`; CRUD en `/contenidos/admin/**` | Público / `ADMIN` |
| Vinculación | `GET /vinculaciones/tipos`; `POST/GET /vinculaciones/solicitudes`; `GET .../mis`; `GET .../{id}/historial`; `PATCH .../{id}/estado`; `DELETE .../{id}` | Público, autenticado, `GESTOR`/`AUDITOR`/`ADMIN` para lectura total, `GESTOR`/`ADMIN` para PATCH y `ADMIN` para DELETE |
| Donaciones | `POST /donaciones`; `GET /donaciones/mis`; `GET /donaciones`; `GET /donaciones/resumen`; `POST /donaciones/{id}/simular-pago`; `POST /donaciones/webhook` | Autenticado, staff (incluye `AUDITOR`), `ADMIN` o webhook firmado |

Ejemplo de login y perfil:

```powershell
$login = Invoke-RestMethod -Method Post `
  -Uri http://localhost:9090/auth/login `
  -ContentType 'application/json' `
  -Body '{"email":"usuario@corpaliv.cl","password":"Usuario1234!"}'

$token = $login.accessToken

Invoke-RestMethod -Uri http://localhost:9090/auth/me `
  -Headers @{ Authorization = "Bearer $token" }
```

También puedes abrir `backend/api-ejemplos.http` con la extensión REST Client de VS Code.

## 10. Pruebas

Backend:

```powershell
cd backend
.\mvnw.cmd test
```

App:

```powershell
cd app-android
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:jacocoTestReport
.\gradlew.bat :app:connectedDebugAndroidTest
```

Conteo actual:

- Backend: **23 pruebas** de integración con JUnit 5, MockMvc y H2.
- App: **97 pruebas unitarias** en 10 clases (validaciones, ViewModels, repositorios, refresh y errores).
- App: **2 pruebas instrumentadas** definidas y compiladas (`assembleDebugAndroidTest` generó `app-debug-androidTest.apk` de 1,05 MB). No se ejecutaron porque no hay emulador ni dispositivo conectado.

Reportes:

- Backend: `backend/<módulo>/target/surefire-reports/`.
- App: `app-android/app/build/reports/tests/testDebugUnitTest/index.html`.
- Cobertura: `app-android/app/build/reports/jacoco/jacocoTestReport/html/index.html`.
- Instrumentadas: `app-android/app/build/reports/androidTests/`.

Las pruebas del backend no necesitan Docker ni MySQL: usan H2 en memoria.

Cobertura de app (JaCoCo, último build): **29,2 % de líneas** (1.103/3.775) y **35,5 % de métodos** (309/871). Se concentra en ViewModels, repositorios y validaciones; las pantallas Compose no se miden porque requieren pruebas instrumentadas y este equipo no tiene emulador.

## 11. APK

Debug:

```powershell
cd app-android
.\gradlew.bat :app:assembleDebug
```

Salida:

```text
app-android/app/build/outputs/apk/debug/app-debug.apk
```

Release firmado:

```powershell
cd app-android
Copy-Item keystore.properties.example keystore.properties

keytool -genkeypair -v -keystore corpaliv-release.jks `
  -alias corpaliv -keyalg RSA -keysize 2048 -validity 10000

.\gradlew.bat :app:assembleRelease
```

Completa `keystore.properties` con la ruta y las contraseñas del keystore. El release usa R8 (`optimization { enable = true }`) y `proguard-rules.pro` para conservar DTOs y clases de Gson/Retrofit/OkHttp.

No subas `.jks`, `keystore.properties` ni `local.properties` al repositorio.

Verificación:

```powershell
& "$env:JAVA_HOME\bin\apksigner.bat" verify --print-certs `
  app-android/app/build/outputs/apk/release/app-release.apk
```

Último build verificado (15-12-2026): APK **2,28 MB**, firmado con certificado V2 `CN=Corpaliv`, `usesCleartextTraffic=false`, `minSdk 24` y `targetSdk 37`. El APK no se versiona: se regenera con `:app:assembleRelease`.

## 12. Documentación

- `GUIA_GENERAL.md`: cómo levantar, editar (iconos, inicio, contenidos, menús), compilar, firmar y entregar.
- `MANUAL_USUARIO.md`: uso por rol, recuperación de contraseña y solución de problemas.
- `backend/POSTMAN.md` y `backend/postman/Corpaliv.postman_collection.json`: todas las rutas de la API listas para Postman, incluida la asignación de roles.
- `backend/README.md`: arquitectura, endpoints y ejemplos del backend.
- `backend/COMO_INICIAR.md`: arranque paso a paso.
- `app-android/README.md`: descripción de la app, pruebas y APK release.
- `app-android/GUIA_CODIGO.md`: recorrido del código.

## 13. Limitaciones conocidas

| Limitación | Impacto | Mejora |
|---|---|---|
| La app no muestra historial de donaciones | El usuario no ve sus donaciones anteriores. | Agregar `GET /donaciones/mis` y una pantalla de historial. |
| Avatar y portada solo locales | No se sincronizan entre dispositivos. | Subirlos al backend. |
| El checkout es simulado | No se procesan pagos reales. | Integrar una pasarela. |
| Las claves RSA se generan al iniciar | Al reiniciar `ms-auth` los tokens anteriores dejan de servir. | Cargar la clave desde un keystore persistente. |
| No hay Swagger/OpenAPI | La API se documenta con README y REST Client. | Agregar OpenAPI si se requiere. |
| Tokens en SharedPreferences sin cifrado adicional | Quedan en almacenamiento privado, pero no cifrado. | Usar `EncryptedSharedPreferences` o Keystore. |

## 14. Seguridad

- No subir `.env`, `keystore.properties`, `.jks` ni `local.properties`.
- Las credenciales demo son solo para la presentación; el seed viene desactivado por defecto.
- `docker compose` exige `MYSQL_ROOT_PASSWORD` y `DONACIONES_WEBHOOK_SECRET` (sin valores por defecto).
- CORS cerrado por defecto (`CORS_ALLOWED_ORIGINS` vacío) y `REQUIRE_HTTPS` disponible para redirigir HTTP a HTTPS.
- El webhook de donaciones usa HMAC-SHA256 y valida timestamp.
- Las contraseñas se almacenan con BCrypt en el backend.
- El release Android exige HTTPS, usa R8 y deja el logging HTTP en `BASIC`; el debug usa `BODY`.
- Backup y transferencia entre dispositivos excluyen tokens, DataStore e imágenes del perfil.

## 15. Gestión del proyecto

- Tablero Trello: https://trello.com/b/1mbTr22x/app-moviles
- Repositorio: `[agregar URL de GitHub]`

## 16. Cumplimiento de la rúbrica

| Criterio | Dónde se evidencia |
|---|---|
| Descripción del problema y propuesta de valor | Secciones 1 y 2 de este README y `MANUAL_USUARIO.md`. |
| Arquitectura cliente-servidor | Sección 2: app, gateway, microservicios y bases independientes. |
| Stack tecnológico | Sección 3. |
| Funcionalidades y CRUD | Estado actual, sección 9 y manual de usuario. |
| Autenticación y roles | JWT RS256, refresh con rotación, recuperación y matriz `USER`/`GESTOR`/`AUDITOR`/`ADMIN`. |
| Integración app-backend | Login, contenidos, perfil, colaboración, gestión y donaciones desde Retrofit. |
| Base de datos | MySQL con una base por servicio y seed demo configurable. |
| Pruebas | 23 backend, 97 unitarias y 2 instrumentadas; JaCoCo configurado. |
| Documentación | README raíz, READMEs de app/backend, `COMO_INICIAR.md` y `MANUAL_USUARIO.md`. |
| Gestión del proyecto | Tablero Trello y repositorio GitHub. |
| APK | Debug y release firmado con R8. |
| Defensa | Manual de usuario y checklist de demo en el tablero. |

---

Proyecto con fines académicos.
