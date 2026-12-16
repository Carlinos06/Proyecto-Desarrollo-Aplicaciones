# Manual de usuario — CorpalivApp

Aplicación Android del proyecto **Corpaliv / Alba Lab** (DSY1105 — Desarrollo de Aplicaciones Móviles).
Este manual describe el uso de la app para cada tipo de usuario y las funciones incorporadas en la entrega final.

> **Alcance académico:** los datos de beneficiarios son ficticios y el checkout de donaciones es simulado. No ingreses datos personales reales.

---

## 1. Antes de empezar

1. El backend debe estar levantado (API Gateway en el puerto `9090`). Revisa `backend/README.md` o `backend/COMO_INICIAR.md`.
2. La app apunta por defecto a `http://10.0.2.2:9090/` (emulador Android). Para un teléfono físico configura la IP del PC:

   ```powershell
   cd app-android
   .\gradlew.bat :app:assembleDebug -PcorpalivBaseUrl=http://192.168.1.27:9090/
   ```

   También puedes crear `local.properties` con `corpaliv.baseUrl=http://192.168.1.27:9090/`.
3. Instala el APK debug (`app/build/outputs/apk/debug/app-debug.apk`) o el APK release firmado (`app/build/outputs/apk/release/app-release.apk`).
4. El teléfono/emulador y el PC deben estar en la misma red y el firewall debe permitir el puerto `9090`.

### Usuarios demo

Solo se crean si el backend se inicia con `SEED_DEMO_DATA=true` y las contraseñas demo definidas en `.env` (ver `backend/.env.example`).

| Rol | Correo | Contraseña (por defecto en `.env.example`) | Qué puede hacer |
|---|---|---|---|
| `USER` | `usuario@corpaliv.cl` | `Usuario1234!` | Navegar, crear solicitudes, donar, editar su perfil. |
| `GESTOR` | `gestor@corpaliv.cl` | `Gestor1234!` | Todo lo de `USER` + ver todas las solicitudes y cambiar su estado. |
| `AUDITOR` | `auditor@corpaliv.cl` | `Auditor1234!` | Solo lectura: ve todas las solicitudes, pero no las modifica ni elimina. |
| `ADMIN` | `admin@corpaliv.cl` | `Admin1234!` | Todo lo de `GESTOR` + eliminar solicitudes y administrar usuarios en el backend. |

También puedes crear una cuenta nueva desde **Regístrate**; se crea siempre con rol `USER`.

#### ¿Necesito otro rol?

La app **no** permite cambiarte el rol a ti mismo: es una decisión de administración. Si necesitas ser `GESTOR`, `AUDITOR` o `ADMIN`:

1. Crea tu cuenta normalmente desde **Regístrate** (quedas como `USER`).
2. Pide a un `ADMIN` que te asigne el rol. Él lo hace desde el backend indicando tu `id` (la explicación técnica y los comandos están en `GUIA_GENERAL.md`, sección 10.3).
3. Cierra sesión y vuelve a entrar: el rol nuevo aparece en el menú lateral y en **Mi perfil**. Hasta que vuelvas a entrar, la app sigue mostrando el rol anterior.

Un `ADMIN` tampoco puede quitarse su propio rol ni desactivar su cuenta, y siempre debe existir al menos un administrador activo.

---

## 2. Inicio de sesión y registro

1. Al abrir la app verás la pantalla **Inicia sesión**.
2. Ingresa tu correo y contraseña y pulsa **Iniciar sesión**.
   - Si los datos están vacíos o el correo tiene formato inválido, la app lo indica antes de llamar al servidor.
   - Si las credenciales son incorrectas verás el mensaje del backend.
3. Si no tienes cuenta, pulsa **¿No tienes cuenta? Regístrate** y completa:
   nombre, correo, teléfono (8 a 9 dígitos), fecha de nacimiento (`dd/MM/yyyy`), contraseña y confirmación, y acepta los términos.
   La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número.
4. La app guarda los tokens JWT de forma local y los renueva automáticamente cuando expiran (refresh token). Si la renovación falla, vuelve a pedir inicio de sesión.
5. La sesión se muestra en el menú lateral con tu correo y tu rol.

---

## 3. Recuperar la contraseña

1. En la pantalla de login pulsa **¿Olvidaste tu contraseña?**.
2. Escribe tu correo y pulsa **Enviar token de recuperación**.
   - El backend responde siempre con un mensaje genérico para no revelar si el correo existe.
   - En modo demo (`EXPOSE_RESET_TOKEN=true` en el backend) la app muestra el token en pantalla con la etiqueta **Modo demo**. En producción el token llega por correo.
3. En el paso **Nueva contraseña** ingresa el token recibido y tu nueva contraseña (con confirmación) y pulsa **Restablecer contraseña**.
   - El token vence a los 30 minutos y es de un solo uso; si está expirado, es inválido o ya se usó, verás el mensaje del backend.
   - Si necesitas otro token pulsa **Solicitar un token nuevo**.
4. Cuando la contraseña se actualiza, la app muestra **Contraseña actualizada** y el botón **Volver a iniciar sesión**.

---

## 4. Navegación general

El menú lateral contiene:

- **Inicio**: presentación e indicadores.
- **Quiénes somos**.
- **Programas**, **Productos y servicios**, **Historias de impacto**: se cargan desde el microservicio `ms-contenidos`. Cada pantalla muestra:
  - un indicador de carga mientras llega la respuesta,
  - un mensaje de error con botón **Reintentar** si el backend no responde,
  - un mensaje de estado vacío si todavía no hay contenido publicado.
