# CorpalivApp

Aplicación Android del proyecto **Corpaliv / Alba Lab**, desarrollada para la asignatura **DSY1105 — Desarrollo de Aplicaciones Móviles**.

La app difunde el propósito, los programas y las formas de colaborar de **CORPALIV**, y se integra con un backend de microservicios para autenticación, contenidos, solicitudes de colaboración y donaciones.

> **Alcance:** MVP académico. No usa datos personales reales de beneficiarios. El checkout de donaciones es simulado.

## Integrantes

- José Barrientos
- Carlos Salazar

**Docente:** Carlos Abarzua — Sección 009D  
**Año:** 2026

## 1. Estado actual

| Área | Estado | Detalle |
|---|---|---|
| Login y registro | Completo | API Gateway con JWT, validaciones locales y mensajes de error del backend. |
| Refresh token | Completo | `TokenRefreshAuthenticator` renueva ante `401` y reintenta una vez. |
| Recuperación de contraseña | Completo | Pantallas para solicitar token y restablecer; maneja token expirado, inválido o usado. |
| Perfil | Completo | Datos desde `/auth/me`, rol visible, avatar y portada desde cámara o galería. |
| Contenidos | Completo | Programas, productos e historias desde `ms-contenidos`, con estados de carga, error y vacío. |
| Colaboración | Completo | Crea y lista solicitudes propias; staff puede ver todas, cambiar estado y (ADMIN) eliminar. |
| Roles en la interfaz | Completo | `USER`, `GESTOR`, `AUDITOR` y `ADMIN`; acciones de gestión ocultas a `USER` y solo lectura para `AUDITOR`. |
| Donaciones | Completo | Formulario validado y confirmación con ID del backend. No muestra historial. |
| Pruebas | Completo | 97 pruebas unitarias en verde; 2 instrumentadas compiladas (`assembleDebugAndroidTest`); JaCoCo disponible. |
| APK release | Completo | Firmado (V2, `CN=Corpaliv`), 2,28 MB, R8 activo y reglas `keep` para Gson/Retrofit/OkHttp. |

## 2. Funcionalidades

### Autenticación

- Registro con nombre, correo, teléfono, fecha de nacimiento, contraseña y confirmación.
- Inicio de sesión con correo y contraseña contra `POST /auth/login`.
- Access token y refresh token en `TokenStore` (`SharedPreferences`).
- Renovación automática de la sesión: si una petición responde `401`, se llama a `POST /auth/refresh`, se guardan los tokens nuevos y se reintenta la petición original.
- Cierre de sesión: revoca el refresh token en el backend (best effort) y limpia tokens, rol y sesión local.
- Manejo de errores del backend (`message` del JSON o mensajes por código HTTP).

### Recuperación de contraseña

- Enlace **¿Olvidaste tu contraseña?** en el login.
- Paso 1: `POST /auth/forgot-password` con el correo.
- Paso 2: `POST /auth/reset-password` con token y nueva contraseña.
- Validaciones locales de correo, token, contraseña y confirmación.
- Mensajes claros para token expirado, inválido o ya utilizado.
- En modo demo (`EXPOSE_RESET_TOKEN=true`) la app muestra el token recibido; en producción llega por correo.

### Perfil

- Datos del usuario autenticado y su **rol** (`USER`, `GESTOR`, `AUDITOR` o `ADMIN`).
- **Avatar** y **portada** editables con cámara (`TakePicture` + `FileProvider`) o galería (`GetContent`).
- Las imágenes se copian al almacenamiento interno con `ImageStore`; las rutas se guardan en DataStore.
- Las imágenes no se suben al backend.

### Navegación y contenidos

- Flujo: Login → Registro / Recuperación → Aplicación principal.
- Menú lateral con Inicio, Quiénes somos, Programas, Productos y servicios, Historias de impacto, Formas de colaborar, Donar, Contacto, Gestión de solicitudes (staff) y Mi perfil.
- Programas, productos, historias e indicadores se cargan desde `GET /contenidos/public/inicio`.
- Cada pantalla de contenidos muestra:
  - indicador de carga,
  - error con botón **Reintentar**,
  - estado vacío cuando el backend no tiene publicaciones.
- Contacto incluye correo, WhatsApp y publicaciones de JSONPlaceholder como ejemplo de API externa.

### Colaboración y gestión

- Carga tipos desde `GET /vinculaciones/tipos`.
- Crea solicitudes con `POST /vinculaciones/solicitudes`.
- Lista las solicitudes propias con `GET /vinculaciones/solicitudes/mis`.
- `GESTOR`, `AUDITOR` y `ADMIN` ven todas las solicitudes (`GET /vinculaciones/solicitudes`).
- `GESTOR` y `ADMIN` cambian el estado con `PATCH /vinculaciones/solicitudes/{id}/estado`, eligen estado y observación, y refrescan las listas.
- `ADMIN` elimina con `DELETE /vinculaciones/solicitudes/{id}` y confirmación en pantalla.
- `AUDITOR` ve un aviso de solo lectura y no tiene botones de edición/eliminación.
- Los errores `403` se muestran con el mensaje del backend.

