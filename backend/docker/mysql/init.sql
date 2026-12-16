-- Bases de datos independientes por microservicio.
-- El usuario root se crea desde las variables de entorno de docker-compose.
CREATE DATABASE IF NOT EXISTS bd_corpaliv_auth
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_corpaliv_contenidos
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_corpaliv_vinculacion
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_corpaliv_donaciones
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