- **Formas de colaborar**: formulario para enviar una solicitud de vinculación.
- **Donar**: formulario de donación.
- **Contacto**: correo, WhatsApp y publicaciones de la API externa de demostración.
- **Gestión de solicitudes**: solo visible para `GESTOR`, `AUDITOR` y `ADMIN`.
- **Mi perfil**.
- Redes sociales, **Cerrar sesión** y enlace de WhatsApp flotante.

---

## 5. Colaborar (solicitudes de vinculación)

1. Entra a **Formas de colaborar**.
2. Completa nombre, correo, mensaje y elige un tipo de colaboración.
3. Pulsa **Enviar solicitud**. Si falta un campo verás un mensaje de validación; si todo está correcto se muestra el ID de la solicitud y se actualiza tu lista **Mis solicitudes**.
4. En la misma pantalla consultas tus solicitudes y su estado actual.

Estados posibles: `RECIBIDA`, `EN_REVISION`, `CONTACTADO`, `CONCRETADO`, `DESCARTADO` y `CANCELADA`.

---

## 6. Gestión de solicitudes (GESTOR, AUDITOR y ADMIN)

La opción **Gestión de solicitudes** del menú lateral aparece según tu rol:

### GESTOR y ADMIN
- Ven la lista **Todas las solicitudes** con el estado de cada una.
- Pulsan el botón de editar de una solicitud, eligen el nuevo estado, pueden escribir una observación y confirman con **Guardar**.
- La app llama a `PATCH /vinculaciones/solicitudes/{id}/estado`, muestra el éxito y refresca las listas.
- Si el backend rechaza la operación (por ejemplo `403` por permisos), se muestra el mensaje de error sin cerrar el diálogo.

### ADMIN
- Además puede eliminar una solicitud con el botón de eliminar.
- La app pide confirmación en un diálogo (**Eliminar** / **Cancelar**). Si un rol sin permiso intenta hacerlo, el backend responde `403` y la app muestra el error.

### AUDITOR
- Ve la lista completa en modo **solo lectura**: aparece un aviso indicando que su rol es de auditoría y no se muestran acciones de edición ni eliminación.
- El backend también rechaza cualquier `PATCH` o `DELETE` con `403`.

### USER
- No ve la opción de gestión en el menú. Solo accede a sus propias solicitudes.

> La app oculta las acciones según el rol, pero la seguridad real la aplica el backend en cada petición.

---

## 7. Donaciones

1. Entra a **Donar**.
2. Completa nombre, RUT con dígito verificador, correo, confirmación del correo.
3. Elige medio de pago (**Transbank** o **Flow**) y monto (**$10.000**, **$30.000** u **Otro monto**).
4. Pulsa el botón de envío. Si hay errores de validación se muestran junto a cada campo.
5. Al registrarse correctamente se muestra una confirmación con el ID y el monto. El pago es simulado en el backend.

---

## 8. Mi perfil

- Muestra tus datos, tu correo y tu **rol**.
- Puedes cambiar avatar y portada usando la cámara o la galería.
- Las imágenes se guardan solo en el almacenamiento interno del teléfono; no se suben al backend.
- Desde el perfil o el menú lateral puedes cerrar sesión: la app revoca el refresh token en el backend (si es posible) y limpia los tokens locales.

---

## 9. Privacidad y seguridad para el usuario

- La contraseña nunca se guarda en el teléfono.
- Los tokens de sesión y las imágenes del perfil están excluidos de las copias de seguridad de Android (`backup_rules.xml` y `data_extraction_rules.xml`).
- Los permisos se solicitan en tiempo de ejecución (solo cámara; la galería usa el selector del sistema).
- En compilaciones release la app exige HTTPS por defecto y no registra cuerpos de peticiones en el log.

---

## 10. Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| "No se pudo conectar" o error de red | Backend apagado o URL incorrecta | Levanta el backend y revisa `corpaliv.baseUrl` / `-PcorpalivBaseUrl`. En emulador usa `http://10.0.2.2:9090/`. |
| Las pantallas de Programas/Productos/Historias muestran error | `ms-contenidos` no responde o no hay datos | Revisa el estado del microservicio y pulsa **Reintentar**. |
| No aparecen los usuarios demo | `SEED_DEMO_DATA=false` o faltan contraseñas | Inicia el backend con las variables demo del `.env`. |
| No veo el token de recuperación | `EXPOSE_RESET_TOKEN=false` | Es lo esperado en producción; en demo activa la variable y reinicia `ms-auth`. |
| No veo "Gestión de solicitudes" | Tu usuario es `USER` | Inicia sesión con `gestor@`, `auditor@` o `admin@`. |
| Error `403` al editar o eliminar | Tu rol no tiene permiso | `PATCH` requiere `GESTOR`/`ADMIN`; `DELETE` requiere `ADMIN`. |
| La sesión se cierra sola | El refresh token expiró o fue revocado | Inicia sesión nuevamente. |
| La app release no conecta con el backend local | El release exige HTTPS | Usa una URL HTTPS o compila con `-PallowCleartext=true` solo para pruebas locales. |

---

## 11. Documentación relacionada

- `README.md` — visión general, arquitectura, comandos y rúbrica.
- `app-android/README.md` — detalle de la app Android, pruebas y APK release.
- `backend/README.md` — microservicios, roles, endpoints, variables y seguridad.
- `backend/COMO_INICIAR.md` — pasos de inicio del backend.