### Donaciones

- Formulario con nombre, RUT, email, confirmación de email, medio de pago y monto.
- Medios de pago: Transbank y Flow.
- Montos rápidos de $10.000 y $30.000, además de “Otro monto”.
- Validación de RUT chileno, correos coincidentes y monto mayor a cero.
- Envía a `POST /donaciones` y muestra confirmación con el ID generado.
- El checkout real es simulado en el backend.

## 3. Arquitectura

Se usa **MVVM** con separación de responsabilidades:

```text
Composable (UI)
      ↓
ViewModel (estado y eventos)
      ↓
Repository (Retrofit / DataStore / TokenStore)
      ↓
API Gateway o almacenamiento local
```

### Estructura principal

```text
app/src/main/java/com/example/corpalivapp/
├── data/
│   ├── local/
│   │   ├── ImageStore.kt             # Copia de imágenes al almacenamiento interno
│   │   └── UserPreferences.kt        # DataStore: sesión, rol, portada y avatar
│   ├── model/
│   │   ├── Roles.kt                  # USER / GESTOR / AUDITOR / ADMIN
│   │   └── Usuario.kt
│   ├── remote/
│   │   ├── ApiErrors.kt              # Mensajes de error del backend
│   │   ├── RetrofitClient.kt         # BuildConfig.BASE_URL, auth, logging y refresh
│   │   ├── TokenRefreshAuthenticator.kt
│   │   ├── TokenStore.kt             # Access token, refresh token y rol
│   │   ├── api/
│   │   │   ├── ApiService.kt         # Endpoints del backend
│   │   │   └── ExternalApiService.kt
│   │   └── dto/                      # Auth, contenidos, vinculación, donación y API externa
│   └── repository/
│       ├── AuthRepository.kt
│       ├── ContenidoRepository.kt
│       ├── VinculacionRepository.kt
│       ├── DonacionRepository.kt
│       └── ExternalApiRepository.kt
├── domain/
│   └── Validaciones.kt               # Reglas puras y reutilizables
├── ui/
│   ├── auth/                         # Login, registro, recuperación y AuthViewModel
│   ├── contenidos/                   # Pantallas y ContenidosViewModel
│   ├── donacion/                     # DonacionScreen y DonacionViewModel
│   ├── navigation/                   # AppRoot
│   ├── perfil/                       # PerfilScreen y PerfilViewModel
│   ├── vinculacion/                  # Formulario, gestión de solicitudes y ViewModel
│   └── theme/                        # Colores, tipografía y tema
├── AppNavegation.kt
├── BarraSuperior.kt
├── CamaraUriFactory.kt
├── FotoPerfil.kt
├── HomeScreen.kt
├── MainActivity.kt
├── Pantallas.kt
├── PantallasInformativas.kt
└── RedesSociales.kt
```

## 4. Persistencia local

| Dato | Dónde se guarda |
|---|---|
| Access token, refresh token y rol | `SharedPreferences` (`corpaliv_auth`) mediante `TokenStore`. |
| Sesión activa | `DataStore` (`sesion_email`). |
| Ruta de portada | `DataStore` (`portada_path`). |
| Ruta de avatar | `DataStore` (`avatar_path`). |
| Imágenes | Almacenamiento interno (`filesDir/imagenes`). |
| Preferencias generales | `DataStore` (`corpaliv_prefs`). |

Los tokens y las imágenes están **excluidos** de Auto Backup (`backup_rules.xml`) y de la transferencia entre dispositivos (`data_extraction_rules.xml`).

## 5. Recursos nativos

1. **Cámara:** `ActivityResultContracts.TakePicture` + `FileProvider`.
2. **Galería/archivos:** `ActivityResultContracts.GetContent` con el selector del sistema (SAF).

Solo se declara `CAMERA`; se solicita en tiempo de ejecución. La galería no requiere permisos amplios de almacenamiento.

## 6. Validaciones

- Nombre: obligatorio, mínimo 3 caracteres, solo letras, espacios, guiones y apóstrofes.
- Correo: formato válido.
- Teléfono: entre 8 y 9 dígitos.
- Fecha de nacimiento: `dd/MM/yyyy`, fecha real, no futura y edad mínima de 14 años.
- Contraseña: mínimo 8 caracteres, mayúscula, minúscula y número.
- Confirmación de contraseña.
- Aceptación obligatoria de términos.
- RUT chileno con dígito verificador.
- Confirmación de email para donaciones.
- Monto de donación mayor a cero.
- Token de recuperación obligatorio y confirmación de la nueva contraseña.

