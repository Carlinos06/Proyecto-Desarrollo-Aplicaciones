# Como iniciar Corpaliv Backend

## Opcion A: Docker Compose (recomendado, desde VS Code)

1. Instala y abre **Docker Desktop**.
2. Abre la carpeta `backend` en **Visual Studio Code**.
3. Abre la terminal: **Terminal > New Terminal** (o `Ctrl+ñ`).
4. En la terminal ejecuta:

   ```bash
   docker compose up --build
   ```

5. Espera a que MySQL y los servicios queden levantados/healthy. La primera vez puede tardar varios minutos.
6. Prueba en el navegador o Postman:
   - `http://localhost:9090/actuator/health`
   - `http://localhost:9090/contenidos/public/inicio`
7. Para detener: `Ctrl+C` en la terminal.
8. Para apagar contenedores:

   ```bash
   docker compose down
   ```

   Para borrar tambien la base de datos: `docker compose down -v`

## Opcion B: VS Code con MySQL local

1. Instala JDK 21 y MySQL 8.
2. Abre la carpeta `corpaliv-backend` en VS Code.
3. Instala las extensiones recomendadas (Java Pack, Spring Boot Pack, Docker y YAML).
4. Ejecuta `docker/mysql/init.sql` en MySQL, o permite que los servicios creen las bases automaticamente.
5. Ajusta las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` en `.vscode/launch.json`.
6. Ejecuta en este orden las configuraciones de depuracion:
   - `ms-auth`
   - `ms-contenidos`
   - `ms-vinculacion`
   - `ms-donaciones`
   - `api-gateway`
7. Prueba `http://localhost:9090/actuator/health`.

> Las configuraciones incluidas apuntan a MySQL en `localhost:3307`, que es el puerto usado por Docker Compose. Si usas MySQL local en `3306`, cambia el puerto en `.vscode/launch.json`.

## Probar la API desde VS Code

Abre `api-ejemplos.http` y usa la extension REST Client. Las peticiones encadenan el login y reutilizan el token automaticamente.

## Tareas de VS Code

En `Terminal > Run Task` estan disponibles:

- `maven: test`
- `maven: package`
- `docker: up`
- `docker: down`
- `docker: logs`

## Pruebas y empaquetado

```powershell
.\mvnw.cmd test
.\mvnw.cmd -DskipTests package
```

## Problemas frecuentes

| Problema | Solucion |
| --- | --- |
| `docker` no se reconoce | Abre Docker Desktop y verifica que este en ejecucion. |
| Puerto `3307` ocupado | Cambia `MYSQL_PORT` en `.env`. |
| Puerto `9090`-`9094` ocupado | Deten los procesos locales que usan esos puertos o cambia los mapeos en `docker-compose.yml`. |
| `401` al usar un token | Inicia sesion otra vez; si `ms-auth` se reinicio, las claves RSA cambiaron. |
| `403` en un endpoint | El usuario no tiene el rol requerido (`GESTOR` o `ADMIN`). |
| MySQL queda iniciando | Espera a que `docker compose ps` muestre `healthy`; los servicios esperan esa condicion. |
| Webhook `401` | Revisa el secreto, el timestamp en segundos y que la firma se haya calculado sobre el cuerpo crudo exacto. |
| Recuperacion de contrasena sin token | Revisa `docker compose logs ms-auth` o activa `EXPOSE_RESET_TOKEN=true` solo para demo. |
