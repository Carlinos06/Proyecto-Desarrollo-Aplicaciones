# Estado del backend (versión canónica)

**Esta carpeta es la versión oficial del backend a partir del 16-12-2026.**

| Dato | Valor |
|---|---|
| Ruta | `C:\Users\Logistica Humantech\Downloads\CCorpaliv Copia\Copia\backend` |
| Módulos | `api-gateway`, `common`, `ms-auth`, `ms-contenidos`, `ms-vinculacion`, `ms-donaciones` |
| Archivos Java | 74 (5 clases de prueba) |
| Puertos | Gateway 9090 · Auth 9094 · Contenidos 9091 · Vinculación 9092 · Donaciones 9093 · MySQL 3307 |
| Pruebas | **23 en verde** (gateway 3, auth 7, contenidos 4, vinculación 5, donaciones 4) |

## Cambios incluidos en esta versión

- Cuarto rol **`AUDITOR`** (solo lectura) en `ms-auth` y en `JwtSupport`.
- `GET /vinculaciones/solicitudes`, `/{id}` y `/{id}/historial`: permiten `GESTOR`, `AUDITOR` y `ADMIN`.
- `PATCH /vinculaciones/solicitudes/{id}/estado`: solo `GESTOR` y `ADMIN`.
- `DELETE /vinculaciones/solicitudes/{id}`: solo `ADMIN`.
- `GET /donaciones` y `/donaciones/resumen`: permiten `GESTOR`, `AUDITOR` y `ADMIN`.
- `DemoSeeder` toma correos y contraseñas desde `.env`; si faltan, no crea el usuario.
- Seed demo desactivado por defecto (`SEED_DEMO_DATA=false`) y `EXPOSE_RESET_TOKEN=false`.
- `docker compose` exige `MYSQL_ROOT_PASSWORD` y `DONACIONES_WEBHOOK_SECRET` (sin valores por defecto).
- Gateway con CORS cerrado por defecto (`CORS_ALLOWED_ORIGINS`) y `REQUIRE_HTTPS` con redirección `308`.
- Pruebas nuevas de permisos por rol (auditor no escribe, gestor no elimina, admin sí).

## Cómo verificar

```powershell
cd "C:\Users\Logistica Humantech\Downloads\CCorpaliv Copia\Copia\backend"
.\mvnw.cmd test
```

Evidencia ya generada:

- `api-gateway/target/surefire-reports/…GatewayApplicationTests.txt` → `Tests run: 3, Failures: 0, Errors: 0`
- `ms-auth/target/surefire-reports/…AuthFlowIntegrationTest.txt` → `Tests run: 7, Failures: 0, Errors: 0`
- `ms-contenidos/target/surefire-reports/…ContenidoSecurityTest.txt` → `Tests run: 4, Failures: 0, Errors: 0`
- `ms-vinculacion/target/surefire-reports/…VinculacionFlowTest.txt` → `Tests run: 5, Failures: 0, Errors: 0`
- `ms-donaciones/target/surefire-reports/…DonacionFlowTest.txt` → `Tests run: 4, Failures: 0, Errors: 0`

## Cómo levantarlo

```powershell
cd "C:\Users\Logistica Humantech\Downloads\CCorpaliv Copia\Copia\backend"
Copy-Item .env.example .env    # completa MYSQL_ROOT_PASSWORD y DONACIONES_WEBHOOK_SECRET
docker compose up --build -d
Invoke-RestMethod http://localhost:9090/actuator/health
```

## Nota sobre otras copias

En el equipo existen otras carpetas con un `backend` del mismo proyecto:

| Copia | Estado |
|---|---|
| `Corpaliv-Proyecto-Final test\backend` | Misma estructura, **sin** los cambios de esta versión. |
| `Corpaliv-Work\Copia\backend` | Tiene 2 archivos extra de "compartir", **sin** rol `AUDITOR`. |

Si hay dudas, la referencia válida es **esta carpeta**.