Las reglas están en `domain/Validaciones.kt`, separadas de la interfaz.

## 7. Requisitos

- Android Studio compatible con **AGP 9.4.1**.
- **JDK 21** para Gradle (el proyecto usa el JBR de Android Studio).
- **Android SDK 37**.
- Emulador o dispositivo con **Android 7.0 (API 24)** o superior.
- Backend levantado en el puerto `9090` para login, contenidos, colaboración y donaciones.

## 8. Configuración del backend

La URL se configura sin editar código, en este orden de prioridad:

1. Propiedad de Gradle `-PcorpalivBaseUrl=...`.
2. `local.properties`: `corpaliv.baseUrl=...`.
3. Valor por defecto: `http://10.0.2.2:9090/` (emulador).

Ejemplos:

```powershell
# Emulador
.\gradlew.bat :app:assembleDebug

# Teléfono físico en la misma red
.\gradlew.bat :app:assembleDebug -PcorpalivBaseUrl=http://192.168.1.27:9090/
```

`RetrofitClient` lee `BuildConfig.BASE_URL`. La app externa de demostración usa `BuildConfig.EXTERNAL_URL` (JSONPlaceholder).

Si usas un dispositivo físico:

- PC y teléfono deben estar en la misma red.
- El firewall debe permitir el puerto `9090`.
- El backend debe estar levantado.

## 9. Ejecución

1. Abre `app-android` en Android Studio.
2. Verifica que `local.properties` apunte al SDK local. Si no existe, Android Studio lo genera.
3. Sincroniza Gradle.
4. Levanta el backend (ver `backend/README.md`).
5. Ejecuta la app con **Run**.
6. Regístrate o inicia sesión con un usuario demo.

| Rol | Correo | Contraseña |
|---|---|---|
| `ADMIN` | `admin@corpaliv.cl` | `Admin1234!` |
| `GESTOR` | `gestor@corpaliv.cl` | `Gestor1234!` |
| `AUDITOR` | `auditor@corpaliv.cl` | `Auditor1234!` |
| `USER` | `usuario@corpaliv.cl` | `Usuario1234!` |

> Los usuarios demo solo se crean si el backend se inicia con `SEED_DEMO_DATA=true` y las contraseñas definidas en `.env`.

## 10. Compilar desde terminal

```powershell
cd app-android
.\gradlew.bat :app:assembleDebug
```

Salida:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Para el release:

```powershell
.\gradlew.bat :app:assembleRelease
```

Salida:

```text
app/build/outputs/apk/release/app-release.apk
```

## 11. Pruebas

```powershell
cd app-android
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:jacocoTestReport
.\gradlew.bat :app:connectedDebugAndroidTest
```

Estado actual:

- **97 pruebas unitarias** (JUnit 4 + MockK + `kotlinx-coroutines-test`):
  - `ValidacionesTest.kt`: reglas de negocio.
  - `VinculacionViewModelTest.kt`: carga, permisos por rol, PATCH/DELETE, refresco y errores.
  - `ContenidosViewModelTest.kt`: éxito, vacío y error con reintento.
  - `RecuperarViewModelTest.kt`: solicitud, token demo, token expirado y nueva contraseña.
  - `AuthViewModelTest.kt`: login, registro, rol y cierre de sesión.
  - `DonacionViewModelTest.kt`: validaciones, montos y confirmación.
  - `RepositoriosTest.kt`: repositorios contra `ApiService` simulado, incluidos 401/403/500.
  - `TokenRefreshAuthenticatorTest.kt` y `ApiErrorsTest.kt`: refresh y mensajes de error.
- **2 pruebas instrumentadas** (definidas y compiladas; requieren emulador o dispositivo para ejecutarse, y este equipo no tiene ninguno):
  - `ExampleInstrumentedTest.kt`: contexto de la app.
  - `FlujoRecuperacionInstrumentedTest.kt`: login → validación → recuperación → volver al login, sin backend.

`assembleDebugAndroidTest` verificado el 16-12-2026: `BUILD SUCCESSFUL`, `app-debug-androidTest.apk` de 1,05 MB. Falta solo ejecutarlas con `connectedDebugAndroidTest` en un dispositivo.

Reportes:

- Unitarias: `app/build/reports/tests/testDebugUnitTest/index.html`.
- Cobertura JaCoCo: `app/build/reports/jacoco/jacocoTestReport/html/index.html`.
- Instrumentadas: `app/build/reports/androidTests/`.

### Cobertura

El proyecto aplica el plugin `jacoco` y registra la tarea `jacocoTestReport`, que depende de `testDebugUnitTest` y genera reportes HTML y XML. La tarea excluye clases generadas (`R`, `BuildConfig`) y librerías para medir el código propio de `com.example.corpalivapp`.

Resultado medido en el último build (`jacocoTestReport`, 15-12-2026):

| Métrica | Cubierto | Total | Porcentaje |
|---|---|---|---|
| Instrucciones | 9.010 | 38.819 | 23,2 % |
| Ramas | 409 | 2.692 | 15,2 % |
| Líneas | 1.103 | 3.775 | 29,2 % |
| Complejidad | 444 | 2.226 | 19,9 % |
| Métodos | 309 | 871 | 35,5 % |
| Clases | 62 | 139 | 44,6 % |

La cobertura se concentra en ViewModels, repositorios y validaciones. Las pantallas Compose no se miden porque requieren pruebas instrumentadas o Robolectric, que no están configurados en este equipo (sin emulador).

## 12. APK release

El repositorio incluye `keystore.properties.example`. Para firmar:

```powershell
cd app-android
Copy-Item keystore.properties.example keystore.properties

keytool -genkeypair -v -keystore corpaliv-release.jks `
  -alias corpaliv -keyalg RSA -keysize 2048 -validity 10000

.\gradlew.bat :app:assembleRelease
```

Completa `keystore.properties` con la ruta y las contraseñas del keystore.

Configuración del release:

- `optimization { enable = true }` (R8 + reducción de recursos, AGP 9.3+).
- `proguard-rules.pro` conserva DTOs/modelos y clases de Gson, Retrofit y OkHttp para evitar fallos por reflexión.
- `usesCleartextTraffic=false` por defecto; solo se habilita con `-PallowCleartext=true` para pruebas locales.
- Firma con `signingConfigs.release` cuando existe `keystore.properties`.

No subas al repositorio:

- `.jks`
- `keystore.properties`
- `local.properties`

Verificación del APK firmado:

```powershell
& "$env:JAVA_HOME\bin\apksigner.bat" verify --print-certs `
  app/build/outputs/apk/release/app-release.apk
```

Resultado del último build (15-12-2026, `BUILD SUCCESSFUL in 49m 52s`):

```text
V2 Signer: certificate DN: CN=Corpaliv, OU=Mobile, O=Corpaliv, L=Santiago, C=CL
V2 Signer: certificate SHA-256 digest: 3a1ad636a44a6d85f917729921b85f4ad19ea83ff758cdb160e393e6ec8e826d
```

- `app-release.apk`: **2,28 MB** (R8 redujo recursos y código).
- Manifest verificado con `aapt2`: `usesCleartextTraffic=false`, `minSdkVersion=24`, `targetSdkVersion=37`, `versionName=1.0`.

El APK no se versiona ni se conserva en el proyecto: se regenera con `:app:assembleRelease`.

## 13. Seguridad y privacidad

- La contraseña nunca se guarda en el teléfono; el login se valida en el backend.
- Tokens JWT en `SharedPreferences`; para producción se recomienda `EncryptedSharedPreferences`.
- Refresh automático con rotación y limpieza de sesión si el refresh falla.
- Las imágenes del perfil se copian al almacenamiento privado de la app.
- `backup_rules.xml` y `data_extraction_rules.xml` excluyen tokens, DataStore e imágenes.
- El release exige HTTPS por defecto (`usesCleartextTraffic=false`).
- Logging HTTP: `BODY` en debug, `BASIC` en release y `NONE` para la API externa en release.
- R8 activo en release con reglas `keep` para serialización.
- El backend aplica los permisos reales; la app solo oculta acciones según el rol.

## 14. Limitaciones y mejoras

| Limitación | Impacto | Mejora |
|---|---|---|
| No muestra historial de donaciones | El usuario no ve sus donaciones anteriores en la app. | Agregar `GET /donaciones/mis` y una pantalla de historial. |
| Avatar y portada solo locales | No se sincronizan entre dispositivos. | Subirlos al backend. |
| Checkout simulado | No se procesan pagos reales. | Integrar pasarela. |
| `SharedPreferences` sin cifrado adicional | Los tokens quedan en almacenamiento privado, pero no cifrado. | Usar `EncryptedSharedPreferences` o Keystore. |
| Claves RSA del backend efímeras | Al reiniciar `ms-auth` los tokens anteriores dejan de servir. | Cargar clave desde un keystore persistente. |
| Sin Swagger/OpenAPI | La API se documenta con README y REST Client. | Agregar OpenAPI si se requiere. |

## 15. Documentación

- `README.md` en la raíz del repositorio.
- `GUIA_GENERAL.md` — cómo levantar, editar (iconos, inicio, menús, contenidos), compilar y entregar.
- `MANUAL_USUARIO.md` — manual de uso por rol.
- `backend/README.md` y `backend/COMO_INICIAR.md`.
- `app-android/GUIA_CODIGO.md` — recorrido del código.

---

Proyecto con fines académicos.
